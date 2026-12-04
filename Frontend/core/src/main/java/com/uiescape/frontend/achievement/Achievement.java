
package com.uiescape.frontend.achievement;

public enum Achievement {

    FIRST_ESCAPE(
        "first_escape",
        "First Escape",
        "Complete Level 1"
    ),

    SECRET_TREASURE(
        "secret_treasure",
        "Secret Treasure",
        "Discover the secret collectible"
    ),

    UI_ESCAPE_MASTER(
        "ui_escape_master",
        "UI Escape Master",
        "Complete all levels"
    );

    private final String id;
    private final String title;
    private final String description;

    Achievement(
        String id,
        String title,
        String description
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
}

