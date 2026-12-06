package com.uiescape.frontend.level;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import com.uiescape.frontend.items.Coin;
import com.uiescape.frontend.items.Key;
import com.uiescape.frontend.items.Chest;
import com.uiescape.frontend.items.MapPickup;

import com.uiescape.frontend.enemy.Enemy;
import com.uiescape.frontend.enemy.Monkey;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class EntityFactory {

    // Jenis enemy yang tersedia
    public enum EnemyType {
        MONKEY,
        LIZARD,
        SQUIRREL
    }

    // Data spawn enemy yang dibaca dari Tiled
    public record EnemySpawn(
        String name,
        EnemyType type,

        float x,
        float y,

        float width,
        float height,

        float minX,
        float maxX,

        float minY,
        float maxY,

        int startDirection
    ) {

        // Constructor lama untuk kompatibilitas
        // dengan Level 1 dan Level 2.
        public EnemySpawn(
            String name,
            EnemyType type,

            float x,
            float y,

            float width,
            float height,

            float minX,
            float maxX,

            float minY,
            float maxY
        ) {

            this(
                name,
                type,
                x,
                y,
                width,
                height,
                minX,
                maxX,
                minY,
                maxY,
                1
            );
        }
    }

    // Texture untuk masing-masing item
    private final TextureRegion coinImage;
    private final TextureRegion keyImage;

    private final TextureRegion closedChestImage;
    private final TextureRegion openedChestImage;

    // Registry untuk menyimpan pembuat enemy
    private final Map<
        EnemyType,
        Function<EnemySpawn, Enemy>
        > enemyCreators = new EnumMap<>(EnemyType.class);

    public EntityFactory(
        TextureRegion coinImage,
        TextureRegion keyImage,

        TextureRegion closedChestImage,
        TextureRegion openedChestImage
    ) {

        this.coinImage = coinImage;
        this.keyImage = keyImage;

        this.closedChestImage = closedChestImage;
        this.openedChestImage = openedChestImage;

        // Mendaftarkan enemy Monkey
        registerEnemyCreator(
            EnemyType.MONKEY,

            spawn -> new Monkey(
                spawn.x(),
                spawn.y(),
                spawn.minY(),
                spawn.maxY()
            )
        );
    }

    // Membuat object coin
    public Coin createCoin(Rectangle position) {

        return new Coin(
            position.x,
            position.y,
            coinImage
        );
    }

    // Membuat object key
    public Key createKey(Rectangle position) {

        return new Key(
            position.x,
            position.y,
            keyImage
        );
    }

    // Membuat object chest
    public Chest createChest(Rectangle position) {

        return new Chest(
            position.x,
            position.y,
            closedChestImage,
            openedChestImage
        );
    }

    // Membuat object map pickup untuk Level 3
    public MapPickup createMapPickup(
        Rectangle position,
        TextureRegion mapImage
    ) {

        return new MapPickup(
            position,
            mapImage
        );
    }

    // Mendaftarkan pembuat enemy berdasarkan tipenya
    public void registerEnemyCreator(
        EnemyType type,
        Function<EnemySpawn, Enemy> creator
    ) {

        enemyCreators.put(
            Objects.requireNonNull(type),
            Objects.requireNonNull(creator)
        );
    }

    // Memeriksa apakah enemy sudah terdaftar
    public boolean supportsEnemy(EnemyType type) {

        return enemyCreators.containsKey(type);
    }

    // Membuat enemy berdasarkan data spawn
    public Enemy createEnemy(EnemySpawn spawn) {

        Objects.requireNonNull(spawn);

        Function<EnemySpawn, Enemy> creator =
            enemyCreators.get(spawn.type());

        if (creator == null) {

            throw new IllegalStateException(
                "Enemy creator is not registered: "
                    + spawn.type()
            );
        }

        return creator.apply(spawn);
    }
}
