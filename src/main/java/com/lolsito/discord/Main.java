package com.lolsito.discord;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.requests.GatewayIntent;
import com.lolsito.discord.bot.BotListener;
import com.lolsito.discord.commands.VoiceKickManager;
import com.lolsito.discord.commands.VoteManager;
import com.lolsito.discord.config.ConfigLoader;
import com.lolsito.discord.slashcommands.BanVoteSlashCommand;
import com.lolsito.discord.slashcommands.EquiposSlashCommand;
import com.lolsito.discord.slashcommands.HelpSlashCommand;
import com.lolsito.discord.slashcommands.PingSlashCommand;
import com.lolsito.discord.slashcommands.RuletaSlashCommand;
import com.lolsito.discord.slashcommands.SlashCommandManager;
import com.lolsito.discord.slashcommands.SorteoSlashCommand;
import com.lolsito.discord.slashcommands.VoiceKickSlashCommand;

public class Main {
    public static void main(String[] args) throws Exception {
        ConfigLoader config = new ConfigLoader();
        String token = config.getBotToken();

        if (token == null || token.equals("YOUR_BOT_TOKEN")) {
            System.out.println("Por favor, configura tu token en config.properties");
            return;
        }

        SlashCommandManager slashCommandManager = new SlashCommandManager();
        VoteManager voteManager = new VoteManager();
        VoiceKickManager voiceKickManager = new VoiceKickManager();

        // Registrar slash commands
        slashCommandManager.registerCommand(new PingSlashCommand());
        slashCommandManager.registerCommand(new BanVoteSlashCommand(voteManager));
        slashCommandManager.registerCommand(new VoiceKickSlashCommand(voiceKickManager));
        slashCommandManager.registerCommand(new SorteoSlashCommand());
        slashCommandManager.registerCommand(new EquiposSlashCommand());
        slashCommandManager.registerCommand(new RuletaSlashCommand());
        slashCommandManager.registerCommand(new HelpSlashCommand(slashCommandManager));

        JDA jda = JDABuilder.createDefault(token)
                .setActivity(Activity.playing("Slash Commands"))
                .addEventListeners(new BotListener(slashCommandManager, voteManager, voiceKickManager))
                .enableIntents(
                    GatewayIntent.MESSAGE_CONTENT,
                    GatewayIntent.GUILD_MESSAGE_REACTIONS,
                    GatewayIntent.GUILD_VOICE_STATES
                )
                .build();

        jda.awaitReady();
        System.out.println("Bot iniciado correctamente!");
    }
}