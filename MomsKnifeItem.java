package com.isaacmod.item;

import net.minecraft.item.Item;
import net.minecraft.item.ToolMaterial;

public class MomsKnifeItem extends Item {
    public MomsKnifeItem(ToolMaterial material, float attackDamage, float attackSpeed, Settings settings) {
        super(settings.sword(material, attackDamage, attackSpeed));
    }
}
