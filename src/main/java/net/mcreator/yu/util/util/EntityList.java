package net.mcreator.yu.util.util;

import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityLookup;

public class EntityList extends EntityLookup {
    @Override
    public void add(EntityAccess p_156815_) {
        if (!(Entities.list.contains(p_156815_.getClass().getName()))){
            super.add(p_156815_);
        }
    }
}
