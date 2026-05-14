package com.lolsito.discord.slashcommands;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import com.lolsito.discord.commands.VoiceKickManager;
import java.awt.Color;

public class VoiceKickSlashCommand implements SlashCommand {
    private final VoiceKickManager voiceKickManager;

    public VoiceKickSlashCommand(VoiceKickManager voiceKickManager) {
        this.voiceKickManager = voiceKickManager;
    }

    @Override
    public String getName() {
        return "voicekick";
    }

    @Override
    public String getDescription() {
        return "Inicia una votación para desconectar a un usuario del canal de voz";
    }

    @Override
    public SlashCommandData getCommandData() {
        return Commands.slash(getName(), getDescription())
            .addOption(OptionType.USER, "user", "Usuario a desconectar", true);
    }

    @Override
    public void execute(SlashCommandInteractionEvent event) {
        Member targetMember = event.getOption("user") != null ? event.getOption("user").getAsMember() : null;
        Member executorMember = event.getMember();

        if (targetMember == null) {
            event.reply("❌ Debes mencionar a un usuario").setEphemeral(true).queue();
            return;
        }

        // Verificar permisos
        if (!executorMember.canInteract(targetMember)) {
            event.reply("❌ No tienes permisos para votar por este usuario.").setEphemeral(true).queue();
            return;
        }

        // Verificar que el usuario está en un canal de voz
        if (targetMember.getVoiceState() == null || targetMember.getVoiceState().getChannel() == null) {
            event.reply("❌ El usuario no está en un canal de voz.").setEphemeral(true).queue();
            return;
        }

        // Crear mensaje de votación
        EmbedBuilder embed = new EmbedBuilder();
        embed.setColor(Color.YELLOW);
        embed.setTitle("🗳️ Votación para Desconectar del Canal de Voz");
        embed.setDescription("Se inició una votación para desconectar a " + targetMember.getAsMention() + " del canal de voz.");
        embed.addField("Usuario", targetMember.getEffectiveName(), false);
        embed.addField("Canal de Voz", targetMember.getVoiceState().getChannel().getName(), false);
        embed.addField("Duración", "60 segundos", false);
        embed.addField("Reacciones", "✅ = Sí (Desconectar)\n❌ = No (Cancelar)", false);
        embed.setFooter("Votación iniciada por " + executorMember.getEffectiveName());

        event.replyEmbeds(embed.build()).queue(interactionHook -> {
            interactionHook.retrieveOriginal().queue(sentMessage -> {
                // Agregar reacciones
                sentMessage.addReaction(Emoji.fromUnicode("✅")).queue();
                sentMessage.addReaction(Emoji.fromUnicode("❌")).queue();

                // Registrar la votación
                voiceKickManager.startVote(sentMessage.getIdLong(), targetMember, sentMessage.getChannel().getId(), sentMessage);
            });
        });
    }
}


