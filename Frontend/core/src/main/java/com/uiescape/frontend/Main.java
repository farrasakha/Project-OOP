package com.uiescape.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

import com.uiescape.frontend.player.Player;
import com.uiescape.frontend.player.PlayerStats;

import com.uiescape.frontend.level.Level;
import com.uiescape.frontend.level.InteractionMediator;

import com.uiescape.frontend.enemy.Monkey;
import com.uiescape.frontend.projectiles.ProjectileSystem;

import com.uiescape.frontend.state.GameManager;

public class Main extends ApplicationAdapter {

    // Komponen utama game.
    private SpriteBatch batch;
    private GameHUD hud;
    private GameManager gameManager;

    // Asset senjata pisang.
    private Texture fruitSheet;
    private TextureRegion bananaImage;
    private Animation<TextureRegion> peelAnimation;

    // Komponen level dan player.
    private Level level;
    private Player player;
    private PlayerStats stats;

    // Komponen enemy dan interaksi.
    private Monkey monkey;
    private ProjectileSystem projectiles;
    private InteractionMediator mediator;

    // Index level yang sedang dimainkan.
    private int stageIndex;

    // Status senjata bawaan saat stage dimulai.
    private boolean startingBananaWeapon;

    private float shootCooldown;
    private float animationTime;

    // =========================
    // GAME INITIALIZATION
    // =========================

    @Override
    public void create() {

        // Inisialisasi rendering dan game state.
        batch = new SpriteBatch();

        hud = new GameHUD();
        gameManager = new GameManager();

        // Memuat spritesheet buah.
        fruitSheet = new Texture(
            "items/Fruit+.png"
        );

        fruitSheet.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        bananaImage = new TextureRegion(
            fruitSheet,
            112, 0, 16, 16
        );

        // Animasi kulit pisang.
        peelAnimation = new Animation<>(
            0.15f,
            new TextureRegion(
                fruitSheet, 112, 64, 16, 16
            ),
            new TextureRegion(
                fruitSheet, 112, 80, 16, 16
            )
        );

        gameManager.showMenu();
    }

    // =========================
    // START STAGE
    // =========================

    // Memulai level tanpa senjata bawaan.
    private void startStage(
        int newStageIndex,
        int startingLives
    ) {

        startStage(
            newStageIndex,
            startingLives,
            false
        );
    }

    // Memulai level dengan data awal player.
    private void startStage(
        int newStageIndex,
        int startingLives,
        boolean carryBananaWeapon
    ) {

        // Membersihkan level sebelumnya.
        disposeStage();

        if (!Level.isReady(newStageIndex)) {

            Gdx.app.error(
                "Main",
                "Stage tidak tersedia: "
                    + newStageIndex
            );

            gameManager.showVictory();
            return;
        }

        stageIndex = newStageIndex;

        startingBananaWeapon = carryBananaWeapon;

        // Memuat map sesuai index level.
        level = new Level(stageIndex);

        // Membuat player pada posisi spawn.
        Rectangle spawn =
            level.getPlayerSpawn();

        player = new Player(
            spawn.x,
            spawn.y
        );

        // Menyesuaikan batas gerak dengan ukuran map.
        player.setWorldSize(
            level.getWorldWidth(),
            level.getWorldHeight()
        );

        // Menghubungkan collision map dengan player.
        player.setCollisions(
            level.getCollisions()
        );

        // Membuat data inventory player.
        stats = new PlayerStats(startingLives);

        // Membawa senjata pisang dari level sebelumnya.
        if (carryBananaWeapon) {

            stats.unlockBananaWeapon();
        }

        // Membuat monyet berdasarkan posisi gameplay.
        Rectangle monkeySpawn =
            level.getMonkeySpawn();

        monkey = new Monkey(
            monkeySpawn.x,
            monkeySpawn.y,
            level.getPatrolMinY(),
            level.getPatrolMaxY()
        );

        // Mengatur sistem projectile.
        projectiles = new ProjectileSystem(
            bananaImage,
            peelAnimation
        );

        // Menghubungkan interaksi dengan inventory.
        mediator = new InteractionMediator(
            level,
            new InventoryAdapter(stats)
        );

        // Menghubungkan data player dengan HUD.
        hud.setStats(stats);

        gameManager.startPlaying();

        stats.addListener(
            gameManager::onStatsChanged
        );

        shootCooldown = 0f;
        animationTime = 0f;
    }

