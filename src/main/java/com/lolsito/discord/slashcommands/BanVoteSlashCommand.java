package com.lolsito.discord.slashcommands;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import com.lolsito.discord.commands.VoteManager;
import java.awt.Color;

public class BanVoteSlashCommand implements SlashCommand {
    private final VoteManager voteManager;

    public BanVoteSlashCommand(VoteManager voteManager) {
        this.voteManager = voteManager;
    }

    @Override
    public String getName() {
        return "banvote";
    }

    @Override
    public String getDescription() {
        return "Inicia una votación para expulsar a un usuario del servidor";
    }

    @Override
    public SlashCommandData getCommandData() {
        return Commands.slash(getName(), getDescription())
            .addOption(OptionType.USER, "user", "Usuario a expulsar", true);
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

        // Crear mensaje de votación
        EmbedBuilder embed = new EmbedBuilder();
        embed.setColor(Color.RED);
        embed.setTitle("🗳️ Votación para Expulsar Usuario");
        embed.setDescription("Se inició una votación para expulsar a " + targetMember.getAsMention() + " del servidor.");
        embed.addField("Usuario", targetMember.getEffectiveName(), false);
        embed.addField("Duración", "60 segundos", false);
        embed.addField("Reacciones", "✅ = Sí (Expulsar)\n❌ = No (Cancelar)", false);
        embed.setFooter("Votación iniciada por " + executorMember.getEffectiveName());

        event.replyEmbeds(embed.build()).queue(interactionHook -> {
            interactionHook.retrieveOriginal().queue(sentMessage -> {
                // Agregar reacciones
                sentMessage.addReaction(Emoji.fromUnicode("✅")).queue();
                sentMessage.addReaction(Emoji.fromUnicode("❌")).queue();

                // Registrar la votación
                voteManager.startVote(sentMessage.getIdLong(), targetMember, sentMessage.getChannel().getId(), sentMessage);
            });
        });
    }
}



