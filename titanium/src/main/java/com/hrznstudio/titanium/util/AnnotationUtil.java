/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.util;

import com.acula.neoport.fml.ModContainer;
import com.acula.neoport.fml.ModList;
import com.hrznstudio.titanium.Titanium;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * Finds annotated classes and fields of the mods that are loaded through {@link com.acula.neoport.fml.FabricModLoading}.
 */
public class AnnotationUtil {

    private static final Map<String, List<Annotated>> SCANS = new ConcurrentHashMap<>();

    /**
     * @param fieldName the annotated field, or null when the class itself is annotated
     */
    private record Annotated(String annotation, String className, String fieldName) {
    }

    public static List<Class<?>> getAnnotatedClasses(Class<? extends Annotation> annotation) {
        List<Class<?>> classList = new ArrayList<>();
        for (ModContainer container : ModList.get().getContainers()) {
            classList.addAll(getFilteredAnnotatedClasses(annotation, container.getModId()));
        }
        return classList;
    }

    public static List<Class<?>> getFilteredAnnotatedClasses(Class<? extends Annotation> annotation, String filter) {
        List<Class<?>> classList = new ArrayList<>();
        for (Annotated annotated : getScan(filter)) {
            if (annotated.fieldName() == null && annotated.annotation().equals(Type.getDescriptor(annotation))) {
                try {
                    classList.add(Class.forName(annotated.className()));
                } catch (ClassNotFoundException e) {
                    Titanium.LOGGER.error(e);
                }
            }
        }
        return classList;
    }

    public static List<Field> getAnnotatedFields(Class<? extends Annotation> annotation) {
        List<Field> fields = new ArrayList<>();
        for (ModContainer container : ModList.get().getContainers()) {
            for (Annotated annotated : getScan(container.getModId())) {
                if (annotated.fieldName() != null && annotated.annotation().equals(Type.getDescriptor(annotation))) {
                    try {
                        fields.add(Class.forName(annotated.className()).getDeclaredField(annotated.fieldName()));
                    } catch (ReflectiveOperationException e) {
                        Titanium.LOGGER.error(e);
                    }
                }
            }
        }
        return fields;
    }

    private static List<Annotated> getScan(String modId) {
        return SCANS.computeIfAbsent(modId, id -> {
            List<Annotated> result = new ArrayList<>();
            ModList.get().getModContainerById(id).orElseThrow().getFabricContainer().getRootPaths().forEach(root -> scan(root, result));
            return result;
        });
    }

    private static void scan(Path root, List<Annotated> result) {
        try (Stream<Path> files = Files.walk(root)) {
            // Sorted, so that the order doesn't depend on how the mod is packed.
            for (Path file : files.filter(path -> path.toString().endsWith(".class")).sorted().toList()) {
                try (InputStream stream = Files.newInputStream(file)) {
                    new ClassReader(stream).accept(new Scanner(result), ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static class Scanner extends ClassVisitor {
        private final List<Annotated> result;
        private String className;

        private Scanner(List<Annotated> result) {
            super(Opcodes.ASM9);
            this.result = result;
        }

        @Override
        public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
            this.className = name.replace('/', '.');
        }

        @Override
        public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
            result.add(new Annotated(descriptor, className, null));
            return null;
        }

        @Override
        public FieldVisitor visitField(int access, String fieldName, String fieldDescriptor, String signature, Object value) {
            return new FieldVisitor(Opcodes.ASM9) {
                @Override
                public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                    result.add(new Annotated(descriptor, className, fieldName));
                    return null;
                }
            };
        }
    }
}
