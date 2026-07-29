package com.codems.supportdesk.application.exception;

import com.codems.supportdesk.common.exceptions.types.BaseException;
import com.codems.supportdesk.common.exceptions.types.CommonErrorType;

public final class NotFoundException extends BaseException {

    public NotFoundException(String resource, Object id) {
        super(CommonErrorType.RESOURCE_NOT_FOUND, resource + " not found",
                null, java.util.Map.of("resource", resource, "id", id));
    }
}
