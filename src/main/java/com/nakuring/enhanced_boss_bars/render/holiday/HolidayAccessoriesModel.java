package com.nakuring.enhanced_boss_bars.render.holiday;

import com.nakuring.enhanced_boss_bars.EnhancedBossBars;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public final class HolidayAccessoriesModel {

    public static final ModelLayerLocation WITHER_HAT_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(EnhancedBossBars.MODID, "wither_christmas_hat"),
            "main"
    );

    public static final ModelLayerLocation DRAGON_ACCESSORIES_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(EnhancedBossBars.MODID, "dragon_christmas_accessories"),
            "main"
    );

    static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            EnhancedBossBars.MODID,
            "textures/entity/christmas_accessories.png"
    );

    private HolidayAccessoriesModel() {}

    public static LayerDefinition createWitherHatLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild(
                "hat_brim",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 1.5F, 10.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "hat_base",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -8.5F, -3.5F, 7.0F, 3.5F, 7.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "hat_middle",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -11.0F, -2.5F, 5.0F, 2.5F, 5.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "hat_crown",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -13.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "hat_bend",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -14.5F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "hat_pom",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.5F, -16.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.ZERO
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createDragonAccessoriesLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild(
                "hat_brim",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -5.5F, -6.5F, 11.0F, 1.2F, 11.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "hat_base",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.8F, -4.5F, 8.0F, 3.5F, 8.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "hat_middle",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.8F, -11.5F, -3.3F, 5.6F, 2.7F, 5.6F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "hat_crown",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.7F, -13.7F, -2.0F, 3.4F, 2.2F, 3.4F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "hat_pom",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.5F, -15.0F, -1.0F, 2.5F, 2.5F, 2.5F),
                PartPose.ZERO
        );

        root.addOrReplaceChild(
                "garland_wire",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.35F, -0.35F, 0.0F, 0.7F, 0.7F, 10.0F),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "garland_bulb",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.25F, -1.25F, -1.25F, 2.5F, 2.5F, 2.5F),
                PartPose.ZERO
        );

        return LayerDefinition.create(mesh, 64, 64);
    }

}
