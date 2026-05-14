package com.lolsito.discord.slashcommands;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import java.util.HashMap;
import java.util.Map;

public class SlashCommandManager {
    private final Map<String, SlashCommand> commands = new HashMap<>();

    public void registerCommand(SlashCommand command) {
        commands.put(command.getName().toLowerCase(), command);
    }

    public void handleCommand(SlashCommandInteractionEvent event) {
        String commandName = event.getName().toLowerCase();
        SlashCommand command = commands.get(commandName);

        if (command != null) {
            try {
                command.execute(event);
            } catch (Exception e) {
                System.err.println("Error en comando /" + commandName + ": " + e.getMessage());
                e.printStackTrace();
                if (!event.isAcknowledged()) {
                    event.reply("❌ Error interno al ejecutar el comando.").setEphemeral(true).queue();
                }
            }
        }
    }

    public Map<String, SlashCommand> getCommands() {
        return commands;
    }
}

