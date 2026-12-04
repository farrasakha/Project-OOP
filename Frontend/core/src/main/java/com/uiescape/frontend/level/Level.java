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

public class Level {

    // Lokasi map setiap level.
    private static final String[] MAP_PATHS = {
        "maplevelsatu/mapdua.tmx",
        "maplevelsatu/maptiga.tmx"
    };

    // Menentukan level yang tersedia.
    private static final boolean[] READY = {
        true, true
    };

    private final int stageIndex;

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;

    private final OrthographicCamera camera;
    private final FitViewport viewport;

    private final float worldWidth;
    private final float worldHeight;

    private final int[] backgroundLayers;
    private final int[] foregroundLayers;

    // Menyimpan seluruh collision map.
    private final Array<Polygon> collisionShapes =
        new Array<>();

    private final EarClippingTriangulator triangulator =
        new EarClippingTriangulator();

    // Polygon untuk pengecekan tabrakan.
    private final Polygon obstacleTest = new Polygon(
        new float[] {
            0, 0, 1, 0, 1, 1, 0, 1
        }
    );

    // Menyimpan item pada level.
    private final Array<Coin> coins = new Array<>();
    private final Array<Key> keys = new Array<>();
    private final Array<Chest> chests = new Array<>();

    // Chest khusus Level 1.
    private Chest bananaChest;
    private Chest heartChest;

    // Menyimpan chest Level 2 berdasarkan identitas.
    private final Chest[] levelTwoChests = new Chest[5];

    // Texture untuk item dan chest.
    private Texture itemSheet;
    private Texture chestSheet;

    private TextureRegion coinImage;
    private TextureRegion keyImage;
    private TextureRegion heartImage;

    private TextureRegion closedChestImage;
    private TextureRegion openedChestImage;

    // Texture reward khusus Level 2.
    private Texture nutTexture;
    private Texture collectibleTexture;

    private TextureRegion nutImage;
    private TextureRegion collectibleImage;

    // Posisi objek gameplay.
    private final Rectangle playerSpawn;
    private final Rectangle monkeySpawn;
    private final Rectangle exchangeTable;
    private final Rectangle exit;

    private final int coinCost;

    private final float patrolMinY;
    private final float patrolMaxY;

    // Jenis reward yang tersedia.
    public enum ChestReward {

        BANANA,
        NUT,
        HEART,
        COLLECTIBLE,
        NONE
    }

    // =========================
    // LEVEL LOADING
    // =========================

    // Memeriksa ketersediaan file map.
    public static boolean isReady(int stageIndex) {

        return stageIndex >= 0
            && stageIndex < MAP_PATHS.length
            && READY[stageIndex]
            && Gdx.files.internal(
            MAP_PATHS[stageIndex]
        ).exists();
    }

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
        int mapWidth =
            map.getProperties().get(
                "width", Integer.class
            );

        int mapHeight =
            map.getProperties().get(
                "height", Integer.class
            );

        int tileWidth =
            map.getProperties().get(
                "tilewidth", Integer.class
            );

