package com.black.blackincmegastore.attachments.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Thrown when an owner already has an attachment with the same file name.
 */
public class DuplicateFileNameException extends BusinessException {

    /**
     * Creates an exception for the specified duplicate file name.
     *
     * @param fileName the duplicated file name
     */
    // Creates an exception for the specified duplicate file name.
    public DuplicateFileNameException(String fileName) {
        super("This owner already has an attachment with file name '" + fileName + "'");
    }
}
