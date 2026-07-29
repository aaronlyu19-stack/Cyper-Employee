package cn.caijiajia.repayengine.repository.starrocks.mapper;

import cn.caijiajia.repayengine.repository.cold.mapper.TRepayApplyColdMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * REQ-34526 RE大表治理：还款申请记录 StarRocks 只读 Mapper。
 *
 * StarRocks 视图与 MySQL 冷库表结构同构，查询 SQL 复用冷库 mapper 定义，
 * 但通过独立数据源执行。
 */
@Mapper
public interface TRepayApplyStarRocksMapper extends TRepayApplyColdMapper {
}
