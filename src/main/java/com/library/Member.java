package com.library;

public class Member {
    private final String id;
    private final String name;

    public Member(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Member ID required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Member name required");
        }
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
}
