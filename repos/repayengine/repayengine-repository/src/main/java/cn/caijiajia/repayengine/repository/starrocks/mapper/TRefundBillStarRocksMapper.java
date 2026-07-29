package cn.caijiajia.repayengine.repository.starrocks.mapper;

import cn.caijiajia.repayengine.repository.cold.mapper.TRefundBillColdMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * REQ-34526 RE大表治理：提前结清返现单 StarRocks 只读 Mapper。
 */
@Mapper
public interface TRefundBillStarRocksMapper extends TRefundBillColdMapper {
}
