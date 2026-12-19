# UI Escape

**UI Escape** adalah game petualangan 2D *top-down* berbasis Java yang dikembangkan sebagai proyek akhir Praktikum Object Oriented Programming (OOP) 2026.

Pemain harus menjelajahi tiga level, mengumpulkan item, menghadapi berbagai musuh, dan menyelesaikan tantangan untuk berhasil melarikan diri.

Game ini dikembangkan menggunakan **LibGDX** dan **Spring Boot**, dengan penerapan empat pilar OOP serta design pattern untuk membangun sistem permainan yang terstruktur.

## Download & Installation

**Platform:** Windows 64-bit (x64)

**Download:** Halaman itch.io UI Escape — tautan akan ditambahkan setelah game dipublikasikan.

Setelah game tersedia di itch.io:

1. Unduh file ZIP game dari halaman UI Escape di itch.io.
2. Ekstrak seluruh isi ZIP ke satu folder.
3. Jalankan file executable (`.exe`) UI Escape.
4. Register atau login, lalu mulai bermain.

Game didistribusikan bersama Java runtime dan resource pendukungnya. Pemain tidak perlu memasang Java, Gradle, atau menjalankan backend secara manual. Pastikan seluruh file hasil ekstraksi tetap berada dalam folder distribusi.

Koneksi internet digunakan untuk akun dan penyimpanan progres online. Apabila server tidak tersedia, game mendukung mode offline dengan akun lokal.

## Gameplay

UI Escape memiliki tiga level dengan tantangan yang berbeda.

| Level | Tantangan | Tujuan |
| --- | --- | --- |
| Level 1 | Menghadapi Monkey, mengumpulkan koin dan kunci, serta membuka chest untuk mendapatkan senjata banana dan heart. | Tukarkan 3 koin dengan peta, buat Monkey dalam kondisi stun, kemudian menuju exit. |
| Level 2 | Menghadapi Monkey, Lizard, dan Squirrel, serta menemukan acorn, heart, dan Hidden Treasure. | Kumpulkan 10 koin untuk ditukarkan dengan peta, kemudian menuju exit. |
| Level 3 | Menghindari lima Lizard tanpa menggunakan senjata. | Kumpulkan tiga potongan peta untuk memenangkan permainan. |

Pemain memiliki maksimal tiga nyawa dengan masa kebal sementara setelah terkena damage. Coin, Key, dan MapPickup dapat diambil secara otomatis saat pemain menyentuh item. Chest dibuka menggunakan kunci.

## Controls

| Tombol | Aksi |
| --- | --- |
| W | Bergerak ke atas |
| A | Bergerak ke kiri |
| S | Bergerak ke bawah |
| D | Bergerak ke kanan |
| E | Berinteraksi dengan chest atau meja penukaran peta |
| SPACE | Menembakkan senjata |
| Q | Mengganti senjata aktif |
| P / ESC | Pause atau resume |

Pada Level 3, pemain tidak dapat menggunakan senjata dan cukup menghindari musuh serta mengumpulkan potongan peta.

## Features

- Tiga level dengan desain map dan mekanisme penyelesaian berbeda.
- Sistem movement, animasi, collision, damage, dan nyawa pemain.
- Tiga jenis enemy dengan strategi pergerakan dan serangan berbeda.
- Sistem inventory, coin, key, chest, heart, dan map pickup.
- Senjata banana dan acorn.
- Achievement Hidden Treasure.
- Background music dan sound effect.
- Register, login, continue, pause, game over, dan victory.
- Penyimpanan progres online dan dukungan mode offline.

## Technology Stack

| Komponen | Teknologi |
| --- | --- |
| Programming Language | Java (target Java 17) |
| Game Framework | LibGDX 1.14.2 |
| Desktop Platform | LWJGL3 |
| Map Editor | Tiled Map Editor |
| Backend | Spring Boot |
| Database | PostgreSQL (cloud), H2 (lokal) |
| Deployment | Railway |
| Build Tool | Gradle |
| Desktop Packaging | Construo dan jlink (Java 21 runtime) |
| Development Environment | IntelliJ IDEA |

## Object Oriented Programming

UI Escape menerapkan empat pilar utama OOP.

