package org.limelight.nerfedPVP;


import com.destroystokyo.paper.event.inventory.PrepareResultEvent;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

import static org.limelight.nerfedPVP.NerfedPVP.pvpMultiplier;



public class eventListener implements Listener {


    private final NamespacedKey damageNameSpace;
    private final NamespacedKey speedNameSpace;

    eventListener(JavaPlugin plugin){
        this.damageNameSpace = new NamespacedKey(plugin,"generic.attackDamage");
        this.speedNameSpace = new NamespacedKey(plugin,"generic.attackSpeed");
    }

    public double getBaseDamage(ItemStack itemStack){
        return switch (itemStack.getType().getKey().getKey()){
            case "netherite_sword" -> 8.0;
            case "diamond_sword", "wooden_axe", "gold_axe" -> 7.0;
            case "iron_sword", "netherite_pickaxe", "mace" -> 6.0;
            case "stone_sword", "diamond_pickaxe" -> 5.0;
            case "gold_sword", "iron_pickaxe", "wooden_sword" -> 4.0;
            case "netherite_axe" -> 10.0;
            case "diamond_axe", "stone_axe", "iron_axe", "trident" -> 9.0;
            case "stone_pickaxe" -> 3.0;
            case "gold_pickaxe", "wooden_pickaxe" -> 2.0;
            case "netherite_shovel" -> 6.5;
            case "diamond_shovel" -> 5.5;
            case "iron_shovel" -> 4.5;
            case "stone_shovel" -> 3.5;
            case "gold_shovel", "wooden_shovel" -> 2.5;
            case "netherite_hoe", "wooden_hoe", "gold_hoe", "iron_hoe", "diamond_hoe" -> 1.0;
            default -> 0;
        };
    }

    public double getBaseSpeed(String[] args){
        return switch (args.length) {
            case 2 -> switch (args[1]) {
                case "sword" -> 1.6;
                case "pickaxe" -> 1.2;
                case "shovel" -> 1.5;
                case "hoe" -> switch (args[0]) {
                    case "diamond", "netherite" -> 4.0;
                    case "wooden", "gold" -> 1.0;
                    case "iron" -> 3.0;
                    case "stone" -> 2.0;
                    default -> 0.0;
                };
                case "axe" -> switch (args[0]) {
                    case "diamond", "netherite", "gold" -> 1.0;
                    case "wooden", "stone" -> 0.8;
                    case "iron" -> 0.9;
                    default -> 0.0;
                };
                default -> 0.0;
            };
            case 1 -> switch (args[0]) {
                case "mace" -> 0.6;
                case "trident" -> 1.1;
                default -> 0.0;
            };
            default -> 0.0;
        };
    }


    private double round(double num, int digits){
        double pow = Math.pow(10,digits);
        return Math.round(num * pow)/pow;
    }

    private void setCorrectLore(ItemStack itemStack, String[] args){
        try {
            ItemMeta itemMeta = itemStack.getItemMeta();
            //Gets the damage
            double baseDamage = getBaseDamage(itemStack);
            double attackSpeed = getBaseSpeed(args);

            //Creates the lore
            List<String> newLore = new ArrayList<>();
            newLore.add("");
            newLore.add(ChatColor.GRAY + "When in Main Hand:");
            newLore.add(ChatColor.DARK_GREEN + " " + round(baseDamage * pvpMultiplier, 3) + " Attack Damage");
            newLore.add(ChatColor.DARK_GREEN + " " + attackSpeed + " Attack Speed");


            AttributeModifier attackModifier = new AttributeModifier(damageNameSpace, baseDamage, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND);
            AttributeModifier speedModifier = new AttributeModifier(speedNameSpace, attackSpeed - 4, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND);

            itemMeta.addAttributeModifier(Attribute.ATTACK_DAMAGE, attackModifier);
            itemMeta.addAttributeModifier(Attribute.ATTACK_SPEED, speedModifier);

            //Actually hide the attributes
            itemMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);

            //Applies the lore and the itemMeta
            itemMeta.setLore(newLore);
            itemStack.setItemMeta(itemMeta);
        } catch (Exception ignored) {}
    }


    private boolean isWeapon(String[] args){
        return switch (args[args.length-1]){
            case "sword","axe","pickaxe","shovel","hoe","mace","trident"-> true;
            default -> false;
        };
    }

    @EventHandler
    public void InventoryOpen(InventoryOpenEvent event){
        Inventory inventory = event.getInventory();
        for (int i = 0;i < inventory.getSize() ; i++){
            ItemStack item = inventory.getItem(i);

            // if the item isn't empty
            if (item!= null ){

                String[] args = item.getType().getKey().getKey().split("_");

                // If it's a weapon
                if (isWeapon(args)) {

                    //If it hasn't been edited before then add lore to it
                    ItemStack itemClone = item.clone();
                    setCorrectLore(itemClone , args);

                    //then replace it with the current slot
                    inventory.setItem(i, itemClone);
                }
            }
        }
    }


    @EventHandler
    public void BeforeCraftingEvent(PrepareResultEvent event){
        ItemStack item = event.getResult();

        //If the slot isn't empty
        if (item!= null){
            String[] args = item.getType().getKey().getKey().split("_");

            //If the result is a weapon
            if (isWeapon(args)) {

                //If it hasn't been edited before then add lore to it
                ItemStack itemClone = item.clone();
                setCorrectLore(itemClone , args);

                //then replace it with the current slot
                event.setResult(itemClone);
            }
        }
    }

    @EventHandler
    public void PlayerDamageEntity(EntityDamageByEntityEvent event){
        //If the damager is a player

        if (event.getDamager() instanceof Player){
            //Set the damage to the damage * the pvpMultiplier
            event.setDamage(event.getDamage()*pvpMultiplier);
        }
    }

    @EventHandler
    public void PlayerPickupItem(EntityPickupItemEvent event){
        //If the entity is a player
        if (event.getEntity() instanceof Player){
            ItemStack item = event.getItem().getItemStack();
            String[] args = item.getType().getKey().getKey().split("_");
            //If it's a weapon
            if (isWeapon(args)){
                //And if it hasn't been edited before then edit it
                setCorrectLore(item,args);
            }
        }
    }
}
