package com.lolsito.discord.slashcommands;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;

import java.awt.Color;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class SorteoSlashCommand implements SlashCommand {

    @Override
    public String getName() {
        return "sorteo";
    }

    @Override
    public String getDescription() {
        return "Elige jugadores al azar del canal de voz";
    }

    @Override
    public SlashCommandData getCommandData() {
        return Commands.slash(getName(), getDescription())
            .addOption(OptionType.INTEGER, "jugadores", "Número de jugadores a seleccionar", true);
    }

    @Override
    public void execute(SlashCommandInteractionEvent event) {
        Member executor = event.getMember();

        if (executor.getVoiceState() == null || executor.getVoiceState().getChannel() == null) {
            event.reply("❌ Debes estar en un canal de voz para usar este comando.").setEphemeral(true).queue();
            return;
        }

        int cantidad = (int) event.getOption("jugadores").getAsLong();

        if (cantidad <= 0) {
            event.reply("❌ El número de jugadores debe ser mayor que 0.").setEphemeral(true).queue();
            return;
        }

        List<Member> membersInVoice = executor.getVoiceState().getChannel().getMembers()
            .stream()
            .filter(m -> !m.getUser().isBot())
            .collect(Collectors.toList());

        if (membersInVoice.size() < cantidad) {
            event.reply(
                "❌ No hay suficientes personas en el canal. Hay **" + membersInVoice.size() +
                "** persona(s) y se pidieron **" + cantidad + "**."
            ).setEphemeral(true).queue();
            return;
        }

        Collections.shuffle(membersInVoice);
        List<Member> seleccionados = membersInVoice.subList(0, cantidad);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < seleccionados.size(); i++) {
            sb.append(i + 1).append(". ").append(seleccionados.get(i).getAsMention()).append("\n");
        }

        EmbedBuilder embed = new EmbedBuilder();
        embed.setColor(Color.GREEN);
        embed.setTitle("🎲 Sorteo de Jugadores");
        embed.setDescription(sb.toString());
        embed.setFooter("Sorteado de " + membersInVoice.size() + " persona(s) en #" +
            executor.getVoiceState().getChannel().getName());

        event.replyEmbeds(embed.build()).queue();
    }
}