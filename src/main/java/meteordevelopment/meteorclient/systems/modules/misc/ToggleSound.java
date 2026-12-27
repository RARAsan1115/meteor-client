/*
 * Local addition to this Meteor Client build.
 */

package meteordevelopment.meteorclient.systems.modules.misc;

import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

/**
 * Plays a short chime whenever a Meteor module is toggled on or off.
 *
 * <p>Hooked at the end of {@link Module#toggle()} so keybinds, the ClickGUI, commands and
 * addon-driven toggles are all covered. Silent while no world is loaded, and still chimes
 * when this module itself is switched on or off.</p>
 *
 * <p>The {@code sound} setting selects between the original synthesised RARA chimes and
 * OpenHachimi's {@code enable.ogg} / {@code disable.ogg} toggle sounds.</p>
 */
public class ToggleSound extends Module {
    private static final SoundEvent ENABLE_SOUND = SoundEvent.of(Identifier.of("meteor-client", "toggle_enable"));
    private static final SoundEvent DISABLE_SOUND = SoundEvent.of(Identifier.of("meteor-client", "toggle_disable"));
    private static final SoundEvent HACHIMI_ENABLE_SOUND = SoundEvent.of(Identifier.of("meteor-client", "hachimi_enable"));
    private static final SoundEvent HACHIMI_DISABLE_SOUND = SoundEvent.of(Identifier.of("meteor-client", "hachimi_disable"));

    public enum SoundSet {
        RARA("RARA"),
        OpenHachimi("OpenHachimi");

        private final String name;

        SoundSet(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<SoundSet> sound = sgGeneral.add(new EnumSetting.Builder<SoundSet>()
        .name("sound")
        .description("Which toggle sound set to play.")
        .defaultValue(SoundSet.RARA)
        .build()
    );

    private final Setting<Double> volume = sgGeneral.add(new DoubleSetting.Builder()
        .name("volume")
        .description("Volume of the module toggle sound.")
        .defaultValue(1.0)
        .min(0.0)
        .max(2.0)
        .sliderRange(0.0, 2.0)
        .build()
    );

    public ToggleSound() {
        super(Categories.Misc, "toggle-sound", "Plays a sound when a module is toggled on or off.");
    }

    public static void onModuleToggled(Module module, boolean enabled) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.world == null) return;

        Modules modules = Modules.get();
        if (modules == null) return;

        ToggleSound toggleSound = modules.get(ToggleSound.class);
        if (toggleSound == null) return;
        if (module != toggleSound && !toggleSound.isActive()) return;

        toggleSound.play(enabled);
    }

    private void play(boolean enabled) {
        if (mc.world == null) return;

        float soundVolume = volume.get().floatValue();
        if (soundVolume <= 0.0F) return;

        boolean useHachimi = sound.get() == SoundSet.OpenHachimi;
        SoundEvent event;
        if (useHachimi) {
            event = enabled ? HACHIMI_ENABLE_SOUND : HACHIMI_DISABLE_SOUND;
        } else {
            event = enabled ? ENABLE_SOUND : DISABLE_SOUND;
        }

        mc.getSoundManager().play(PositionedSoundInstance.master(event, 1.0F, soundVolume));
    }
}
