package com.lolsito.discord.commands;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import java.awt.Color;
import java.util.Map;

public class HelpCommand implements Command {
    private final CommandManager commandManager;

    public HelpCommand(CommandManager commandManager) {
        this.commandManager = commandManager;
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
    public void execute(MessageReceivedEvent event, String[] args) {
        EmbedBuilder embed = new EmbedBuilder();
        embed.setColor(Color.BLUE);
        embed.setTitle("📚 Comandos Disponibles");
        embed.setDescription("Aquí están todos los comandos que puedes usar.\n" +
                "Usa: `!comando` para ejecutar\n\u200b");

        Map<String, Command> commands = commandManager.getCommands();

        if (commands.isEmpty()) {
            embed.addField("Sin comandos", "No hay comandos registrados", false);
        } else {
            for (Command command : commands.values()) {
                embed.addField(
                    "!" + command.getName(),
                    command.getDescription(),
                    false
                );
            }
        }

        embed.setFooter("Bot creado con Java Discord API | " + commands.size() + " comandos disponibles");

        event.getChannel().sendMessageEmbeds(embed.build()).queue();
    }
}

