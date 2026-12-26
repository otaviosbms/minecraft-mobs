package com.otavi.mobmod.client.datagen;

import com.otavi.mobmod.client.taming.PetNameScreen;
import com.otavi.mobmod.core.ModEntityTypes;
import com.otavi.mobmod.core.ModItems;
import com.otavi.mobmod.core.ModMobs;
import com.otavi.mobmod.core.Translation;
import com.otavi.mobmod.entity.genetics.Sex;
import com.otavi.mobmod.entity.genetics.SkinVariant;
import com.otavi.mobmod.item.amulet.TamingAmuletItem;
import com.otavi.mobmod.taming.AmuletTaming;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class ModLanguageProvider extends FabricLanguageProvider {
    private final String locale;

    public ModLanguageProvider(FabricPackOutput output, String locale, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, locale, registries);
        this.locale = locale;
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder builder) {
        builder.add(Sex.MALE.translationKey(), new Translation("Male", "Macho").get(this.locale));
        builder.add(Sex.FEMALE.translationKey(), new Translation("Female", "Fêmea").get(this.locale));
        builder.add(SkinVariant.NORMAL.translationKey(), new Translation("Normal", "Normal").get(this.locale));
        builder.add(SkinVariant.ALBINO.translationKey(), new Translation("Albino", "Albino").get(this.locale));
        builder.add(SkinVariant.MELANISTIC.translationKey(), new Translation("Melanistic", "Melânico").get(this.locale));

        add(builder, TamingAmuletItem.CHARGES_TOOLTIP, "Animals left: %s/%s", "Animais restantes: %s/%s");
        add(builder, AmuletTaming.MESSAGE_NOT_YOURS, "This animal already has another owner", "Este animal já tem outro dono");
        add(builder, AmuletTaming.MESSAGE_NO_CHARGES, "The amulet is spent: craft it again with 2 gold ingots and 1 amethyst shard",
                "Amuleto esgotado: recarregue na bancada com 2 lingotes de ouro e 1 fragmento de ametista");
        add(builder, AmuletTaming.MESSAGE_FOLLOWING, "%s is following you", "%s está te seguindo");
        add(builder, AmuletTaming.MESSAGE_STAYING, "%s stopped following you", "%s parou de te seguir");
        add(builder, PetNameScreen.TITLE, "Name your animal", "Dê um nome ao seu animal");
        add(builder, PetNameScreen.NAME_FIELD, "Name", "Nome");
        add(builder, PetNameScreen.COLOR_LABEL, "Name color", "Cor do nome");

        for (var item : ModItems.ALL) {
            builder.add(item.item(), item.name().get(this.locale));
        }
        // The thrown projectile shows up in death messages
        builder.add(ModEntityTypes.FECES, new Translation("Feces", "Fezes").get(this.locale));

        for (var mob : ModMobs.ALL) {
            var name = mob.displayName().get(this.locale);
            builder.add(mob.type(), name);
            if (mob.spawnEgg() != null) {
                builder.add(mob.spawnEgg(), spawnEggName(name));
            }
            if (mob.food() != null) {
                builder.add(mob.food().tag(), mob.food().tagName().get(this.locale));
            }
        }
    }

    private void add(TranslationBuilder builder, String key, String english, String portuguese) {
        builder.add(key, new Translation(english, portuguese).get(this.locale));
    }

    private String spawnEggName(String mobName) {
        return switch (this.locale) {
            case "pt_br" -> "Ovo Gerador de " + mobName;
            default -> mobName + " Spawn Egg";
        };
    }
}
