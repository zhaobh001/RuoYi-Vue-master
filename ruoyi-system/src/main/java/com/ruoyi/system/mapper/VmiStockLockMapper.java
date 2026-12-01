package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.VmiStockLock;

/**
 * VMI 库存锁定/解锁自动流水 Mapper（append-only，仅同步事务内批量写入）
 *
 * @author ruoyi
 */
public interface VmiStockLockMapper
{
    /** 一次性取 size 个序列值，供批量插入预先分配主键 */
    public List<Long> selectNextIds(@Param("size") int size);

    /** 用一条 INSERT ALL 批量写入流水（调用前需已为每条记录分配 id） */
    public int insertAll(@Param("list") List<VmiStockLock> list);
}
