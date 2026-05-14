package com.lolsito.discord.commands;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import java.awt.Color;

public class VoiceKickCommand implements Command {
    private final VoiceKickManager voiceKickManager;

    public VoiceKickCommand(VoiceKickManager voiceKickManager) {
        this.voiceKickManager = voiceKickManager;
    }

    @Override
    public String getName() {
        return "voicekick";
    }

    @Override
    public String getDescription() {
        return "Inicia una votación para desconectar a un usuario del canal de voz. Uso: !voicekick @usuario";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        // Verificar que hay un usuario mencionado
        if (event.getMessage().getMentions().getMembers().isEmpty()) {
            event.getChannel().sendMessage("❌ Debes mencionar a un usuario. Uso: !voicekick @usuario").queue();
            return;
        }

        Member targetMember = event.getMessage().getMentions().getMembers().get(0);
        Member executorMember = event.getMember();

        // Verificar permisos
        if (!executorMember.canInteract(targetMember)) {
            event.getChannel().sendMessage("❌ No tienes permisos para votar por este usuario.").queue();
            return;
        }

        // Verificar que el usuario está en un canal de voz
        if (targetMember.getVoiceState() == null || targetMember.getVoiceState().getChannel() == null) {
            event.getChannel().sendMessage("❌ El usuario no está en un canal de voz.").queue();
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

        event.getChannel().sendMessageEmbeds(embed.build()).queue(message -> {
            // Agregar reacciones
            message.addReaction(Emoji.fromUnicode("✅")).queue();
            message.addReaction(Emoji.fromUnicode("❌")).queue();

            // Registrar la votación
            voiceKickManager.startVote(message.getIdLong(), targetMember, message.getChannel().getId(), message);
        });
    }
}

