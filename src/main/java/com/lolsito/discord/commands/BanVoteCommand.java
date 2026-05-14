package com.lolsito.discord.commands;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import java.awt.Color;

public class BanVoteCommand implements Command {
    private final VoteManager voteManager;

    public BanVoteCommand(VoteManager voteManager) {
        this.voteManager = voteManager;
    }

    @Override
    public String getName() {
        return "banvote";
    }

    @Override
    public String getDescription() {
        return "Inicia una votación para expulsar a un usuario del canal de voz. Uso: !banvote @usuario";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        // Verificar que hay un usuario mencionado
        if (event.getMessage().getMentions().getMembers().isEmpty()) {
            event.getChannel().sendMessage("❌ Debes mencionar a un usuario. Uso: !banvote @usuario").queue();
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
        embed.setColor(Color.RED);
        embed.setTitle("🗳️ Votación para Expulsar Usuario");
        embed.setDescription("Se inició una votación para expulsar a " + targetMember.getAsMention() + ".");
        embed.addField("Usuario", targetMember.getEffectiveName(), false);
        embed.addField("Duración", "60 segundos", false);
        embed.addField("Reacciones", "✅ = Sí (Expulsar)\n❌ = No (Cancelar)", false);
        embed.setFooter("Votación iniciada por " + executorMember.getEffectiveName());

        event.getChannel().sendMessageEmbeds(embed.build()).queue(message -> {
            message.addReaction(Emoji.fromUnicode("✅")).queue();
            message.addReaction(Emoji.fromUnicode("❌")).queue();

            voteManager.startVote(message.getIdLong(), targetMember, message.getChannel().getId(), message);
        });
    }
}

