package com.uiescape.frontend.level;

public final class MapKeys {

    private MapKeys() {
    }

    // Path file map
    public static final String LEVEL_ONE_MAP =
        "maplevelsatu/mapdua.tmx";

    public static final String LEVEL_TWO_MAP =
        "maplevelsatu/maptiga.tmx";

    public static final String LEVEL_THREE_MAP =
        "maplevelsatu/mapfinal.tmx";

    // Nama layer pada Tiled
    public static final String GAMEPLAY = "Gameplay";
    public static final String COLLISION = "Collision";
    public static final String COINS = "Coins";
    public static final String KEYS = "Keys";
    public static final String CHESTS = "Chests";
    public static final String FOREGROUND = "Foreground";

    // Nama objek gameplay
    public static final String PLAYER_SPAWN = "PlayerSpawn";
    public static final String EXIT = "Exit";
    public static final String EXCHANGE_TABLE = "ExchangeTable";

    // Nama objek enemy
    public static final String MONKEY = "Monkey";
    public static final String MONKEY_ONE = "Monkey1";

    public static final String LIZARD_ONE = "Lizard1";
    public static final String LIZARD_TWO = "Lizard2";
    public static final String LIZARD_THREE = "Lizard3";
    public static final String LIZARD_FOUR = "Lizard4";
    public static final String LIZARD_FIVE = "Lizard5";

    public static final String SQUIRREL_ONE = "Squirrel1";

    // Map pickup Level 3
    public static final String MAP_PICKUP_ONE = "MapPickup1";
    public static final String MAP_PICKUP_TWO = "MapPickup2";
    public static final String MAP_PICKUP_THREE = "MapPickup3";

    public static final int REQUIRED_MAP_PICKUPS = 3;

    // Nama objek chest
    public static final String CHEST_ONE = "Chest1";
    public static final String CHEST_TWO = "Chest2";
    public static final String CHEST_THREE = "Chest3";
    public static final String CHEST_FOUR = "Chest4";
    public static final String CHEST_FIVE = "Chest5";

    // Custom properties enemy
    public static final String ENEMY_TYPE = "enemyType";

    public static final String PATROL_MIN_X = "patrolMinX";
    public static final String PATROL_MAX_X = "patrolMaxX";

    public static final String PATROL_MIN_Y = "patrolMinY";
    public static final String PATROL_MAX_Y = "patrolMaxY";

    public static final String START_DIRECTION = "startDirection";

    // Property harga peta
    public static final String COIN_COST = "coinCost";

    // Property ukuran map
    public static final String WIDTH = "width";
    public static final String HEIGHT = "height";

    public static final String TILE_WIDTH = "tilewidth";
    public static final String TILE_HEIGHT = "tileheight";

    // Menghasilkan nama chest berdasarkan nomor
    public static String chestName(int number) {
        return "Chest" + number;
    }

    // Menghasilkan nama biawak berdasarkan nomor
    public static String lizardName(int number) {
        return "Lizard" + number;
    }

    // Menghasilkan nama map pickup berdasarkan nomor
    public static String mapPickupName(int number) {
        return "MapPickup" + number;
    }
}
