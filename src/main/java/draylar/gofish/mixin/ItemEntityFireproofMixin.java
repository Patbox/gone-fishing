package draylar.gofish.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import draylar.gofish.api.FireproofEntity;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemEntity.class)
public abstract class ItemEntityFireproofMixin extends Entity implements FireproofEntity {

    @Shadow
    private @Nullable EntityReference<Entity> thrower;
    @Unique
    private boolean fireImmune = false;

    public ItemEntityFireproofMixin(EntityType<?> type, Level world) {
        super(type, world);
    }


    @ModifyReturnValue(
            method = "fireImmune",
            at = @At("RETURN"))
    private boolean isLavaFishingLoot(boolean original) {
        return original || this.fireImmune;
    }

    @ModifyExpressionValue(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;canBeHurtBy(Lnet/minecraft/world/damagesource/DamageSource;)Z"))
    private boolean preventFireDamage(boolean original, @Local(argsOnly = true) DamageSource source) {
        return original && !(this.fireImmune && source.is(DamageTypeTags.IS_FIRE));
    }

    @Override
    public boolean isOnFire() {
        if(gf_isFireproof()) {
            return false;
        }

        return super.isOnFire();
    }

    @Override
    public boolean gf_isFireproof() {
        return this.fireImmune;
    }

    @Override
    public void gf_setFireproof(boolean value) {
        this.fireImmune = value;
    }
}