        int tileHeight =
            map.getProperties().get(
                "tileheight", Integer.class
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

        // Memisahkan layer belakang dan depan player.
        IntArray background = new IntArray();
        IntArray foreground = new IntArray();

        for (int i = 0;
             i < map.getLayers().getCount();
             i++) {

            MapLayer layer =
                map.getLayers().get(i);

            if (!(layer instanceof TiledMapTileLayer)) {
                continue;
            }

            if ("Foreground".equalsIgnoreCase(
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

        // Membaca item dari object layer Tiled.
        loadEntities("Coins", "coin");
        loadEntities("Keys", "key");
        loadEntities("Chests", "chest");

        // Membaca posisi player.
        playerSpawn = readRectangle(
            "PlayerSpawn",
            210, 12, 12, 20
        );

        // Membaca posisi monyet.
        monkeySpawn = readRectangle(
            "Monkey",
            243, 138, 16, 16
        );

        // Membaca area interaksi exchange table.
        exchangeTable = readRectangle(
            "ExchangeTable",
            33, 170, 25, 22
        );

        // Membaca area keluar level.
        exit = readRectangle(
            "Exit",
            254, 220, 19, 16
        );

        // Membaca harga penukaran peta.
        coinCost = Math.max(
            1,
            (int) readNumber(
                "ExchangeTable",
                "coinCost",
                3
            )
        );

        // Membaca batas patroli monyet.
        patrolMinY = readNumber(
            "Monkey",
            "patrolMinY",
            120
        );

        patrolMaxY = readNumber(
            "Monkey",
            "patrolMaxY",
            170
        );
    }

    // =========================
    // GAMEPLAY OBJECTS
    // =========================

    // Mengambil objek dari layer Gameplay.
    private MapObject getGameplayObject(
        String name
    ) {

        MapLayer layer =
            map.getLayers().get("Gameplay");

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

        MapObject object =
            getGameplayObject(name);

        if (object instanceof RectangleMapObject) {

            Rectangle rect =
                ((RectangleMapObject) object)
                    .getRectangle();

            if (rect.width > 0f
                && rect.height > 0f) {

                return new Rectangle(rect);
            }
        }

        // Menggunakan posisi cadangan jika belum tersedia.
        Gdx.app.log(
            "Level",
            "Using fallback position for " + name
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
        String name,
        String property,
        float fallback
    ) {

        MapObject object =
            getGameplayObject(name);

        if (object == null) {
            return fallback;
        }

        Object value =
            object.getProperties().get(property);

        if (value instanceof Number) {

            return ((Number) value).floatValue();
        }

        return fallback;
    }

    // =========================
    // COLLISION SYSTEM
    // =========================

    // Membaca collision dari object layer.
    private void loadCollision() {

        MapLayer layer =
            map.getLayers().get("Collision");

        if (layer == null) {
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

    // Mengubah rectangle menjadi polygon.
    private void addRectangleCollision(
        Rectangle rect
    ) {

        if (rect.width <= 0f
            || rect.height <= 0f) {

            return;
        }

        collisionShapes.add(new Polygon(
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
        ));
    }

    // Membagi polygon kompleks menjadi segitiga.
    private void addPolygonCollision(
        float[] vertices
    ) {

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

            collisionShapes.add(new Polygon(
                new float[] {
                    ax, ay,
                    bx, by,
                    cx, cy
                }
            ));
        }
    }

    // Mengambil seluruh collision map.
    public Array<Polygon> getCollisions() {

        return collisionShapes;
    }

    // Memeriksa tabrakan dengan obstacle.
    public boolean hitsObstacle(
        Rectangle bounds
    ) {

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
    // ITEM TEXTURES
    // =========================

    // Memuat texture dengan pixel yang tajam.
    private Texture loadTexture(String path) {

        Texture texture = new Texture(path);

        texture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        return texture;
    }

    // Memuat seluruh gambar item.
    private void loadItemTextures() {

        // Sprite coin, key, dan heart.
        itemSheet = loadTexture(
            "ui/dungeons_demo.png"
        );

        coinImage = new TextureRegion(
            itemSheet,
            193, 81, 12, 13
        );

        keyImage = new TextureRegion(
            itemSheet,
            193, 65, 13, 17
        );

        heartImage = new TextureRegion(
            itemSheet,
            210, 81, 12, 13
        );

        // Sprite chest tertutup dan terbuka.
        chestSheet = loadTexture(
            "ui/dungeons_demo_animated.png"
        );

        closedChestImage = new TextureRegion(
            chestSheet,
            4, 88, 24, 24
        );

        openedChestImage = new TextureRegion(
            chestSheet,
            100, 88, 24, 24
        );

        // Reward tambahan khusus Level 2.
        if (isLevelTwo()) {

            nutTexture = createNutTexture();

            nutImage =
                new TextureRegion(nutTexture);

            collectibleTexture =
                createCollectibleTexture();

            collectibleImage =
                new TextureRegion(collectibleTexture);
        }
    }

    // Membuat sprite sementara untuk kacang.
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

        // Bagian luar kacang.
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

        Texture texture = new Texture(pixmap);

        texture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        pixmap.dispose();

        return texture;
    }

    // Membuat sprite sementara collectible.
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

        // Outline artefak.
        pixmap.setColor(
            0.43f, 0.27f, 0.05f, 1f
        );

        pixmap.fillTriangle(
            8, 0, 0, 8, 8, 15
        );

        pixmap.fillTriangle(
            8, 0, 15, 8, 8, 15
        );

        // Warna emas.
        pixmap.setColor(
            0.93f, 0.68f, 0.12f, 1f
        );

        pixmap.fillTriangle(
            8, 2, 2, 8, 8, 13
        );

        pixmap.fillTriangle(
            8, 2, 13, 8, 8, 13
        );

        // Efek kilauan.
        pixmap.setColor(
            1f, 0.94f, 0.48f, 1f
        );

        pixmap.fillRectangle(7, 4, 2, 8);
        pixmap.fillRectangle(4, 7, 8, 2);

        Texture texture = new Texture(pixmap);

        texture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        pixmap.dispose();

        return texture;
    }

    // =========================
    // ENTITY LOADING
    // =========================

    // Membaca rectangle item dari Tiled.
    private void loadEntities(
        String layerName,
        String type
    ) {

        MapLayer layer =
            map.getLayers().get(layerName);

        if (layer == null) {
            return;
        }

        for (MapObject object : layer.getObjects()) {

            if (object instanceof RectangleMapObject) {

                Rectangle rect =
                    ((RectangleMapObject) object)
                        .getRectangle();

                createEntity(
                    type,
                    object.getName(),
                    rect
                );
            }
        }
    }

    // Membuat objek game berdasarkan tipe.
    private void createEntity(
        String type,
        String name,
        Rectangle rect
    ) {

        switch (type) {

            case "coin":

                coins.add(new Coin(
                    rect.x,
                    rect.y,
                    coinImage
                ));

                break;

            case "key":

                keys.add(new Key(
                    rect.x,
                    rect.y,
                    keyImage
                ));

                break;

            case "chest":

                Chest chest = new Chest(
                    rect.x,
                    rect.y,
                    closedChestImage,
                    openedChestImage
                );

                chests.add(chest);

                // Menentukan reward sesuai level.
                if (isLevelTwo()) {

                    registerLevelTwoChest(
                        name,
                        chest
                    );

                } else {

                    // Chest khusus Level 1.
                    if ("Chest1".equals(name)) {

                        bananaChest = chest;

                    } else if (
                        "Chest2".equals(name)
                    ) {

                        heartChest = chest;
                    }
                }

                // Menambahkan collision chest.
                addRectangleCollision(
                    chest.getCollisionBounds()
                );

                break;

            default:

                Gdx.app.error(
                    "Level",
                    "Unknown entity: " + type
                );
        }
    }

    // =========================
    // LEVEL 2 CHEST SYSTEM
    // =========================

    // Mendaftarkan chest berdasarkan nama di Tiled.
    private void registerLevelTwoChest(
        String name,
        Chest chest
    ) {

        for (int i = 0;
             i < levelTwoChests.length;
             i++) {

            String expectedName =
                "Chest" + (i + 1);

            if (expectedName.equals(name)) {

                // Mencegah nama chest yang sama.
                if (levelTwoChests[i] != null) {

                    Gdx.app.error(
                        "Level",
                        "Duplicate chest: " + name
                    );

                    return;
                }

                levelTwoChests[i] = chest;

                return;
            }
        }

        Gdx.app.error(
            "Level",
            "Invalid chest name: " + name
        );
    }

    // Mengambil identitas chest untuk menentukan reward.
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

    // Menentukan isi chest berdasarkan level.
    public ChestReward getChestReward(Chest chest) {

        if (chest == null) {
            return ChestReward.NONE;
        }

        // Reward chest Level 1.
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
        switch (getChestNumber(chest)) {

            // Chest dekat spawn berisi senjata.
            case 1:

                return ChestReward.NUT;

            // Tiga chest berisi pemulihan nyawa.
            case 2:
            case 3:
            case 4:

                return ChestReward.HEART;

            // Chest rahasia berisi collectible.
            case 5:

                return ChestReward.COLLECTIBLE;

            default:

                return ChestReward.NONE;
        }
    }

    // =========================
    // RENDERING
    // =========================

    // Merender map di belakang player.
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

    public int getStageIndex() {

        return stageIndex;
    }

    public OrthographicCamera getCamera() {

        return camera;
    }

    public TiledMap getMap() {

        return map;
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

    public Rectangle getMonkeySpawn() {

        return new Rectangle(monkeySpawn);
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

        return patrolMinY;
    }

    public float getPatrolMaxY() {

        return patrolMaxY;
    }

    // =========================
    // RESOURCE CLEANUP
    // =========================

    // Melepaskan resource saat level berganti.
    public void dispose() {

        renderer.dispose();
        map.dispose();

        itemSheet.dispose();
        chestSheet.dispose();

        if (nutTexture != null) {

            nutTexture.dispose();
        }

        if (collectibleTexture != null) {

            collectibleTexture.dispose();
        }
    }
}
