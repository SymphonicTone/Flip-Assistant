package com.flipassistant;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.GrandExchangeOffer;
import net.runelite.api.GrandExchangeOfferState;
import net.runelite.api.events.GrandExchangeOfferChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;
import java.awt.image.BufferedImage;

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

	@Inject
	private ClientToolbar clientToolbar;

	private FlipAssistantPanel panel;
	private NavigationButton navButton;

	@Override
	protected void startUp() throws Exception
	{
		log.debug("Flip Assistant started!");

		panel = new FlipAssistantPanel();

		final BufferedImage icon = ImageUtil.loadImageResource(getClass(), "icon.png");

		navButton = NavigationButton.builder()
				.tooltip("Flip Assistant")
				.icon(icon)
				.priority(5)
				.panel(panel)
				.build();

		clientToolbar.addNavigation(navButton);
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.debug("Flip Assistant stopped!");
		clientToolbar.removeNavigation(navButton);
		panel = null;
		navButton = null;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			panel.setActionText("<html><center>Reading your account...<br>Please wait.</center></html>");
		}
		else if (gameStateChanged.getGameState() == GameState.LOGIN_SCREEN)
		{
			panel.setActionText("<html><center>Log in to the game<br>to get a flip suggestion</center></html>");
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() != 93)
		{
			return;
		}

		int gp = event.getItemContainer().count(995);
		log.debug("Current GP: {}", gp);

		if (gp > 0)
		{
			panel.setActionText(
					String.format("<html><center>Capital: <b>%,d gp</b><br>Fetching suggestions...</center></html>", gp)
			);
		}
		else
		{
			panel.setActionText("<html><center>Put coins in your inventory<br>to get a suggestion</center></html>");
		}
	}

	@Provides
	FlipAssistantConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(FlipAssistantConfig.class);
	}

	@Subscribe
	public void onGrandExchangeOfferChanged(GrandExchangeOfferChanged event){
		GrandExchangeOffer[] offers = client.getGrandExchangeOffers();

		int emptySlots = 0;
		for (GrandExchangeOffer offer : offers) {
			if (offer.getState() == GrandExchangeOfferState.EMPTY){
				emptySlots++;
			}
		}

		int occupiedSlots = offers.length - emptySlots;
		log.debug("GE slots: {} occupied, {} empty", occupiedSlots, emptySlots);

		panel.setActionText(
				String.format("<html><center>GE Slots: <b>%d/%d</b> in use</center></html>", occupiedSlots, offers.length)
		);
	}
}