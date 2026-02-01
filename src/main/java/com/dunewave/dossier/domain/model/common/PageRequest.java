package com.dunewave.dossier.domain.model.common;

public record PageRequest(
        int page,
        int size,
        String sortBy,
        boolean ascending
) {
    public static PageRequest of(int page, int size) {
        return new PageRequest(page, size, null, true);
    }

    public static PageRequest of(int page, int size, String sortBy, boolean ascending) {
        return new PageRequest(page, size, sortBy, ascending);
    }

    public int getOffset() {
        return page * size;
    }
}
