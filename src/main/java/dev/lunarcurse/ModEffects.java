package dev.lunarcurse;

import dev.lunarcurse.effect.IncenseAuraEffect;
import dev.lunarcurse.effect.LunarFeverEffect;
import dev.lunarcurse.effect.WerewolfFormEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

public class ModEffects {
    public static final RegistryEntry<StatusEffect> LUNAR_FEVER = reg("lunar_fever", new LunarFeverEffect());
    public static final RegistryEntry<StatusEffect> WEREWOLF_FORM = reg("werewolf_form", new WerewolfFormEffect());
    public static final RegistryEntry<StatusEffect> INCENSE_AURA = reg("incense_aura", new IncenseAuraEffect());

    private static RegistryEntry<StatusEffect> reg(String name, StatusEffect e) {
        return Registry.registerReference(Registries.STATUS_EFFECT, LunarCurse.id(name), e);
    }
    public static void init() {}
}
