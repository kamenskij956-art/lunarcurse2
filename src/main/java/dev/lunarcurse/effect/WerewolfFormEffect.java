package dev.lunarcurse.effect;

import dev.lunarcurse.LunarCurse;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/** Marker + stat boosts for a transformed player. Skin swap and locks are handled elsewhere. */
public class WerewolfFormEffect extends StatusEffect {
    public WerewolfFormEffect() {
        super(StatusEffectCategory.NEUTRAL, 0x4A3A2A);
        addAttributeModifier(EntityAttributes.GENERIC_ATTACK_DAMAGE, LunarCurse.id("form_damage"), 4.0, EntityAttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(EntityAttributes.GENERIC_MOVEMENT_SPEED, LunarCurse.id("form_speed"), 0.25, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        addAttributeModifier(EntityAttributes.GENERIC_MAX_HEALTH, LunarCurse.id("form_health"), 10.0, EntityAttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(EntityAttributes.GENERIC_JUMP_STRENGTH, LunarCurse.id("form_jump"), 0.15, EntityAttributeModifier.Operation.ADD_VALUE);
    }
}
