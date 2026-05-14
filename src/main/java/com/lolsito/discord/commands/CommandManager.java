package com.lolsito.discord.commands;

import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.util.HashMap;
import java.util.Map;

public class CommandManager {
    private final Map<String, Command> commands = new HashMap<>();

    public void registerCommand(Command command) {
        commands.put(command.getName().toLowerCase(), command);
    }

    public void handleCommand(MessageReceivedEvent event, String commandName, String[] args) {
        Command command = commands.get(commandName.toLowerCase());
        if (command != null) {
            command.execute(event, args);
        } else {
            event.getChannel().sendMessage("Comando desconocido: " + commandName).queue();
        }
    }

    public Map<String, Command> getCommands() {
        return commands;
    }
}
