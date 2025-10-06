package ex.axlbasilio.simpleghasts.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class HappyGhastSpeedMixin {

    @Unique private static final Identifier MOUNTED_BOOST_ID = Identifier.of("simple-ghasts-alexelcapo", "mounted_speed_boost");
    @Unique private static final Identifier NO_RIDER_SLOW_ID = Identifier.of("simple-ghasts-alexelcapo", "no_rider_slowdown");

    // +100% (x2)
    @Unique private static final EntityAttributeModifier MOUNTED_BOOST =
            new EntityAttributeModifier(MOUNTED_BOOST_ID, 1.0, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    // -90% (se queda al 10%)
    @Unique private static final EntityAttributeModifier NO_RIDER_SLOW =
            new EntityAttributeModifier(NO_RIDER_SLOW_ID, -0.9, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    @Inject(method = "tickMovement", at = @At("TAIL"))
    private void simpleGhasts$tickMovement(CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;

        Identifier typeId = Registries.ENTITY_TYPE.getId(self.getType());
        if (typeId == null || !typeId.equals(Identifier.of("minecraft", "happy_ghast"))) return;

        boolean hasRider = self.hasPassengers();

        EntityAttributeInstance attr = self.getAttributeInstance(EntityAttributes.FLYING_SPEED);
        if (attr == null) attr = self.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);

        if (attr != null) {
            boolean hasBoost = attr.getModifier(MOUNTED_BOOST_ID) != null;
            boolean hasSlow  = attr.getModifier(NO_RIDER_SLOW_ID) != null;

            if (hasRider) {
                if (!hasBoost) attr.addPersistentModifier(MOUNTED_BOOST); // x2
                if (hasSlow)   attr.removeModifier(NO_RIDER_SLOW_ID);
            } else {
                if (!hasSlow)  attr.addPersistentModifier(NO_RIDER_SLOW); // 10%
                if (hasBoost)  attr.removeModifier(MOUNTED_BOOST_ID);
            }
        }

        var v = self.getVelocity();
        double maxSpeed = hasRider ? 0.60 : 0.06;

        double speed = v.length();
        if (speed > maxSpeed && speed > 1.0e-4) {
            self.setVelocity(v.normalize().multiply(maxSpeed));
        }

        if (!hasRider) {
            self.setVelocity(self.getVelocity().multiply(0.7));
        }

    }
}
