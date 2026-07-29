package cn.caijiajia.repayengine.repository.starrocks.mapper;

import cn.caijiajia.repayengine.repository.cold.mapper.TRepayApplyStagePlanItemColdMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * REQ-34526 RE大表治理：还款申请分期计划项 StarRocks 只读 Mapper。
 */
@Mapper
public interface TRepayApplyStagePlanItemStarRocksMapper extends TRepayApplyStagePlanItemColdMapper {
}
