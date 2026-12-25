package com.acula.neoport.fml;

public enum LogicalSide {
    CLIENT, SERVER;

    public boolean isClient() {
        return this == CLIENT;
    }

    public boolean isServer() {
        return !this.isClient();
    }
}
