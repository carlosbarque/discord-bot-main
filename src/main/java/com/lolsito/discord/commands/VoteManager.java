package com.lolsito.discord.commands;

import net.dv8tion.jda.api.exceptions.HierarchyException;

public class VoteManager extends AbstractVoteManager {

    @Override
    protected void executeAction(Vote vote) {
        vote.targetMember.kick().queue(
            success -> {
                System.out.println("Usuario " + vote.targetMember.getEffectiveName() + " expulsado por votación");
                vote.triggerMessage.getChannel().sendMessage(
                    "✅ Votación completada: **" + vote.targetMember.getEffectiveName() +
                    "** fue expulsado del servidor (Votos: " + vote.yesVotes + " ✅, " + vote.noVotes + " ❌)"
                ).queue();
            },
            error -> {
                if (error instanceof HierarchyException) {
                    vote.triggerMessage.getChannel().sendMessage(
                        "❌ No se pudo expulsar a " + vote.targetMember.getAsMention() +
                        " - El bot no tiene permisos suficientes (el usuario tiene un rol muy alto).\n" +
                        "Votos: " + vote.yesVotes + " ✅, " + vote.noVotes + " ❌"
                    ).queue();
                    System.err.println("Permisos insuficientes: " + error.getMessage());
                } else {
                    vote.triggerMessage.getChannel().sendMessage(
                        "❌ Error al expulsar a " + vote.targetMember.getAsMention() + ": " + error.getMessage()
                    ).queue();
                    System.err.println("Error al expulsar: " + error.getMessage());
                }
            }
        );
    }

    @Override
    protected String getActionVerb() {
        return "expulsado";
    }
}