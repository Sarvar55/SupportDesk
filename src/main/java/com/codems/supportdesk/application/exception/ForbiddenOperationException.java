package com.codems.supportdesk.application.exception;

import com.codems.supportdesk.common.exceptions.types.BaseException;
import com.codems.supportdesk.common.exceptions.types.CommonErrorType;

public final class ForbiddenOperationException extends BaseException {

    public ForbiddenOperationException(String message) {
        super(CommonErrorType.FORBIDDEN, message);
    }
}
