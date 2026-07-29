package com.codems.supportdesk.application.exception;

import com.codems.supportdesk.common.exceptions.types.BaseException;
import com.codems.supportdesk.common.exceptions.types.CommonErrorType;

public final class UnauthorizedException extends BaseException {

    public UnauthorizedException(String message) {
        super(CommonErrorType.UNAUTHORIZED, message);
    }
}
