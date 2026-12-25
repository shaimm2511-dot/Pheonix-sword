# Phoenix Sword Mod (Minecraft Java 1.16.5 - Forge 36.2.39)

## Stats & Abilities
- **Damage:** 12 per hit
- **Durability:** 2500 (Immune to fire & lava, enchantable)
- **Phoenix Slash (Right-Click):** Fires a wave of flames forward (6s cooldown)
- **Flame Burst (Shift + Right-Click):** Circular fire blast knocking back hostile mobs (10s cooldown)
- **Phoenix Protection (Passive on hit):** Flame shield ring + Fire Resistance (15s cooldown)
- **Phoenix Inferno (Press R):** Massive fiery explosion around the player (45s cooldown)
- **Animated glowing texture** (`phoenix_sword.png` + `.mcmeta`) & constant flame particles

## How to Get the `.jar` (Easiest: GitHub Actions, No Install Needed)
1. Create a free repository on https://github.com/
2. Upload all files inside this folder (including the hidden `.github/workflows/build.yml` folder!)
3. Go to the **Actions** tab on GitHub
4. Click the latest workflow run -> scroll to **Artifacts** -> download `phoenixsword-1.16.5-jar`
5. Unzip it and drop the `.jar` into your `.minecraft/mods` folder (with **Forge 1.16.5** installed)

## Option 2: Build on Your PC
1. Install **JDK 8** (Temurin 8) and **IntelliJ IDEA Community** (or Gradle 7.6)
2. Open this folder in IntelliJ IDEA (wait for Gradle sync)
3. Run `gradle build`
4. Your compiled mod will be in `build/libs/phoenixsword-1.16.5-1.0.0.jar`
