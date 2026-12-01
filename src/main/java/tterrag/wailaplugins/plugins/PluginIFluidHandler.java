package tterrag.wailaplugins.plugins;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants.NBT;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import com.enderio.core.common.util.BlockCoord;

import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaRegistrar;
import mcp.mobius.waila.api.SpecialChars;
import mcp.mobius.waila.api.impl.ConfigHandler;
import tterrag.wailaplugins.api.Plugin;

@Plugin(name = "IFluidHandler")
public class PluginIFluidHandler extends PluginBase {

    private static final String BLOOD_ALTAR_CLASS = "WayofTime.alchemicalWizardry.common.tileEntity.TEAltar";
    private static final String BLOOD_ALTAR_CONFIG = "bm.bloodAltar";

    @Override
    public void load(IWailaRegistrar registrar) {
        super.load(registrar);

        registerBody(IFluidHandler.class);
        registerNBT(IFluidHandler.class);
    }

    @Override
    protected void getBody(ItemStack stack, List<String> currenttip, IWailaDataAccessor accessor) {
        NBTTagCompound tag = accessor.getNBTData();
        TileEntity tile = accessor.getTileEntity();
        if (tile != null && BLOOD_ALTAR_CLASS.equals(tile.getClass().getName())
                && tag.hasKey("altar", NBT.TAG_COMPOUND)
                && ConfigHandler.instance().getConfig(BLOOD_ALTAR_CONFIG)) {
            return;
        }

        addTankTooltip(currenttip, readFluidInfosFromNBT(tag));
    }

    public static void addTankTooltip(List<String> currenttip, FluidTankInfo... tanks) {
        for (FluidTankInfo tank : tanks) {
            if (tank != null) {
                final boolean isEmpty = tank.fluid == null;
                currenttip.add(
                        SpecialChars.getRenderString(
                                "waila.fluid",
                                isEmpty ? "EMPTYFLUID" : tank.fluid.getFluid().getName(),
                                isEmpty ? "EMPTYFLUID" : tank.fluid.getLocalizedName(),
                                (isEmpty ? 0 : tank.fluid.amount) + "",
                                tank.capacity + ""));
            }
        }
    }

    @Override
    protected void getNBTData(TileEntity te, NBTTagCompound tag, World world, BlockCoord pos) {
        writeFluidInfoToNBT((IFluidHandler) te, tag);
    }

    public static void writeFluidInfoToNBT(IFluidHandler te, NBTTagCompound tag) {
        FluidTankInfo[] infos = ((IFluidHandler) te).getTankInfo(ForgeDirection.UNKNOWN);
        if (infos != null && infos.length > 0) {
            NBTTagList infoList = new NBTTagList();
            for (FluidTankInfo info : infos) {
                NBTTagCompound infoTag = new NBTTagCompound();
                writeFluidInfoToNBT(info, infoTag);
                infoList.appendTag(infoTag);
            }
            tag.setTag("fluidInfo", infoList);
        }
    }

    public static FluidTankInfo[] readFluidInfosFromNBT(NBTTagCompound tag) {
        NBTTagList list = tag.getTagList("fluidInfo", NBT.TAG_COMPOUND);
        FluidTankInfo[] ret = new FluidTankInfo[list.tagCount()];
        for (int i = 0; i < ret.length; i++) {
            ret[i] = readFluidInfoFromNBT(list.getCompoundTagAt(i));
        }
        return ret;
    }

    public static void writeFluidInfoToNBT(FluidTankInfo info, NBTTagCompound tag) {
        if (info.fluid != null) {
            NBTTagCompound fluidTag = new NBTTagCompound();
            info.fluid.writeToNBT(fluidTag);
            tag.setTag("fluid", fluidTag);
        }
        tag.setInteger("capacity", info.capacity);
    }

    public static FluidTankInfo readFluidInfoFromNBT(NBTTagCompound tag) {
        FluidStack fluid = tag.hasKey("fluid") ? FluidStack.loadFluidStackFromNBT(tag.getCompoundTag("fluid")) : null;
        int capacity = tag.getInteger("capacity");
        return new FluidTankInfo(fluid, capacity);
    }
}
