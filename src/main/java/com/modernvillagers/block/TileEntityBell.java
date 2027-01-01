package com.modernvillagers.block;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

public class TileEntityBell extends TileEntity implements ITickable {

    private boolean isRinging = false;
    private int ringTicks = 0;
    private EnumFacing ringDirection = EnumFacing.NORTH;

    public void startRinging(EnumFacing direction) {
        this.ringDirection = direction != null ? direction : EnumFacing.NORTH;
        this.isRinging = true;
        this.ringTicks = 0;
    }

    public boolean isRinging() {
        return isRinging;
    }

    public int getRingTicks() {
        return ringTicks;
    }

    public EnumFacing getRingDirection() {
        return ringDirection;
    }

    @Override
    public boolean receiveClientEvent(int id, int type) {
        if (id == 1) {
            startRinging(EnumFacing.byHorizontalIndex(type & 3));
            return true;
        }
        return super.receiveClientEvent(id, type);
    }

    @Override
    public void update() {
        if (isRinging) {
            ringTicks++;
            if (ringTicks >= 50) {
                isRinging = false;
                ringTicks = 0;
            }
        }
    }
}
