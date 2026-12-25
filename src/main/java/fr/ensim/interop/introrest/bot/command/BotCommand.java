package fr.ensim.interop.introrest.bot.command;

/**
 * One thing that the bot can do. To add a command, write a class that implements this
 * interface: the rest of the code does not change.
 *
 * <p>The first command that matches answers, so the @Order matters. "ajoute blague" also
 * contains "blague", so the command that adds a joke comes before the one that tells a joke.
 */
public interface BotCommand {

	boolean matches(ChatMessage message);

	String reply(ChatMessage message);
}
