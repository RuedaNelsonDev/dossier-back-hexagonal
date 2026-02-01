package com.dunewave.dossier.domain.model.document;

import java.util.Arrays;

public enum TagType {
    STATIC((short) 1, false),
    SQL((short) 2, true),
    PDF((short) 3, true),
    IMAGE((short) 4, true);

    private final short id;
    private final boolean requiresNats;

    TagType(short id, boolean requiresNats) {
        this.id = id;
        this.requiresNats = requiresNats;
    }

    public short getId() {
        return id;
    }

    public boolean requiresNats() {
        return requiresNats;
    }

    public boolean isFileType() {
        return this == PDF || this == IMAGE;
    }

    public static TagType fromId(short id) {
        return Arrays.stream(values())
                .filter(type -> type.id == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown TagType id: " + id));
    }
}
