package com.example.weatherboost;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public final class WeatherBoostPlugin extends JavaPlugin implements Listener {

    private int min;
    private int max;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        min = Math.max(20, getConfig().getInt("clear-min-ticks", 6000));
        max = Math.max(min, getConfig().getInt("clear-max-ticks", 18000));

        getServer().getPluginManager().registerEvents(this, this);

        // Shorten any dry period that is already running.
        for (World world : Bukkit.getWorlds()) {
            if (world.getEnvironment() == World.Environment.NORMAL) {
                shorten(world);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onWeatherChange(WeatherChangeEvent event) {
        if (event.toWeatherState()) return; // rain is starting: nothing to do
        World world = event.getWorld();
        if (world.getEnvironment() != World.Environment.NORMAL) return;
        // The event fires before the change, so apply our value one tick later.
        Bukkit.getScheduler().runTask(this, () -> shorten(world));
    }

    private void shorten(World world) {
        if (world.hasStorm()) return;
        world.setClearWeatherDuration(ThreadLocalRandom.current().nextInt(min, max + 1));
    }
}
