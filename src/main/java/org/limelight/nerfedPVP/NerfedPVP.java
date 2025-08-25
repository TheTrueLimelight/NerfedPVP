package org.limelight.nerfedPVP;

import com.destroystokyo.paper.event.inventory.PrepareResultEvent;

import org.bukkit.ChatColor;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;

import org.bukkit.event.inventory.InventoryOpenEvent;

import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;



public final class NerfedPVP extends JavaPlugin implements Listener {


    public static double pvpMultiplier;




    @Override
    public void onEnable() {
        FileConfiguration config = this.getConfig();

        //If the config hasn't been set before then set it
        if (config.getDouble("pvpMultiplier") == 0.0){
            config.set("pvpMultiplier",1.0);
            saveConfig();
        }
        //Load from config
        pvpMultiplier = config.getDouble("pvpMultiplier");

        //Load the event
        getServer().getPluginManager().registerEvents(new eventListener(this),this);

    }


    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
