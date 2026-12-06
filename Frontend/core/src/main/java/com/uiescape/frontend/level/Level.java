package com.uiescape.frontend.level;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

import com.badlogic.gdx.math.EarClippingTriangulator;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.ShortArray;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.uiescape.frontend.items.Coin;
import com.uiescape.frontend.items.Key;
import com.uiescape.frontend.items.Chest;
import com.uiescape.frontend.items.MapPickup;

import com.uiescape.frontend.enemy.Enemy;
import com.uiescape.frontend.enemy.Monkey;

import com.uiescape.frontend.level.EntityFactory.EnemyType;
import com.uiescape.frontend.level.EntityFactory.EnemySpawn;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.BiConsumer;

public class Level {

    private static final String TAG = "Level";

    // =========================
    // LEVEL CONFIGURATION
    // =========================

    private static final String[] MAP_PATHS = {
        MapKeys.LEVEL_ONE_MAP,
        MapKeys.LEVEL_TWO_MAP,
        MapKeys.LEVEL_THREE_MAP
    };

    private static final boolean[] READY = {
        true,
        true,
        true
    };

    private static final String ACORN_PATH =
        "projectiles/acorn.png";

    private static final String TREASURE_PATH =
        "items/treasure_items.png";

    private final int stageIndex;

    // =========================
    // MAP AND CAMERA
    // =========================

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final OrthographicCamera camera;
    private final FitViewport viewport;

    private final float worldWidth;
    private final float worldHeight;

    private final int[] backgroundLayers;
    private final int[] foregroundLayers;

    // =========================
    // COLLISION SYSTEM
    // =========================

    private final Array<Polygon> collisionShapes =
        new Array<>();

    private final EarClippingTriangulator triangulator =
        new EarClippingTriangulator();

    private final Polygon obstacleTest = new Polygon(
        new float[] {
            0, 0,
            1, 0,
            1, 1,
            0, 1
        }
    );

    // =========================
    // ITEMS
    // =========================

    private final Array<Coin> coins = new Array<>();
    private final Array<Key> keys = new Array<>();
    private final Array<Chest> chests = new Array<>();

    private final Array<MapPickup> mapPickups =
        new Array<>();

    // Chest khusus Level 1.
    private Chest bananaChest;
    private Chest heartChest;

    // Chest khusus Level 2.
    private final Chest[] levelTwoChests =
        new Chest[5];

    public enum ChestReward {
        BANANA,
        NUT,
        HEART,
        COLLECTIBLE,
        NONE
    }

    // =========================
    // TEXTURE RESOURCES
    // =========================

    private Texture itemSheet;
    private Texture chestSheet;

    private Texture nutTexture;
    private Texture collectibleTexture;
    private Texture mapPickupTexture;

    private TextureRegion coinImage;
    private TextureRegion keyImage;
    private TextureRegion heartImage;

    private TextureRegion closedChestImage;
    private TextureRegion openedChestImage;

    private TextureRegion nutImage;
    private TextureRegion collectibleImage;
    private TextureRegion mapPickupImage;

    // =========================
    // GAMEPLAY OBJECTS
    // =========================

    private final Rectangle playerSpawn;
    private final Rectangle exchangeTable;
    private final Rectangle exit;

    private final int coinCost;

    private final EntityFactory factory;

    private final EnemySpawn monkeyData;

    private final List<EnemySpawn> enemySpawns;

    // =========================
    // LEVEL AVAILABILITY
    // =========================

    public static boolean isReady(int stageIndex) {

        return stageIndex >= 0
            && stageIndex < MAP_PATHS.length
            && READY[stageIndex]
            && Gdx.files.internal(
            MAP_PATHS[stageIndex]
        ).exists();
    }

    public static int getStageCount() {
        return MAP_PATHS.length;
    }

    // =========================
    // CONSTRUCTOR
    // =========================

    public Level() {
        this(0);
    }