| Pilar | Implementasi dalam UI Escape |
| --- | --- |
| **Encapsulation** | Atribut seperti `lives`, `coins`, dan `keys` pada `PlayerStats` dibuat private. Perubahan data dilakukan melalui method seperti `takeDamage()` dan `addLife()` sehingga aturan nyawa tetap konsisten. |
| **Inheritance** | `Monkey`, `Lizard`, dan `Squirrel` mewarisi abstract class `Enemy`, sehingga dapat menggunakan kode umum untuk posisi, hitbox, dan stun. |
| **Polymorphism** | GameSession mengelola berbagai musuh melalui tipe `Enemy`. Pemanggilan method yang sama, seperti `enemy.render(batch)`, menjalankan implementasi sesuai jenis musuh. |
| **Abstraction** | Abstract class `Enemy` dan interface seperti `MovementStrategy`, `AttackStrategy`, dan `Command` mendefinisikan kontrak perilaku tanpa memperlihatkan seluruh detail implementasinya. |

Selain itu, **composition** digunakan pada hubungan Level dengan EntityFactory, serta Enemy dengan MovementStrategy dan AttackStrategy. Komponen-komponen tersebut memiliki tugas masing-masing dan tidak harus saling mewarisi.

## Design Patterns

### Six Main Design Patterns

| Design Pattern | File / Class | Implementasi |
| --- | --- | --- |
| **State** | GameManager, GameState, PlayingState, PausedState, dan state lainnya | Mengatur perubahan kondisi game, seperti menu, playing, pause, level complete, game over, dan victory. |
| **Factory** | EntityFactory, Level | Memisahkan pembacaan data dari Tiled dengan proses pembuatan objek Coin, Key, Chest, MapPickup, dan Enemy. |
| **Command** | Command, InputHandler, MoveCommand, ShootCommand, InteractCommand, dan command lainnya | Mengubah input keyboard menjadi perintah yang dijalankan melalui method `execute()`. |
| **Strategy** | Enemy, MovementStrategy, AttackStrategy | Memisahkan algoritma gerakan dan serangan musuh agar dapat dikombinasikan sesuai jenis enemy. |
| **Observer** | PlayerStats, GameHUD, GameManager, AudioManager | Memberikan notifikasi kepada listener saat statistik atau event gameplay berubah, misalnya ketika nyawa berkurang atau item diambil. |
| **Object Pool** | ProjectileSystem, Projectile | Menggunakan kembali objek proyektil melalui `pool.obtain()` dan `pool.free()` untuk mengurangi alokasi objek berulang. |

### Additional Design Patterns

| Design Pattern | File / Class | Implementasi |
| --- | --- | --- |
| **Mediator** | InteractionMediator | Menjadi pengatur interaksi antara player dan objek level, seperti pengambilan item, pembukaan chest, serta penyelesaian level. |
| **Adapter** | InventoryAdapter | Menghubungkan interface Inventory yang digunakan InteractionMediator dengan PlayerStats. |

### Enemy Strategies

| Enemy | Movement Strategy | Attack Strategy |
| --- | --- | --- |
| Monkey | VerticalPatrol | StraightShot |
| Lizard | HorizontalPatrol | ContactDamage |
| Squirrel | Stationary | AimedShot |

## Backend

Backend UI Escape dibangun menggunakan Spring Boot dan di-deploy melalui Railway. Backend menyediakan REST API untuk proses register, login, logout, serta pembacaan dan penyimpanan progres pemain.

Database PostgreSQL menyimpan data akun dan level tertinggi yang telah diselesaikan (*highestLevel*). Password online dilindungi menggunakan BCrypt, sedangkan akses progres memerlukan Bearer session token yang sesuai dengan akun.

Frontend berkomunikasi dengan backend menggunakan HTTP request asinkron melalui ApiClient, sehingga game tidak perlu menghentikan gameplay ketika menunggu respons server.

Backend menyimpan progres level, bukan skor poin atau leaderboard terpisah. Ketika server tidak tersedia, game mendukung akun lokal dan penyimpanan progres offline.

## Team Members

| Nama | Kontribusi |
| --- | --- |
| **Diva Hana Prilia** | Player System, inventory, weapon, input, Command Pattern, Observer Pattern, InventoryAdapter, serta HTTP Client dan integrasi akun bersama tim. |
| **Kyla Syahida Atami** | Map & Level System, desain map Tiled, collision, item, Factory Pattern, pengembangan InteractionMediator, dan aset audio. |
| **Farrasah Sadidah Sakha** | Enemy & Obstacle System, Strategy Pattern, Projectile System, Object Pool, backend Spring Boot, keamanan backend, deployment Railway, dan integrasi lanjutan. |
| **Marescha Devana Putri** | UI, HUD, Game Management, State Pattern, menu dan layar permainan, serta integrasi gameplay. |

Pembagian tugas menunjukkan tanggung jawab utama masing-masing anggota. Pengembangan dan integrasi akhir dilakukan secara kolaboratif.

---

**UI Escape — Final Project Praktikum Object Oriented Programming 2026**
