package com.lolsito.discord.slashcommands;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import java.awt.Color;
import java.util.Map;

public class HelpSlashCommand implements SlashCommand {
    private final SlashCommandManager slashCommandManager;

    public HelpSlashCommand(SlashCommandManager slashCommandManager) {
        this.slashCommandManager = slashCommandManager;
    }

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public String getDescription() {
        return "Muestra todos los comandos disponibles";
    }

    @Override
    public void execute(SlashCommandInteractionEvent event) {
        EmbedBuilder embed = new EmbedBuilder();
        embed.setColor(Color.BLUE);
        embed.setTitle("📚 Comandos Disponibles");
        embed.setDescription("Aquí están todos los comandos slash que puedes usar.\n" +
                "Usa: `/comando` para ejecutar\n\u200b");

        Map<String, SlashCommand> commands = slashCommandManager.getCommands();

        if (commands.isEmpty()) {
            embed.addField("Sin comandos", "No hay comandos registrados", false);
        } else {
            for (SlashCommand command : commands.values()) {
                embed.addField(
                    "/" + command.getName(),
                    command.getDescription(),
                    false
                );
            }
        }

        embed.setFooter("Bot creado con Java Discord API | " + commands.size() + " comandos disponibles");

        event.replyEmbeds(embed.build()).queue();
    }
}

