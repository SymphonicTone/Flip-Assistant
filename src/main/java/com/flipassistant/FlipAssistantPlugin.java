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
import net.runelite.client.game.ItemManager;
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

	@Inject
	private ItemManager itemManager;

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
		StringBuilder actionText = new StringBuilder("<html><center>");
		boolean foundActionable = false;

		for(int i = 0; i < offers.length; i++){
			GrandExchangeOffer offer = offers[i];

			if (offer.getState() == GrandExchangeOfferState.EMPTY){
				emptySlots++;
				continue;
			}

			String itemName = itemManager.getItemComposition(offer.getItemId()).getName();
			int qtyDone = offer.getQuantitySold();
			int qtyTotal = offer.getTotalQuantity();
			int price = offer.getPrice();

			log.debug(
					"Slot {}: {} | {} | {}/{} @ {} gp",
					i, itemName, offer.getState(), qtyDone, qtyTotal, price
			);

			if (!foundActionable) {
				String actionLine = describeSlotAction(offer.getState(), itemName, qtyDone,qtyTotal);
				if (actionLine != null){
					actionText.append(actionLine);
					foundActionable = true;
				}
			}
		}

		int occupiedSlots = offers.length - emptySlots;
		log.debug("GE slots: {} occupied, {} empty", occupiedSlots, emptySlots);

		if (!foundActionable){
			actionText.append(String.format("GE Slots: <b>%d/%d</b> in use", occupiedSlots, offers.length));
		}

		actionText.append("</center></html>");
		panel.setActionText(actionText.toString());
	}

	private String describeSlotAction(GrandExchangeOfferState state, String itemName, int qtyDone, int qtyTotal){
		switch (state){
			case BOUGHT:
			return String.format("<b>Collect</b><br>%s (bought)", itemName);
			case SOLD:
				return String.format("<b>Collect</b><br>%s (sold)", itemName);
			case BUYING:
				return String.format("Buying %s<br>%d/%d filled", itemName, qtyDone, qtyTotal);
			case SELLING:
				return String.format("Selling %s<br>%d/%d filled", itemName, qtyDone, qtyTotal);
			case CANCELLED_BUY:
				return String.format("<b>Collect</b><br>%s (buy cancelled)", itemName);
			case CANCELLED_SELL:
				return String.format("<b>Collect</b><br>%s (sell cancelled)", itemName);
			default:
				return null;
		}
	};
}