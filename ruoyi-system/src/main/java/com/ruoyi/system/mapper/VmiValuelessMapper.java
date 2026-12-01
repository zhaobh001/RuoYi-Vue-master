package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.VmiValueless;

/**
 * 无价值物料同步表 Mapper
 *
 * @author ruoyi
 */
public interface VmiValuelessMapper
{
    /** 按主键查询 */
    public VmiValueless selectVmiValuelessById(Long id);

    /** 条件查询列表 */
    public List<VmiValueless> selectVmiValuelessList(VmiValueless filter);

    /** 新增 */
    public int insertVmiValueless(VmiValueless record);

    /** 一次性取 size 个序列值，供批量插入预先分配主键 */
    public List<Long> selectNextIds(@Param("size") int size);

    /** 用一条 INSERT ALL 批量写入快照（调用前需已为每条记录分配 id） */
    public int insertAll(@Param("list") List<VmiValueless> list);

    /** 按主键更新 */
    public int updateVmiValueless(VmiValueless record);

    /** 按业务唯一键查询是否已存在（返回主键，不存在返回 null） */
    public Long selectIdByUk(VmiValueless record);

    /** 删除指定同步批次之外的全部记录（全量覆盖前清理，可选策略） */
    public int deleteByBatchNot(String syncBatch);

    /** 删除单个批次 */
    public int deleteByBatch(String syncBatch);

    /** 清空快照表（全量覆盖前，事务内调用） */
    public int deleteAll();
}
