package com.chunkvision.advchunkvis.gui;

public enum ModTab {
	DASHBOARD("advchunkvis.gui.tab.dashboard"),
	VISUALIZER("advchunkvis.gui.tab.visualizer"),
	INSPECTOR("advchunkvis.gui.tab.inspector"),
	WORLD_INFO("advchunkvis.gui.tab.worldinfo"),
	RENDERING("advchunkvis.gui.tab.rendering"),
	WAYPOINTS("advchunkvis.gui.tab.waypoints"),
	PERFORMANCE("advchunkvis.gui.tab.performance"),
	ADVANCED("advchunkvis.gui.tab.advanced");

	public final String translationKey;

	ModTab(String translationKey) {
		this.translationKey = translationKey;
	}
}