    public Level(int stageIndex) {

        if (!isReady(stageIndex)) {

            throw new IllegalArgumentException(
                "Level is not ready: " + stageIndex
            );
        }

        this.stageIndex = stageIndex;

        // Memuat map dari Tiled.
        map = new TmxMapLoader().load(
            MAP_PATHS[stageIndex]
        );

        renderer =
            new OrthogonalTiledMapRenderer(map);

        // Mengambil ukuran map dan tile.
        int mapWidth = map.getProperties().get(
            MapKeys.WIDTH,
            Integer.class
        );

        int mapHeight = map.getProperties().get(
            MapKeys.HEIGHT,
            Integer.class
        );

        int tileWidth = map.getProperties().get(
            MapKeys.TILE_WIDTH,
            Integer.class
        );

        int tileHeight = map.getProperties().get(
            MapKeys.TILE_HEIGHT,
            Integer.class
        );

        worldWidth = mapWidth * tileWidth;
        worldHeight = mapHeight * tileHeight;

        // Kamera statis menampilkan seluruh map.
        camera = new OrthographicCamera();

        viewport = new FitViewport(
            worldWidth,
            worldHeight,
            camera
        );

        resize(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        // Memisahkan layer background dan foreground.
        IntArray background = new IntArray();
        IntArray foreground = new IntArray();

        for (int i = 0;
             i < map.getLayers().getCount();
             i++) {

            MapLayer layer = map.getLayers().get(i);

            if (!(layer instanceof TiledMapTileLayer)) {
                continue;
            }

            if (MapKeys.FOREGROUND.equalsIgnoreCase(
                layer.getName()
            )) {

                foreground.add(i);

            } else {

                background.add(i);
            }
        }

        backgroundLayers = background.toArray();
        foregroundLayers = foreground.toArray();

        // Memuat collision dan texture item.
        loadCollision();
        loadItemTextures();

        // Inisialisasi EntityFactory.
        factory = new EntityFactory(
            coinImage,
            keyImage,
            closedChestImage,
            openedChestImage
        );

        // Coin, key, dan chest hanya tersedia
        // pada Level 1 dan Level 2.
        if (!isLevelThree()) {

            loadItems(
                MapKeys.COINS,
                factory::createCoin,
                (name, coin) -> coins.add(coin)
            );

            loadItems(
                MapKeys.KEYS,
                factory::createKey,
                (name, key) -> keys.add(key)
            );

            loadItems(
                MapKeys.CHESTS,
                factory::createChest,
                this::registerChest
            );
        }

        List<EnemySpawn> spawns = new ArrayList<>();

        if (isLevelThree()) {

            // =========================
            // LEVEL 3 CONFIGURATION
            // =========================

            // PlayerSpawn sebelum gerbang.
            // Tiled X = 155, Y = 215.
            // LibGDX Y = 240 - 215 - 20 = 5.
            playerSpawn = readRectangle(
                MapKeys.PLAYER_SPAWN,
                155f,
                5f,
                12f,
                20f
            );

            // Tidak ada meja penukaran peta.
            exchangeTable = new Rectangle(
                -1000f,
                -1000f,
                0f,
                0f
            );

            // Tidak ada Exit.
            exit = new Rectangle(
                -1000f,
                -1000f,
                0f,
                0f
            );

            // Tidak ada monyet dan harga peta.
            monkeyData = null;
            coinCost = 0;

            // Lizard1
            // Tiled X = 82, Y = 60.
            spawns.add(readLevelThreeLizard(
                MapKeys.LIZARD_ONE,
                82f,
                164f,
                82f,
                220f,
                1
            ));

            // Lizard2
            // Tiled X = 240, Y = 78.
            spawns.add(readLevelThreeLizard(
                MapKeys.LIZARD_TWO,
                240f,
                146f,
                65f,
                240f,
                -1
            ));

            // Lizard3
            // Tiled X = 50, Y = 105.
            spawns.add(readLevelThreeLizard(
                MapKeys.LIZARD_THREE,
                50f,
                119f,
                50f,
                248f,
                1
            ));

            // Lizard4
            // Tiled X = 238, Y = 127.
            spawns.add(readLevelThreeLizard(
                MapKeys.LIZARD_FOUR,
                238f,
                97f,
                65f,
                238f,
                -1
            ));

            // Lizard5
            // Tiled X = 98, Y = 158.
            spawns.add(readLevelThreeLizard(
                MapKeys.LIZARD_FIVE,
                98f,
                66f,
                98f,
                205f,
                1
            ));

            // Memuat tiga peta Level 3.
            loadLevelThreeMapPickups();

        } else if (isLevelTwo()) {

            // =========================
            // LEVEL 2 CONFIGURATION
            // =========================

            playerSpawn = readRectangle(
                MapKeys.PLAYER_SPAWN,
                33.5f,
                6.5f,
                12f,
                20f
            );

            exchangeTable = readRectangle(
                MapKeys.EXCHANGE_TABLE,
                560f,
                96f,
                34f,
                24f
            );

            exit = readRectangle(
                MapKeys.EXIT,
                578.917f,
                299.41667f,
                24f,
                16f
            );

            // Posisi dan batas patrol monyet.
            monkeyData = readEnemy(
                MapKeys.MONKEY_ONE,
                EnemyType.MONKEY,
                325f,
                120f,
                325f,
                325f,
                100f,
                145f
            );

            spawns.add(monkeyData);

            // Posisi dan batas patrol biawak.
            spawns.add(readEnemy(
                MapKeys.LIZARD_ONE,
                EnemyType.LIZARD,
                550f,
                44f,
                550f,
                590f,
                44f,
                44f
            ));

            // Tupai berada pada posisi tetap.
            spawns.add(readEnemy(
                MapKeys.SQUIRREL_ONE,
                EnemyType.SQUIRREL,
                90f,
                265f,
                90f,
                90f,
                265f,
                265f
            ));

            // Harga peta berdasarkan seluruh coin.
            coinCost = coins.size;

            if (coinCost == 0) {

                Gdx.app.error(
                    TAG,
                    "Level 2 has no coins. "
                        + "Check the Coins object layer."
                );
            }

        } else {

            // =========================
            // LEVEL 1 CONFIGURATION
            // =========================

            playerSpawn = readRectangle(
                MapKeys.PLAYER_SPAWN,
                210f,
                12f,
                12f,
                20f
            );

            exchangeTable = readRectangle(
                MapKeys.EXCHANGE_TABLE,
                33f,
                170f,
                25f,
                22f
            );

            exit = readRectangle(
                MapKeys.EXIT,
                254f,
                220f,
                19f,
                16f
            );

            monkeyData = readEnemy(
                MapKeys.MONKEY,
                EnemyType.MONKEY,
                243f,
                138f,
                243f,
                243f,
                120f,
                170f
            );

            spawns.add(monkeyData);

            coinCost = Math.max(
                1,
                (int) readNumber(
                    MapKeys.EXCHANGE_TABLE,
                    MapKeys.COIN_COST,
                    3f
                )
            );
        }

        // Menyimpan data enemy dalam list read-only.
        enemySpawns = List.copyOf(spawns);

        validateLevelData();

        // Menampilkan informasi level pada console.
        Gdx.app.log(
            TAG,
            "Loaded Stage " + (stageIndex + 1)
                + " | World: " + worldWidth
                + " x " + worldHeight
                + " | Coins: " + coins.size
                + " | Keys: " + keys.size
                + " | Chests: " + chests.size
                + " | Map pickups: " + mapPickups.size
                + " | Map cost: " + coinCost
                + " | Enemy spawns: " + enemySpawns.size()
        );
    }

    // =========================
    // GAMEPLAY OBJECTS
    // =========================

    // Mengambil objek dari layer Gameplay.
    private MapObject getGameplayObject(String name) {

        MapLayer layer = map.getLayers().get(
            MapKeys.GAMEPLAY
        );

        if (layer == null) {
            return null;
        }

        return layer.getObjects().get(name);
    }

    // Membaca posisi dan ukuran rectangle.
    private Rectangle readRectangle(
        String name,
        float x,
        float y,
        float width,
        float height
    ) {

        MapObject object = getGameplayObject(name);

        if (object instanceof RectangleMapObject) {

            Rectangle rect =
                ((RectangleMapObject) object)
                    .getRectangle();

            if (rect.width > 0f
                && rect.height > 0f) {

                return new Rectangle(rect);
            }
        }

        // Menggunakan posisi cadangan jika objek tidak ada.
        Gdx.app.log(
            TAG,
            "Missing or invalid object: " + name
                + ". Using fallback position ("
                + x + ", " + y + ")"
        );

        return new Rectangle(
            x,
            y,
            width,
            height
        );
    }

    // Membaca custom property berupa angka.
    private float readNumber(
        String objectName,
        String propertyName,
        float fallback
    ) {

        MapObject object =
            getGameplayObject(objectName);

        if (object == null) {
            return fallback;
        }

        Object value = object.getProperties().get(
            propertyName
        );

        // Mendukung property float dan integer.
        if (value instanceof Number) {

            float result =
                ((Number) value).floatValue();

            return Float.isFinite(result)
                ? result
                : fallback;
        }

        // Mendukung property berbentuk string.
        if (value instanceof String) {

            try {

                float result = Float.parseFloat(
                    ((String) value).trim()
                );

                if (Float.isFinite(result)) {
                    return result;
                }

            } catch (NumberFormatException exception) {

                Gdx.app.log(
                    TAG,
                    "Invalid property: "
                        + objectName + "." + propertyName
                );
            }
        }

        return fallback;
    }

    // =========================
    // ENEMY SPAWN DATA
    // =========================

    private EnemySpawn readEnemy(
        String name,
        EnemyType expectedType,
        float fallbackX,
        float fallbackY,
        float fallbackMinX,
        float fallbackMaxX,
        float fallbackMinY,
        float fallbackMaxY
    ) {

        Rectangle rect = readRectangle(
            name,
            fallbackX,
            fallbackY,
            16f,
            16f
        );

        // Memeriksa kesesuaian tipe enemy.
        MapObject object = getGameplayObject(name);

        if (object != null) {

            Object value = object.getProperties().get(
                MapKeys.ENEMY_TYPE
            );

            if (value != null) {

                try {

                    EnemyType configuredType =
                        EnemyType.valueOf(
                            value.toString()
                                .trim()
                                .toUpperCase(Locale.ROOT)
                        );

                    if (configuredType != expectedType) {

                        Gdx.app.error(
                            TAG,
                            name + " has incorrect enemyType. "
                                + "Expected: " + expectedType
                                + ". Using expected type."
                        );
                    }

                } catch (IllegalArgumentException exception) {

                    Gdx.app.error(
                        TAG,
                        "Unknown enemyType for " + name
                    );
                }
            }
        }

        // Membaca batas patrol horizontal.
        float minX = readNumber(
            name,
            MapKeys.PATROL_MIN_X,
            fallbackMinX
        );

        float maxX = readNumber(
            name,
            MapKeys.PATROL_MAX_X,
            fallbackMaxX
        );

        // Membaca batas patrol vertikal.
        float minY = readNumber(
            name,
            MapKeys.PATROL_MIN_Y,
            fallbackMinY
        );

        float maxY = readNumber(
            name,
            MapKeys.PATROL_MAX_Y,
            fallbackMaxY
        );

        float lowerX = Math.min(minX, maxX);
        float upperX = Math.max(minX, maxX);

        float lowerY = Math.min(minY, maxY);
        float upperY = Math.max(minY, maxY);

        return new EnemySpawn(
            name,
            expectedType,
            rect.x,
            rect.y,
            rect.width,
            rect.height,
            lowerX,
            upperX,
            lowerY,
            upperY
        );
    }

    // Membaca konfigurasi biawak khusus Level 3.
    private EnemySpawn readLevelThreeLizard(
        String name,
        float fallbackX,
        float fallbackY,
        float fallbackMinX,
        float fallbackMaxX,
        int fallbackDirection
    ) {

        int startDirection = readNumber(
            name,
            MapKeys.START_DIRECTION,
            fallbackDirection
        ) < 0f ? -1 : 1;

        EnemySpawn spawn = readEnemy(
            name,
            EnemyType.LIZARD,
            fallbackX,
            fallbackY,
            fallbackMinX,
            fallbackMaxX,
            fallbackY,
            fallbackY
        );

        // Patrol Level 3 hanya bergerak horizontal.
        // Posisi Y mengikuti koordinat spawn.
        return new EnemySpawn(
            spawn.name(),
            spawn.type(),
            spawn.x(),
            spawn.y(),
            spawn.width(),
            spawn.height(),
            spawn.minX(),
            spawn.maxX(),
            spawn.y(),
            spawn.y(),
            startDirection
        );
    }

    // Membuat monyet menggunakan Factory.
    public Monkey createMonkey() {

        return (Monkey) factory.createEnemy(
            monkeyData
        );
    }

    // Membuat enemy berdasarkan data spawn.
    public Enemy createEnemy(EnemySpawn spawn) {

        return factory.createEnemy(spawn);
    }

    // Mendaftarkan pembuat enemy baru.
    public void registerEnemyCreator(
        EnemyType type,
        Function<EnemySpawn, Enemy> creator
    ) {

        factory.registerEnemyCreator(
            type,
            creator
        );
    }

    // Memeriksa apakah tipe enemy tersedia.
    public boolean supportsEnemy(EnemyType type) {

        return factory.supportsEnemy(type);
    }

    // Mengambil seluruh data spawn enemy.
    public List<EnemySpawn> getEnemySpawns() {

        return enemySpawns;
    }

    // =========================
    // ITEM LOADING
    // =========================

    // Memuat tiga peta khusus Level 3.
    private void loadLevelThreeMapPickups() {

        mapPickupTexture = loadTexture(
            TREASURE_PATH
        );

        // Sprite peta pada baris 7, kolom 6.
        mapPickupImage = new TextureRegion(
            mapPickupTexture,
            160,
            192,
            32,
            32
        );

        // MapPickup1
        // Tiled X = 122, Y = 106.
        mapPickups.add(
            factory.createMapPickup(
                readRectangle(
                    MapKeys.MAP_PICKUP_ONE,
                    122f,
                    122f,
                    12f,
                    12f
                ),
                mapPickupImage
            )
        );

        // MapPickup2
        // Tiled X = 200, Y = 82.
        mapPickups.add(
            factory.createMapPickup(
                readRectangle(
                    MapKeys.MAP_PICKUP_TWO,
                    200f,
                    146f,
                    12f,
                    12f
                ),
                mapPickupImage
            )
        );

        // MapPickup3
        // Tiled X = 154, Y = 128.
        mapPickups.add(
            factory.createMapPickup(
                readRectangle(
                    MapKeys.MAP_PICKUP_THREE,
                    154f,
                    100f,
                    12f,
                    12f
                ),
                mapPickupImage
            )
        );
    }

    // Membaca item dan membuatnya melalui Factory.
    private <T> void loadItems(
        String layerName,
        Function<Rectangle, T> creator,
        BiConsumer<String, T> register
    ) {

        MapLayer layer = map.getLayers().get(layerName);

        if (layer == null) {

            Gdx.app.error(
                TAG,
                "Missing item layer: " + layerName
            );

            return;
        }

        for (MapObject object : layer.getObjects()) {

            if (object instanceof RectangleMapObject) {

                Rectangle position =
                    ((RectangleMapObject) object)
                        .getRectangle();

                T entity = creator.apply(position);

                register.accept(
                    object.getName(),
                    entity
                );

            } else {

                Gdx.app.log(
                    TAG,
                    "Unsupported item object: "
                        + object.getName()
                );
            }
        }
    }

    // =========================
    // CHEST REGISTRATION
    // =========================

    private void registerChest(
        String name,
        Chest chest
    ) {

        if (isLevelTwo()) {

            if (!registerLevelTwoChest(name, chest)) {
                return;
            }

        } else {

            if (MapKeys.CHEST_ONE.equals(name)) {

                bananaChest = chest;

            } else if (
                MapKeys.CHEST_TWO.equals(name)
            ) {

                heartChest = chest;
            }
        }

        chests.add(chest);

        // Menambahkan collision chest.
        addRectangleCollision(
            chest.getCollisionBounds()
        );
    }

    // Mendaftarkan identitas chest Level 2.
    private boolean registerLevelTwoChest(
        String name,
        Chest chest
    ) {

        for (int i = 0;
             i < levelTwoChests.length;
             i++) {

            String expectedName =
                MapKeys.chestName(i + 1);

            if (!expectedName.equals(name)) {
                continue;
            }

            if (levelTwoChests[i] != null) {

                Gdx.app.error(
                    TAG,
                    "Duplicate chest: " + name
                );

                return false;
            }

            levelTwoChests[i] = chest;

            return true;
        }

        Gdx.app.error(
            TAG,
            "Invalid chest name: " + name
        );

        return false;
    }

    // Mengambil nomor chest berdasarkan identitas.
    public int getChestNumber(Chest chest) {

        if (chest == null) {
            return -1;
        }

        for (int i = 0;
             i < levelTwoChests.length;
             i++) {

            if (levelTwoChests[i] == chest) {
                return i + 1;
            }
        }

        return -1;
    }

    // Menentukan reward berdasarkan chest dan level.
    public ChestReward getChestReward(Chest chest) {

        if (chest == null) {
            return ChestReward.NONE;
        }

        // Reward Level 1.
        if (!isLevelTwo()) {

            if (chest == bananaChest) {
                return ChestReward.BANANA;
            }

            if (chest == heartChest) {
                return ChestReward.HEART;
            }

            return ChestReward.NONE;
        }

        // Reward Level 2 tanpa syarat urutan.
        return switch (getChestNumber(chest)) {

            case 1 -> ChestReward.NUT;

            case 2, 3, 4 -> ChestReward.HEART;

            case 5 -> ChestReward.COLLECTIBLE;

            default -> ChestReward.NONE;
        };
    }

    // =========================
    // COLLISION SYSTEM
    // =========================

    // Membaca collision dari object layer Tiled.
    private void loadCollision() {

        MapLayer layer = map.getLayers().get(
            MapKeys.COLLISION
        );

        if (layer == null) {

            Gdx.app.error(
                TAG,
                "Missing collision layer."
            );

            return;
        }

        for (MapObject object : layer.getObjects()) {

            if (object instanceof PolygonMapObject) {

                Polygon polygon =
                    ((PolygonMapObject) object)
                        .getPolygon();

                addPolygonCollision(
                    polygon.getTransformedVertices()
                );

            } else if (
                object instanceof RectangleMapObject
            ) {

                Rectangle rect =
                    ((RectangleMapObject) object)
                        .getRectangle();

                addRectangleCollision(rect);
            }
        }
    }

    // Mengubah rectangle collision menjadi polygon.
    private void addRectangleCollision(Rectangle rect) {

        if (rect.width <= 0f
            || rect.height <= 0f) {

            return;
        }

        collisionShapes.add(
            new Polygon(
                new float[] {

                    rect.x,
                    rect.y,

                    rect.x + rect.width,
                    rect.y,

                    rect.x + rect.width,
                    rect.y + rect.height,

                    rect.x,
                    rect.y + rect.height
                }
            )
        );
    }

    // Membagi polygon kompleks menjadi segitiga.
    private void addPolygonCollision(float[] vertices) {

        if (vertices.length < 6) {
            return;
        }

        ShortArray indices =
            triangulator.computeTriangles(vertices);

        for (int i = 0;
             i < indices.size;
             i += 3) {

            int a = indices.get(i) * 2;
            int b = indices.get(i + 1) * 2;
            int c = indices.get(i + 2) * 2;

            float ax = vertices[a];
            float ay = vertices[a + 1];

            float bx = vertices[b];
            float by = vertices[b + 1];

            float cx = vertices[c];
            float cy = vertices[c + 1];

            // Mengabaikan segitiga tanpa luas.
            float area =
                (bx - ax) * (cy - ay)
                    - (by - ay) * (cx - ax);

            if (Math.abs(area) < 0.001f) {
                continue;
            }

            collisionShapes.add(
                new Polygon(
                    new float[] {
                        ax, ay,
                        bx, by,
                        cx, cy
                    }
                )
            );
        }
    }

    // Mengambil seluruh collision map.
    public Array<Polygon> getCollisions() {

        return collisionShapes;
    }

    // Memeriksa apakah objek mengenai obstacle.
    public boolean hitsObstacle(Rectangle bounds) {

        obstacleTest.setPosition(
            bounds.x,
            bounds.y
        );

        obstacleTest.setScale(
            bounds.width,
            bounds.height
        );

        for (Polygon obstacle : collisionShapes) {

            if (Intersector.overlapConvexPolygons(
                obstacleTest,
                obstacle
            )) {

                return true;
            }
        }

        return false;
    }

    // =========================
    // TEXTURE LOADING
    // =========================

    // Memuat texture dengan pixel yang tetap tajam.
    private Texture loadTexture(String path) {

        Texture texture = new Texture(path);

        texture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        return texture;
    }

    // Memuat seluruh texture item.
    private void loadItemTextures() {

        // Sprite coin, key, dan heart.
        itemSheet = loadTexture(
            "ui/dungeons_demo.png"
        );

        coinImage = new TextureRegion(
            itemSheet,
            193, 81,
            12, 13
        );

        keyImage = new TextureRegion(
            itemSheet,
            193, 65,
            13, 17
        );

        heartImage = new TextureRegion(
            itemSheet,
            210, 81,
            12, 13
        );

        // Sprite chest tertutup dan terbuka.
        chestSheet = loadTexture(
            "ui/dungeons_demo_animated.png"
        );

        closedChestImage = new TextureRegion(
            chestSheet,
            4, 88,
            24, 24
        );

        openedChestImage = new TextureRegion(
            chestSheet,
            100, 88,
            24, 24
        );

        // Reward tambahan hanya tersedia di Level 2.
        if (!isLevelTwo()) {
            return;
        }

        // Memuat asset asli acorn.
        if (Gdx.files.internal(ACORN_PATH).exists()) {

            nutTexture = loadTexture(ACORN_PATH);

        } else {

            Gdx.app.log(
                TAG,
                "Acorn sprite missing. Using fallback."
            );

            nutTexture = createNutTexture();
        }

        nutImage = new TextureRegion(nutTexture);

        // Memuat asset hidden treasure.
        if (Gdx.files.internal(TREASURE_PATH).exists()) {

            collectibleTexture = loadTexture(
                TREASURE_PATH
            );

            // Memeriksa ukuran spritesheet.
            if (collectibleTexture.getWidth() >= 160
                && collectibleTexture.getHeight() >= 128) {

                // Permata ungu pada baris 4 kolom 5.
                collectibleImage = new TextureRegion(
                    collectibleTexture,
                    128, 96,
                    32, 32
                );

            } else {

                collectibleTexture.dispose();

                collectibleTexture =
                    createCollectibleTexture();

                collectibleImage = new TextureRegion(
                    collectibleTexture
                );

                Gdx.app.error(
                    TAG,
                    "Invalid treasure spritesheet dimensions."
                );
            }

        } else {

            Gdx.app.log(
                TAG,
                "Treasure sprite missing. Using fallback."
            );

            collectibleTexture =
                createCollectibleTexture();

            collectibleImage = new TextureRegion(
                collectibleTexture
            );
        }
    }

    // =========================
    // FALLBACK REWARD SPRITES
    // =========================

    // Sprite cadangan jika asset acorn tidak tersedia.
    private Texture createNutTexture() {

        Pixmap pixmap = new Pixmap(
            16,
            16,
            Pixmap.Format.RGBA8888
        );

        // Background transparan.
        pixmap.setColor(
            0f, 0f, 0f, 0f
        );

        pixmap.fill();

        // Outline kacang.
        pixmap.setColor(
            0.32f, 0.18f, 0.08f, 1f
        );

        pixmap.fillCircle(8, 9, 6);

        // Bagian utama kacang.
        pixmap.setColor(
            0.68f, 0.38f, 0.15f, 1f
        );

        pixmap.fillCircle(8, 9, 5);

        // Highlight.
        pixmap.setColor(
            0.88f, 0.62f, 0.30f, 1f
        );

        pixmap.fillCircle(6, 8, 3);

        // Bagian atas kacang.
        pixmap.setColor(
            0.35f, 0.22f, 0.10f, 1f
        );

        pixmap.fillRectangle(3, 4, 10, 3);
        pixmap.fillRectangle(7, 1, 2, 4);

        return createTextureFromPixmap(pixmap);
    }

    // Sprite cadangan jika treasure tidak tersedia.
    private Texture createCollectibleTexture() {

        Pixmap pixmap = new Pixmap(
            16,
            16,
            Pixmap.Format.RGBA8888
        );

        // Background transparan.
        pixmap.setColor(
            0f, 0f, 0f, 0f
        );

        pixmap.fill();

        // Outline permata.
        pixmap.setColor(
            0.30f, 0.12f, 0.42f, 1f
        );

        pixmap.fillTriangle(
            8, 0,
            0, 8,
            8, 15
        );

        pixmap.fillTriangle(
            8, 0,
            15, 8,
            8, 15
        );

        // Warna utama permata ungu.
        pixmap.setColor(
            0.68f, 0.35f, 0.90f, 1f
        );

        pixmap.fillTriangle(
            8, 2,
            2, 8,
            8, 13
        );

        pixmap.fillTriangle(
            8, 2,
            13, 8,
            8, 13
        );

        // Efek kilauan.
        pixmap.setColor(
            0.95f, 0.80f, 1f, 1f
        );

        pixmap.fillRectangle(7, 4, 2, 8);
        pixmap.fillRectangle(4, 7, 8, 2);

        return createTextureFromPixmap(pixmap);
    }

    // Mengubah Pixmap menjadi Texture.
    private Texture createTextureFromPixmap(Pixmap pixmap) {

        Texture texture = new Texture(pixmap);

        texture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        pixmap.dispose();

        return texture;
    }

    // =========================
    // LEVEL VALIDATION
    // =========================

    private void validateLevelData() {

        // Validasi khusus Level 3.
        if (isLevelThree()) {

            if (mapPickups.size != MapKeys.REQUIRED_MAP_PICKUPS
                || enemySpawns.size() != 5) {

                Gdx.app.error(
                    TAG,
                    "Invalid Level 3 entity count."
                );
            }

            if (collisionShapes.size == 0) {

                Gdx.app.error(
                    TAG,
                    "Level 3 has no collision shapes."
                );
            }
        }

        if (coinCost > coins.size) {

            Gdx.app.error(
                TAG,
                "Map cost is higher than available coins."
            );
        }

        if (keys.size < chests.size) {

            Gdx.app.log(
                TAG,
                "There are fewer keys than chests."
            );
        }

        // Memastikan seluruh chest Level 2 tersedia.
        if (isLevelTwo()) {

            for (int i = 0;
                 i < levelTwoChests.length;
                 i++) {

                if (levelTwoChests[i] == null) {

                    Gdx.app.error(
                        TAG,
                        "Missing " + MapKeys.chestName(i + 1)
                    );
                }
            }
        }
    }

    // =========================
    // RENDERING
    // =========================

    // Merender layer di belakang player.
    public void renderBackground() {

        viewport.apply();

        camera.update();

        renderer.setView(camera);

        renderer.render(backgroundLayers);
    }

    // Merender seluruh item pada map.
    public void renderItems(SpriteBatch batch) {

        for (Coin coin : coins) {

            coin.render(batch);
        }

        for (Key key : keys) {

            key.render(batch);
        }

        for (Chest chest : chests) {

            chest.render(batch);
        }

        for (MapPickup pickup : mapPickups) {

            pickup.render(batch);
        }
    }

    // Merender layer di depan player.
    public void renderForeground() {

        if (foregroundLayers.length > 0) {

            renderer.render(foregroundLayers);
        }
    }

    // Menyesuaikan viewport dengan ukuran window.
    public void resize(
        int width,
        int height
    ) {

        viewport.update(
            width,
            height,
            true
        );
    }

    // =========================
    // GETTERS
    // =========================

    public boolean isLevelTwo() {

        return stageIndex == 1;
    }

    public boolean isLevelThree() {

        return stageIndex == 2;
    }

    public int getStageIndex() {

        return stageIndex;
    }

    public TiledMap getMap() {

        return map;
    }

    public OrthographicCamera getCamera() {

        return camera;
    }

    public float getWorldWidth() {

        return worldWidth;
    }

    public float getWorldHeight() {

        return worldHeight;
    }

    public Array<Coin> getCoins() {

        return coins;
    }

    public Array<Key> getKeys() {

        return keys;
    }

    public Array<Chest> getChests() {

        return chests;
    }

    // Mengambil seluruh peta Level 3.
    public Array<MapPickup> getMapPickups() {

        return mapPickups;
    }

    public Chest getBananaChest() {

        return bananaChest;
    }

    public Chest getHeartChest() {

        return heartChest;
    }

    public TextureRegion getHeartImage() {

        return heartImage;
    }

    public TextureRegion getNutImage() {

        return nutImage;
    }

    public TextureRegion getCollectibleImage() {

        return collectibleImage;
    }

    public Rectangle getPlayerSpawn() {

        return new Rectangle(playerSpawn);
    }

    // API lama untuk Level 1 dan Level 2.
    public Rectangle getMonkeySpawn() {

        return new Rectangle(
            monkeyData.x(),
            monkeyData.y(),
            monkeyData.width(),
            monkeyData.height()
        );
    }

    public Rectangle getExchangeTable() {

        return new Rectangle(exchangeTable);
    }

    public Rectangle getExit() {

        return new Rectangle(exit);
    }

    public int getCoinCost() {

        return coinCost;
    }

    public float getPatrolMinY() {

        return monkeyData.minY();
    }

    public float getPatrolMaxY() {

        return monkeyData.maxY();
    }

    // =========================
    // RESOURCE CLEANUP
    // =========================

    // Melepaskan resource ketika level berganti.
    public void dispose() {

        renderer.dispose();

        map.dispose();

        if (itemSheet != null) {

            itemSheet.dispose();
        }

        if (chestSheet != null) {

            chestSheet.dispose();
        }

        if (nutTexture != null) {

            nutTexture.dispose();
        }

        if (collectibleTexture != null) {

            collectibleTexture.dispose();
        }

        if (mapPickupTexture != null) {

            mapPickupTexture.dispose();
        }
    }
}
