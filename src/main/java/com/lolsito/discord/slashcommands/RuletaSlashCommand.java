package com.lolsito.discord.slashcommands;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

import java.awt.Color;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RuletaSlashCommand implements SlashCommand {

    private static final int TIMEOUT_MINUTOS = 1;
    private static final Random random = new Random();

    @Override
    public String getName() {
        return "ruleta";
    }

    @Override
    public String getDescription() {
        return "Ruleta rusa: alguien del canal de voz recibe un timeout de " + TIMEOUT_MINUTOS + " minuto";
    }

    @Override
    public void execute(SlashCommandInteractionEvent event) {
        Member executor = event.getMember();

        if (executor.getVoiceState() == null || executor.getVoiceState().getChannel() == null) {
            event.reply("❌ Debes estar en un canal de voz para usar este comando.").setEphemeral(true).queue();
            return;
        }

        List<Member> members = new ArrayList<>(executor.getVoiceState().getChannel().getMembers());
        members.removeIf(m -> m.getUser().isBot());

        if (members.isEmpty()) {
            event.reply("❌ No hay personas en el canal de voz.").setEphemeral(true).queue();
            return;
        }

        if (!event.getGuild().getSelfMember().hasPermission(Permission.MODERATE_MEMBERS)) {
            event.reply("❌ No tengo permisos para aplicar timeouts.").setEphemeral(true).queue();
            return;
        }

        Member victima = members.get(random.nextInt(members.size()));

        if (!event.getGuild().getSelfMember().canInteract(victima)) {
            event.reply(
                "❌ No puedo aplicar timeout a **" + victima.getEffectiveName() + "** (su rol es demasiado alto)."
            ).setEphemeral(true).queue();
            return;
        }

        // Diferimos la respuesta porque la llamada REST del timeout es async
        event.deferReply().queue();

        victima.timeoutFor(Duration.ofMinutes(TIMEOUT_MINUTOS)).queue(
            success -> {
                EmbedBuilder embed = new EmbedBuilder();
                embed.setColor(Color.RED);
                embed.setTitle("🎰 ¡Ruleta Rusa!");
                embed.setDescription(
                    "La ruleta ha girado y... " + victima.getAsMention() + " **ha perdido!**\n" +
                    "⏱️ Timeout de **" + TIMEOUT_MINUTOS + " minuto** aplicado."
                );
                embed.setFooter("Iniciado por " + executor.getEffectiveName());
                event.getHook().sendMessageEmbeds(embed.build()).queue();
            },
            error -> event.getHook().sendMessage(
                "❌ Error al aplicar timeout a **" + victima.getEffectiveName() + "**: " + error.getMessage()
            ).queue()
        );
    }
}