package com.lolsito.discord.slashcommands;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EquiposSlashCommand implements SlashCommand {

    @Override
    public String getName() {
        return "equipos";
    }

    @Override
    public String getDescription() {
        return "Divide los miembros del canal de voz en equipos al azar";
    }

    @Override
    public SlashCommandData getCommandData() {
        return Commands.slash(getName(), getDescription())
            .addOption(OptionType.INTEGER, "cantidad", "Número de equipos", true);
    }

    @Override
    public void execute(SlashCommandInteractionEvent event) {
        Member executor = event.getMember();

        if (executor.getVoiceState() == null || executor.getVoiceState().getChannel() == null) {
            event.reply("❌ Debes estar en un canal de voz para usar este comando.").setEphemeral(true).queue();
            return;
        }

        int numEquipos = (int) event.getOption("cantidad").getAsLong();

        if (numEquipos < 2) {
            event.reply("❌ El número de equipos debe ser al menos 2.").setEphemeral(true).queue();
            return;
        }

        List<Member> members = new ArrayList<>(executor.getVoiceState().getChannel().getMembers());
        members.removeIf(m -> m.getUser().isBot());

        if (members.size() < numEquipos) {
            event.reply(
                "❌ No hay suficientes personas para " + numEquipos + " equipos. Hay **" +
                members.size() + "** persona(s) en el canal."
            ).setEphemeral(true).queue();
            return;
        }

        Collections.shuffle(members);

        List<List<Member>> equipos = new ArrayList<>();
        for (int i = 0; i < numEquipos; i++) {
            equipos.add(new ArrayList<>());
        }
        for (int i = 0; i < members.size(); i++) {
            equipos.get(i % numEquipos).add(members.get(i));
        }

        EmbedBuilder embed = new EmbedBuilder();
        embed.setColor(Color.CYAN);
        embed.setTitle("⚔️ Equipos");

        for (int i = 0; i < equipos.size(); i++) {
            StringBuilder sb = new StringBuilder();
            for (Member m : equipos.get(i)) {
                sb.append(m.getAsMention()).append("\n");
            }
            embed.addField("Equipo " + (i + 1), sb.toString(), true);
        }

        embed.setFooter(members.size() + " jugadores divididos en " + numEquipos + " equipos • " +
            executor.getVoiceState().getChannel().getName());

        event.replyEmbeds(embed.build()).queue();
    }
}