package com.lolsito.discord.commands;

public class VoiceKickManager extends AbstractVoteManager {

    @Override
    protected void executeAction(Vote vote) {
        vote.targetMember.getGuild().kickVoiceMember(vote.targetMember).queue(
            success -> {
                System.out.println("Usuario " + vote.targetMember.getEffectiveName() + " desconectado del canal de voz por votación");
                vote.triggerMessage.getChannel().sendMessage(
                    "✅ Votación completada: **" + vote.targetMember.getEffectiveName() +
                    "** fue desconectado del canal de voz (Votos: " + vote.yesVotes + " ✅, " + vote.noVotes + " ❌)"
                ).queue();
            },
            error -> {
                vote.triggerMessage.getChannel().sendMessage(
                    "❌ Error al desconectar a " + vote.targetMember.getAsMention() + ": " + error.getMessage()
                ).queue();
                System.err.println("Error al desconectar: " + error.getMessage());
            }
        );
    }

    @Override
    protected String getActionVerb() {
        return "desconectado";
    }
}