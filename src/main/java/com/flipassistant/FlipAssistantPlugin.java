package com.flipassistant;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.events.ItemContainerChanged;

@Slf4j
@PluginDescriptor(
	name = "Flip Assistant"
)
public class FlipAssistantPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private FlipAssistantConfig config;

	@Override
	protected void startUp() throws Exception
	{
		log.debug("Flip Assistant started!");
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.debug("Flip Assistant stopped!");
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "Example says " + config.greeting(), null);
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event){
		if (event.getContainerId() != 93){
			return;
		}

		int gp = event.getItemContainer().count(995);
		log.debug("Current GP: {}", gp);
	}

	@Provides
	FlipAssistantConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(FlipAssistantConfig.class);
	}
}