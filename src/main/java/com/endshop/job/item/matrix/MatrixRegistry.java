package com.endshop.job.item.matrix;

import com.endshop.job.EndshopJob;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.*;

/**
 * 基质注册表 - 管理所有基质物品
 */
public class MatrixRegistry {
    private static final MatrixRegistry INSTANCE = new MatrixRegistry();
    
    private final Map<ResourceLocation, MatrixItem> matrices = new LinkedHashMap<>();
    
    private MatrixRegistry() {
        registerDefaultMatrices();
    }
    
    public static MatrixRegistry getInstance() {
        return INSTANCE;
    }
    
    private void registerDefaultMatrices() {
        // ===== 1级基质 =====
        register("matrix_striker_t1", new MatrixItem(
                new Item.Properties(), MatrixType.STRIKER, 1,
                MatrixType.STRIKER.getBonusesForTier(1)));
        
        register("matrix_guardian_t1", new MatrixItem(
                new Item.Properties(), MatrixType.GUARDIAN, 1,
                MatrixType.GUARDIAN.getBonusesForTier(1)));
        
        register("matrix_mage_t1", new MatrixItem(
                new Item.Properties(), MatrixType.MAGE, 1,
                MatrixType.MAGE.getBonusesForTier(1)));
        
        register("matrix_healer_t1", new MatrixItem(
                new Item.Properties(), MatrixType.HEALER, 1,
                MatrixType.HEALER.getBonusesForTier(1)));
        
        // ===== 2级基质 =====
        register("matrix_striker_t2", new MatrixItem(
                new Item.Properties(), MatrixType.STRIKER, 2,
                MatrixType.STRIKER.getBonusesForTier(2)));
        
        register("matrix_guardian_t2", new MatrixItem(
                new Item.Properties(), MatrixType.GUARDIAN, 2,
                MatrixType.GUARDIAN.getBonusesForTier(2)));
        
        register("matrix_mage_t2", new MatrixItem(
                new Item.Properties(), MatrixType.MAGE, 2,
                MatrixType.MAGE.getBonusesForTier(2)));
        
        register("matrix_healer_t2", new MatrixItem(
                new Item.Properties(), MatrixType.HEALER, 2,
                MatrixType.HEALER.getBonusesForTier(2)));
        
        register("matrix_swift_t2", new MatrixItem(
                new Item.Properties(), MatrixType.SWIFT, 2,
                MatrixType.SWIFT.getBonusesForTier(2)));
        
        // ===== 3级基质 =====
        register("matrix_striker_t3", new MatrixItem(
                new Item.Properties(), MatrixType.STRIKER, 3,
                MatrixType.STRIKER.getBonusesForTier(3)));
        
        register("matrix_guardian_t3", new MatrixItem(
                new Item.Properties(), MatrixType.GUARDIAN, 3,
                MatrixType.GUARDIAN.getBonusesForTier(3)));
        
        register("matrix_mage_t3", new MatrixItem(
                new Item.Properties(), MatrixType.MAGE, 3,
                MatrixType.MAGE.getBonusesForTier(3)));
        
        register("matrix_healer_t3", new MatrixItem(
                new Item.Properties(), MatrixType.HEALER, 3,
                MatrixType.HEALER.getBonusesForTier(3)));
        
        register("matrix_tanker_t3", new MatrixItem(
                new Item.Properties(), MatrixType.TANKER, 3,
                MatrixType.TANKER.getBonusesForTier(3)));
        
        register("matrix_assassin_t3", new MatrixItem(
                new Item.Properties(), MatrixType.ASSASSIN, 3,
                MatrixType.ASSASSIN.getBonusesForTier(3)));
        
        // ===== 4级基质 =====
        register("matrix_striker_t4", new MatrixItem(
                new Item.Properties(), MatrixType.STRIKER, 4,
                MatrixType.STRIKER.getBonusesForTier(4)));
        
        register("matrix_guardian_t4", new MatrixItem(
                new Item.Properties(), MatrixType.GUARDIAN, 4,
                MatrixType.GUARDIAN.getBonusesForTier(4)));
        
        register("matrix_mage_t4", new MatrixItem(
                new Item.Properties(), MatrixType.MAGE, 4,
                MatrixType.MAGE.getBonusesForTier(4)));
        
        register("matrix_healer_t4", new MatrixItem(
                new Item.Properties(), MatrixType.HEALER, 4,
                MatrixType.HEALER.getBonusesForTier(4)));
        
        register("matrix_swift_t4", new MatrixItem(
                new Item.Properties(), MatrixType.SWIFT, 4,
                MatrixType.SWIFT.getBonusesForTier(4)));
        
        register("matrix_tanker_t4", new MatrixItem(
                new Item.Properties(), MatrixType.TANKER, 4,
                MatrixType.TANKER.getBonusesForTier(4)));
        
        register("matrix_assassin_t4", new MatrixItem(
                new Item.Properties(), MatrixType.ASSASSIN, 4,
                MatrixType.ASSASSIN.getBonusesForTier(4)));
        
        // ===== 5级基质（传说）=====
        register("matrix_berserker_t5", new MatrixItem(
                new Item.Properties(), MatrixType.BERSERKER, 5,
                MatrixType.BERSERKER.getBonusesForTier(5)));
        
        register("matrix_striker_t5", new MatrixItem(
                new Item.Properties(), MatrixType.STRIKER, 5,
                MatrixType.STRIKER.getBonusesForTier(5)));
        
        register("matrix_mage_t5", new MatrixItem(
                new Item.Properties(), MatrixType.MAGE, 5,
                MatrixType.MAGE.getBonusesForTier(5)));
    }
    
    public void register(String id, MatrixItem matrix) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, id);
        matrices.put(location, matrix);
    }
    
    public MatrixItem get(ResourceLocation id) {
        return matrices.get(id);
    }
    
    public MatrixItem get(String id) {
        return get(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, id));
    }
    
    public Collection<MatrixItem> getAll() {
        return matrices.values();
    }
    
    public Set<ResourceLocation> getAllIds() {
        return matrices.keySet();
    }
    
    /**
     * 获取指定类型的基质
     */
    public List<MatrixItem> getByType(MatrixType type) {
        List<MatrixItem> result = new ArrayList<>();
        for (MatrixItem matrix : matrices.values()) {
            if (matrix.getMatrixType() == type) {
                result.add(matrix);
            }
        }
        return result;
    }
    
    /**
     * 获取指定等级的基质
     */
    public List<MatrixItem> getByTier(int tier) {
        List<MatrixItem> result = new ArrayList<>();
        for (MatrixItem matrix : matrices.values()) {
            if (matrix.getTier() == tier) {
                result.add(matrix);
            }
        }
        return result;
    }
}
