# Minecraft Plugin Development with Jenkins CI/CD

This project provides a complete setup for developing Minecraft plugins with automated builds using Jenkins.

## Project Structure

```
minecraft-project/
├── jenkins/                    # Jenkins CI/CD configuration
│   ├── docker-compose.yml      # Jenkins Docker setup
│   ├── Jenkinsfile             # Pipeline definition
│   └── jenkins-setup.sh        # Setup script
├── server/                     # Minecraft server configuration
│   ├── docker-compose.yml      # Minecraft server Docker setup
│   └── start-server.sh         # Server start script
├── plugins/                    # Plugin projects
│   └── my-custom-plugin/       # Example plugin
│       ├── pom.xml             # Maven configuration
│       └── src/
│           ├── main/
│           │   ├── java/       # Java source code
│           │   └── resources/  # plugin.yml, config.yml
│           └── test/           # Unit tests
└── README.md
```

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

### 3. Build the Plugin

**Using Maven locally:**
```bash
cd minecraft-project/plugins/my-custom-plugin
mvn clean package
```

**Using Docker (no local Maven needed):**
```bash
docker run --rm -v $(pwd)/plugins/my-custom-plugin:/app -w /app maven:3.9-eclipse-temurin-17 mvn clean package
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

Edit `MyCustomPlugin.java` and add to the `onCommand` method:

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
    permission: mycustomplugin.yourcommand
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
2. **Build** - Compiles the plugin
3. **Test** - Runs unit tests
4. **Package** - Creates the JAR file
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

# Rebuild plugin and restart server
cd plugins/my-custom-plugin && mvn clean package
docker restart minecraft-server
```

## Spigot API Resources

- [Spigot API Documentation](https://hub.spigotmc.org/javadocs/spigot/)
- [Bukkit Wiki](https://bukkit.fandom.com/wiki/Main_Page)
- [SpigotMC Resources](https://www.spigotmc.org/resources/)

## License

MIT License - Feel free to use and modify.
