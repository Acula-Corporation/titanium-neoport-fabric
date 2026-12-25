package com.acula.neoport.transfer;

/** Implemented by fluid handlers that share their tanks with other handlers; see {@link SlotMapped}. */
public interface TransactionKeyed {
    Object transactionKey();
}