    // =========================
    // GAME FLOW
    // =========================

    // Mengatur perpindahan state permainan.
    private void handleGameFlow() {

        // F2 untuk langsung mencoba Level 2.
        if (gameManager.getState()
            == GameManager.State.MAIN_MENU
            && Gdx.input.isKeyJustPressed(
            Input.Keys.F2
        )
            && Level.isReady(1)) {

            startStage(
                1,
                PlayerStats.MAX_LIVES,
                true
            );

            return;
        }

        GameManager.Action action =
            gameManager.handleInput();

        switch (action) {

            case START:

                // Permainan normal dimulai dari Level 1.
                startStage(
                    0,
                    PlayerStats.MAX_LIVES
                );

                break;

            case RESTART:

                // Mengulang stage dengan data awal.
                startStage(
                    stageIndex,
                    PlayerStats.MAX_LIVES,
                    startingBananaWeapon
                );

                break;

            case NEXT:

                int nextIndex = stageIndex + 1;

                if (Level.isReady(nextIndex)) {

                    // Membawa nyawa yang masih tersisa.
                    int remainingLives =
                        stats.getLives();

                    // Mempertahankan senjata pisang.
                    boolean keepBanana =
                        stats.hasBananaWeapon();

                    startStage(
                        nextIndex,
                        remainingLives,
                        keepBanana
                    );

                } else {

                    disposeStage();
                    gameManager.showVictory();
                }

                break;

            case MENU:

                // Kembali ke main menu.
                disposeStage();
                gameManager.showMenu();

                break;

            default:
                break;
        }
    }

    // =========================
    // UPDATE GAMEPLAY
    // =========================

    // Memperbarui gameplay setiap frame.
    private void updatePlaying(float delta) {

        if (level == null) {

            return;
        }

        animationTime += delta;

        // Memperbarui kondisi dan gerakan player.
        stats.update(delta);
        player.update(delta);

        // Mengatur interaksi item menggunakan tombol E.
        mediator.update(
            player.getBounds(),
            Gdx.input.isKeyJustPressed(
                Input.Keys.E
            ),
            delta
        );

        // Mengurangi cooldown serangan.
        shootCooldown -= delta;

        // Sistem serangan pisang.
        if (stats.hasBananaWeapon()
            && shootCooldown <= 0f
            && Gdx.input.isKeyJustPressed(
            Input.Keys.SPACE
        )) {

            projectiles.shoot(
                false,
                player.getShootX(),
                player.getShootY(),
                player.getFacingX(),
                player.getFacingY()
            );

            shootCooldown = 0.25f;
        }

        // Senjata kacang akan diintegrasikan
        // bersama sistem projectile dan musuh tupai.

        // Memperbarui gerakan monyet.
        monkey.update(delta);

        // Memeriksa projectile, collision, dan damage.
        projectiles.update(
            delta,
            player,
            stats,
            monkey,
            level
        );

        // Menghentikan update saat game over.
        if (!gameManager.isPlaying()) {

            return;
        }

        // Menjalankan serangan monyet.
        monkey.tryShoot(
            player,
            projectiles
        );

        // Memeriksa syarat penyelesaian level.
        if (mediator.checkFinish(
            player.getBounds(),
            monkey.isStunned()
        )) {

            gameManager.completeLevel();
        }
    }

    // =========================
    // RENDER STAGE
    // =========================

