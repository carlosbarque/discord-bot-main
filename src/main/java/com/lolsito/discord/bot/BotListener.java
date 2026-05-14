package com.lolsito.discord.bot;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import com.lolsito.discord.commands.AbstractVoteManager;
import com.lolsito.discord.commands.VoiceKickManager;
import com.lolsito.discord.commands.VoteManager;
import com.lolsito.discord.slashcommands.SlashCommand;
import com.lolsito.discord.slashcommands.SlashCommandManager;

import java.util.stream.Collectors;

public class BotListener extends ListenerAdapter {
    private final SlashCommandManager slashCommandManager;
    private final VoteManager voteManager;
    private final VoiceKickManager voiceKickManager;

    public BotListener(SlashCommandManager slashCommandManager, VoteManager voteManager, VoiceKickManager voiceKickManager) {
        this.slashCommandManager = slashCommandManager;
        this.voteManager = voteManager;
        this.voiceKickManager = voiceKickManager;
    }

    @Override
    public void onReady(ReadyEvent event) {
        var commandDataList = slashCommandManager.getCommands().values().stream()
            .map(SlashCommand::getCommandData)
            .collect(Collectors.toList());

        System.out.println("Registrando " + commandDataList.size() + " comandos con Discord...");

        event.getJDA().updateCommands()
            .addCommands(commandDataList)
            .queue(
                cmds -> System.out.println("Comandos registrados OK: " + cmds.stream()
                    .map(net.dv8tion.jda.api.interactions.commands.Command::getName)
                    .collect(Collectors.joining(", "))),
                error -> System.err.println("Error registrando comandos: " + error.getMessage())
            );
    }

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        System.out.println("Comando recibido: /" + event.getName());
        slashCommandManager.handleCommand(event);
    }

    @Override
    public void onMessageReactionAdd(MessageReactionAddEvent event) {
        if (event.getUser().isBot()) return;

        long messageId = event.getMessageIdLong();
        String emoji = event.getReaction().getEmoji().getName();
        String userId = event.getUser().getId();

        // Verificar votación de ban
        AbstractVoteManager.Vote vote = voteManager.getVote(messageId);
        if (vote != null && !vote.finished) {
            if (emoji.equals("✅")) {
                voteManager.addVote(messageId, userId, true);
            } else if (emoji.equals("❌")) {
                voteManager.addVote(messageId, userId, false);
            }
            return;
        }

        // Verificar votación de voice kick
        AbstractVoteManager.Vote voiceVote = voiceKickManager.getVote(messageId);
        if (voiceVote != null && !voiceVote.finished) {
            if (emoji.equals("✅")) {
                voiceKickManager.addVote(messageId, userId, true);
            } else if (emoji.equals("❌")) {
                voiceKickManager.addVote(messageId, userId, false);
            }
        }
    }
}
