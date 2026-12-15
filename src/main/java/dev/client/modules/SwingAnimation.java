package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Setting;

/** Changes your swing speed (see LivingEntityMixin). Speed < 1 = slow swing, > 1 = fast swing. */
public class SwingAnimation extends Module {
    public final Setting speed = setting("Speed", 0.6, 0.2, 3.0, 0.1);

    public SwingAnimation() { super("SwingAnimation", Category.VISUAL); }
}
