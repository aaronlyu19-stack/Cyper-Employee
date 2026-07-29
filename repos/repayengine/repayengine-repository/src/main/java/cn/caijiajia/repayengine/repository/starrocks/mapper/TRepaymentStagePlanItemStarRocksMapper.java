package cn.caijiajia.repayengine.repository.starrocks.mapper;

import cn.caijiajia.repayengine.repository.cold.mapper.TRepaymentStagePlanItemColdMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * REQ-34526 RE大表治理：还款计划项 StarRocks 只读 Mapper。
 */
@Mapper
public interface TRepaymentStagePlanItemStarRocksMapper extends TRepaymentStagePlanItemColdMapper {
}
