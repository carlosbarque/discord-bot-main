# Bot de Discord en Java

Este proyecto es una estructura básica para crear un bot de Discord usando Java y la librería JDA (Java Discord API).

## Requisitos

- Java 24
- Maven
- Un token de bot de Discord

## Configuración

1. Crea una aplicación en el [Portal de Desarrolladores de Discord](https://discord.com/developers/applications).
2. Ve a la sección "Bot" y copia el token.
3. Edita el archivo `src/main/resources/config.properties` y reemplaza `YOUR_BOT_TOKEN` con tu token real.

## Compilación y Ejecución

Para compilar el proyecto:

```bash
mvn clean compile
```

Para ejecutar el bot:

```bash
mvn exec:java -Dexec.mainClass="com.lolsito.discord.Main"
```

O compila y ejecuta el JAR:

```bash
mvn clean package
java -jar target/BotDisc-1.0-SNAPSHOT.jar
```

## Funcionalidades

El bot actualmente responde al comando `!ping` con `Pong!`.

## Estructura del Proyecto

El proyecto está organizado de manera escalable con los siguientes paquetes:

- `org.example`: Clase principal `Main.java`.
- `org.example.bot`: Contiene `BotListener.java` para manejar eventos de Discord.
- `org.example.commands`: Sistema de comandos.
  - `Command.java`: Interfaz para comandos.
  - `CommandManager.java`: Gestiona el registro y ejecución de comandos.
  - `PingCommand.java`: Ejemplo de comando.
- `org.example.config`: `ConfigLoader.java` para cargar configuraciones.

## Expansión

Para agregar nuevos comandos:

1. Crea una nueva clase que implemente `Command` en `org.example.commands`.
2. Registra el comando en `CommandManager` en `Main.java`.

Ejemplo:

```java
// En Main.java
commandManager.registerCommand(new TuNuevoComando());
```

Puedes agregar más listeners o funcionalidades editando las clases correspondientes.

## Dependencias

- JDA 5.0.0-beta.21
