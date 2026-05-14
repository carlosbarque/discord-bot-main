package com.lolsito.discord.commands;

import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public abstract class AbstractVoteManager {
    public static class Vote {
        public long messageId;
        public Member targetMember;
        public String channelId;
        public Message triggerMessage;
        public int yesVotes = 0;
        public int noVotes = 0;
        public Set<String> votedUsers = new HashSet<>();
        public boolean finished = false;
    }

    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private static final long VOTE_DURATION_SECS = 60;
    protected static final double THRESHOLD = 0.5;

    private final Map<Long, Vote> activeVotes = new ConcurrentHashMap<>();

    public void startVote(long messageId, Member targetMember, String channelId, Message triggerMessage) {
        Vote vote = new Vote();
        vote.messageId = messageId;
        vote.targetMember = targetMember;
        vote.channelId = channelId;
        vote.triggerMessage = triggerMessage;

        activeVotes.put(messageId, vote);
        scheduler.schedule(() -> finishVote(messageId), VOTE_DURATION_SECS, TimeUnit.SECONDS);
    }

    public void addVote(long messageId, String userId, boolean isYes) {
        Vote vote = activeVotes.get(messageId);
        if (vote == null || vote.finished) return;
        if (vote.votedUsers.contains(userId)) return;

        vote.votedUsers.add(userId);
        if (isYes) vote.yesVotes++;
        else vote.noVotes++;
    }

    public Vote getVote(long messageId) {
        return activeVotes.get(messageId);
    }

    public Vote finishVote(long messageId) {
        Vote vote = activeVotes.get(messageId);
        if (vote == null || vote.finished) return null;

        vote.finished = true;
        int totalVotes = vote.yesVotes + vote.noVotes;

        if (totalVotes > 0 && (double) vote.yesVotes / totalVotes >= THRESHOLD) {
            executeAction(vote);
        } else if (totalVotes > 0) {
            vote.triggerMessage.getChannel().sendMessage(
                "❌ Votación rechazada: " + vote.targetMember.getAsMention() +
                " NO fue " + getActionVerb() + " (Votos: " + vote.yesVotes + " ✅, " + vote.noVotes + " ❌)"
            ).queue();
        } else {
            vote.triggerMessage.getChannel().sendMessage(
                "⚠️ Votación finalizada sin votos para " + vote.targetMember.getAsMention()
            ).queue();
        }

        scheduler.schedule(() -> activeVotes.remove(messageId), 10, TimeUnit.SECONDS);
        return vote;
    }

    public boolean isVoteActive(long messageId) {
        Vote vote = activeVotes.get(messageId);
        return vote != null && !vote.finished;
    }

    protected abstract void executeAction(Vote vote);

    protected abstract String getActionVerb();
}
