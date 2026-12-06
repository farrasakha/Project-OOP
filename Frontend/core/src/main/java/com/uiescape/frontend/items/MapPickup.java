package com.uiescape.frontend.items;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class MapPickup {

    private final Rectangle bounds;
    private final TextureRegion image;

    private boolean collected;

    public MapPickup(
        Rectangle position,
        TextureRegion image
    ) {
        this.bounds = new Rectangle(position);
        this.image = image;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public boolean isCollected() {
        return collected;
    }

    public void collect() {
        collected = true;
    }

    public void render(SpriteBatch batch) {

        if (collected) {
            return;
        }

        batch.draw(
            image,
            bounds.x,
            bounds.y,
            bounds.width,
            bounds.height
        );
    }
}
