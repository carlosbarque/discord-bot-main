package com.lolsito.discord.slashcommands;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

public class PingSlashCommand implements SlashCommand {
    @Override
    public String getName() {
        return "ping";
    }

    @Override
    public String getDescription() {
        return "Responde con Pong!";
    }

    @Override
    public void execute(SlashCommandInteractionEvent event) {
        event.reply("Pong! 🏓").queue();
    }
}

