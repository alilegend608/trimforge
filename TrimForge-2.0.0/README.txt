TRIMFORGE 2.0.0 - Spigot 1.21.1
Credit: zArthxz

WHAT'S NEW
- Premium 54-slot workshop GUI.
- /trim opens the workshop. /test and /trimforge are aliases.
- /trim reload reloads settings (trimforge.admin permission).
- Real Bukkit armor trims using the 1.21.1 trim registry.
- Input slots validate armor, vanilla smithing templates and trim materials.
- Clear Inputs button returns the inserted items.
- Input items are returned when the GUI closes; overflow is dropped at the player’s feet to prevent loss.
- GUI title, messages, sounds and item-consumption behavior are configurable.

INSTALL
1. Use Java 21 and Spigot 1.21.1.
2. Put TrimForge-2.0.0.jar into the server's plugins folder.
3. Start the server once. The plugin creates plugins/TrimForge/config/config.yml.
4. Edit that config and run /trim reload.

COMMANDS
/trim                 Open the workshop
/test                 Legacy alias
/trim reload          Reload config (OP by default)

PERMISSIONS
trimforge.use         Open the workshop (default: everyone)
trimforge.admin       Reload config (default: OP)

BUILD FROM SOURCE
mvn clean package
Output: target/TrimForge-2.0.0.jar

CREDIT
Original project updated and maintained by zArthxz.
