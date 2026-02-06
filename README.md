# Minecraft Server with Custom Game Modes

A complete Minecraft server setup with multiple game modes including Survival, Skyblock, and Pizza Spleef, featuring automated builds using Jenkins CI/CD.

## Project Structure

```
minecraft-project/
├── jenkins/                        # Jenkins CI/CD configuration
│   ├── docker-compose.yml          # Jenkins Docker setup
│   ├── Jenkinsfile                 # Pipeline definition
│   └── jenkins-setup.sh            # Setup script
├── server/                         # Minecraft server configuration
│   ├── docker-compose.yml          # Minecraft server Docker setup
│   └── start-server.sh             # Server start script
├── plugins/                        # Plugin projects
│   ├── lobby-plugin/               # Lobby system with game selector
│   ├── skyblock-plugin/            # Skyblock game mode
│   └── pizza-spleef-plugin/        # Pizza Spleef minigame
└── README.md
```

## Game Modes

### Lobby
The spawn point for all players. Use the compass (right-click) to open the game selector GUI and choose a game mode.

### Survival
Classic Minecraft survival gameplay. Explore, build, and survive!

### Skyblock
Start on a tiny floating island and expand by completing challenges. Features:
- Island creation and management
- Challenge system with rewards
- Void world generation

### Pizza Spleef
A fast-paced minigame where players battle on a giant pizza arena:
- Break blocks under opponents to make them fall
- Collect special toppings for power-ups (speed, jump boost, invisibility, etc.)
- Last player standing wins!

## Quick Start

### 1. Prerequisites

- Docker and Docker Compose (scripts will install if missing)
- Java 17+ (for local development)
- Maven 3.9+ (for local development, or use Docker)

### 2. Start Jenkins

```bash
cd minecraft-project/jenkins
chmod +x jenkins-setup.sh
./jenkins-setup.sh
```

Access Jenkins at `http://YOUR_EC2_IP:8080`

Get the initial admin password:
```bash
docker exec minecraft-jenkins cat /var/jenkins_home/secrets/initialAdminPassword
```

### 3. Build All Plugins

**Using Maven locally:**
```bash
# Build lobby plugin
cd minecraft-project/plugins/lobby-plugin
mvn clean package

# Build skyblock plugin
cd ../skyblock-plugin
mvn clean package

# Build pizza spleef plugin
cd ../pizza-spleef-plugin
mvn clean package
```

**Using Docker (no local Maven needed):**
```bash
# Build all plugins
for plugin in lobby-plugin skyblock-plugin pizza-spleef-plugin; do
  docker run --rm -v $(pwd)/plugins/$plugin:/app -w /app maven:3.9-eclipse-temurin-17 mvn clean package
done
```

### 4. Start Minecraft Server

```bash
cd minecraft-project/server
chmod +x start-server.sh
./start-server.sh
```

Connect to your server at `YOUR_EC2_IP:25565`

## Plugin Development

### Creating a New Command

Add to your plugin's main class `onCommand` method:

```java
if (command.getName().equalsIgnoreCase("yourcommand")) {
    // Your command logic here
    sender.sendMessage("Command executed!");
    return true;
}
```

Register it in `plugin.yml`:

```yaml
commands:
  yourcommand:
    description: Your command description
    usage: /<command>
    permission: yourplugin.yourcommand
```

### Creating Event Listeners

```java
@EventHandler
public void onBlockBreak(BlockBreakEvent event) {
    Player player = event.getPlayer();
    player.sendMessage("You broke a " + event.getBlock().getType());
}
```

### Configuration

Edit `src/main/resources/config.yml` for default values. Access in code:

```java
String message = getConfig().getString("welcome-message");
int value = getConfig().getInt("some-value", 10); // with default
```

## Jenkins Pipeline

The included Jenkinsfile provides:

1. **Checkout** - Pulls latest code
2. **Build** - Compiles all plugins
3. **Test** - Runs unit tests
4. **Package** - Creates the JAR files
5. **Deploy** - Copies to Minecraft server (on main branch)

### Setting Up Jenkins Job

1. Create a "Pipeline" job in Jenkins
2. Configure Git repository URL
3. Set "Pipeline script from SCM" and point to `jenkins/Jenkinsfile`
4. Install required plugins: Pipeline, Git, Maven Integration, JUnit

## EC2 Security Groups

Ensure your EC2 security group allows:

| Port  | Protocol | Purpose          |
|-------|----------|------------------|
| 8080  | TCP      | Jenkins Web UI   |
| 25565 | TCP      | Minecraft Server |
| 25575 | TCP      | RCON (optional)  |
| 22    | TCP      | SSH              |

## Useful Commands

```bash
# View Minecraft server logs
docker logs -f minecraft-server

# Access Minecraft RCON console
docker exec -i minecraft-server rcon-cli

# Stop all services
docker-compose -f jenkins/docker-compose.yml down
docker-compose -f server/docker-compose.yml down

# Rebuild all plugins and restart server
for plugin in lobby-plugin skyblock-plugin pizza-spleef-plugin; do
  cd plugins/$plugin && mvn clean package && cd ../..
done
docker restart minecraft-server
```

## Plugin Commands

### Lobby Plugin
- `/lobby` (aliases: `/hub`, `/spawn`) - Return to the lobby

### Skyblock Plugin
- `/island create` - Create a new island
- `/island home` - Teleport to your island
- `/island reset` - Reset your island
- `/island challenge <id>` - Complete a challenge
- `/challenges` - View all challenges

### Pizza Spleef Plugin
- `/pizzaspleef join` - Join the game queue
- `/pizzaspleef leave` - Leave the game/queue
- `/pizzaspleef start` - Force start game (admin)
- `/pizzaspleef stop` - Force stop game (admin)

## Resources

- [Spigot API Documentation](https://hub.spigotmc.org/javadocs/spigot/)
- [Paper API Documentation](https://jd.papermc.io/paper/1.20/)
- [Bukkit Wiki](https://bukkit.fandom.com/wiki/Main_Page)
- [SpigotMC Resources](https://www.spigotmc.org/resources/)

## License

MIT License - Feel free to use and modify.