    // Menampilkan map, player, enemy, dan item.
    private void renderStage() {

        if (level == null) {

            return;
        }

        // Map bagian belakang.
        level.renderBackground();

        // Menyesuaikan batch dengan kamera map.
        batch.setProjectionMatrix(
            level.getCamera().combined
        );

        batch.begin();

        // Menampilkan coin, key, dan chest.
        level.renderItems(batch);

        // Menampilkan reward dari chest.
        mediator.renderDrops(
            batch,
            bananaImage
        );

        // Menampilkan monyet.
        monkey.render(batch);

        // Efek berkedip ketika player kebal.
        boolean visible =
            !stats.isInvulnerable()
                || ((int) (
                animationTime * 12f
            )) % 2 == 0;

        if (visible) {

            player.render(batch);
        }

        // Menampilkan seluruh projectile.
        projectiles.render(batch);

        batch.end();

        // Map bagian depan player.
        level.renderForeground();

        // Menampilkan HUD dan pesan interaksi.
        hud.renderPlaying(
            stageIndex + 1,
            mediator.getMessage(
                player.getBounds()
            )
        );
    }

    // =========================
    // GAME LOOP
    // =========================

    @Override
    public void render() {

        // Membatasi delta agar gerakan tetap stabil.
        float delta = Math.min(
            Gdx.graphics.getDeltaTime(),
            0.05f
        );

        // Membersihkan layar sebelum rendering.
        Gdx.gl.glClearColor(
            0.15f,
            0.15f,
            0.2f,
            1f
        );

        Gdx.gl.glClear(
            GL20.GL_COLOR_BUFFER_BIT
        );

        // Memproses input game state.
        handleGameFlow();

        // Gameplay hanya berjalan pada state PLAYING.
        if (gameManager.isPlaying()) {

            updatePlaying(delta);
        }

        renderStage();

        // Menampilkan menu, pause, dan game over.
        hud.renderOverlay(
            gameManager.getState(),
            stageIndex + 1
        );
    }

    // =========================
    // WINDOW RESIZE
    // =========================

    @Override
    public void resize(
        int width,
        int height
    ) {

        // Menyesuaikan viewport map.
        if (level != null) {

            level.resize(width, height);
        }

        // Menyesuaikan viewport HUD.
        if (hud != null) {

            hud.resize(width, height);
        }
    }

    // =========================
    // RESOURCE CLEANUP
    // =========================

    // Membersihkan resource saat stage berganti.
    private void disposeStage() {

        if (hud != null) {

            hud.setStats(null);
        }

        if (projectiles != null) {

            projectiles.clear();
            projectiles = null;
        }

        if (monkey != null) {

            monkey.dispose();
            monkey = null;
        }

        if (player != null) {

            player.dispose();
            player = null;
        }

        if (level != null) {

            level.dispose();
            level = null;
        }

        mediator = null;
        stats = null;
    }

    // Membersihkan seluruh resource game.
    @Override
    public void dispose() {

        disposeStage();

        if (hud != null) {

            hud.dispose();
        }

        if (batch != null) {

            batch.dispose();
        }

        if (fruitSheet != null) {

            fruitSheet.dispose();
        }
    }

    // =========================
    // INVENTORY ADAPTER
    // =========================

    // Menghubungkan InteractionMediator
    // dengan PlayerStats tanpa ketergantungan langsung.
    private static final class InventoryAdapter
        implements InteractionMediator.Inventory {

        private final PlayerStats stats;

        InventoryAdapter(PlayerStats stats) {

            this.stats = stats;
        }

        @Override
        public void addCoin() {

            stats.addCoin();
        }

        @Override
        public void addKey() {

            stats.addKey();
        }

        @Override
        public boolean useKey() {

            return stats.useKey();
        }

        @Override
        public boolean addLife() {

            return stats.addLife();
        }

        @Override
        public void unlockBananaWeapon() {

            stats.unlockBananaWeapon();
        }

        @Override
        public void unlockNutWeapon() {

            stats.unlockNutWeapon();
        }

        @Override
        public void unlockSecretCollectible() {

            stats.unlockSecretCollectible();
        }

        @Override
        public boolean hasMap() {

            return stats.hasMap();
        }

        @Override
        public boolean exchangeMap(int cost) {

            return stats.exchangeMap(cost);
        }
    }
}
