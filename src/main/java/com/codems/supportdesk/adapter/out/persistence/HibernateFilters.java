package com.codems.supportdesk.adapter.out.persistence;

public final class HibernateFilters {

    public static final String ACTIVE_RECORD_FILTER = "activeRecordFilter";
    public static final String ACTIVE_RECORD_CONDITION = "deleted_at is null";

    private HibernateFilters() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
}
