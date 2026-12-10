/**
 * Copyright (C) Glitchfiend
 * <p>
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 * <p>
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 * <p>
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */
package terrablender.mixin;

import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltinRegistryBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import terrablender.core.TerraBlender;
import terrablender.worldgen.surface.NamespacedSurfaceRuleSource;

@Mixin(BuiltinRegistryBuilder.class)
public abstract class MixinBuiltInRegistries
{
    @ModifyArgs(
        method = "registerSimple",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/registries/BuiltinRegistryBuilder;internalRegister(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/WritableRegistry;Lnet/minecraft/core/registries/BuiltinRegistryBuilder$RegistryBootstrap;)Lnet/minecraft/core/WritableRegistry;"
        ),
        remap = false
    )
    private void wrapMaterialRuleBootstrap(Args args)
    {
        ResourceKey<?> key = args.get(0);
        if (key == Registries.MATERIAL_RULE_TYPE)
        {
            BuiltinRegistryBuilder.RegistryBootstrap<Object> bootstrap = args.get(2);
            args.set(2, (BuiltinRegistryBuilder.RegistryBootstrap<Object>) registry -> {
                // Run the Vanilla bootstrap
                bootstrap.run(registry);

                // Run our bootstrap
                Registry.register(registry, Identifier.fromNamespaceAndPath(TerraBlender.MOD_ID, "merged"), NamespacedSurfaceRuleSource.CODEC);
            });
        }
    }
}
