package com.codems.supportdesk.application.exception;

import com.codems.supportdesk.common.exceptions.types.BaseException;
import com.codems.supportdesk.common.exceptions.types.CommonErrorType;

public final class ConflictException extends BaseException {

    public ConflictException(String message) {
        super(CommonErrorType.CONFLICT, message);
    }
}
