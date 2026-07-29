package cn.caijiajia.repayengine.repository.starrocks.mapper;

import cn.caijiajia.repayengine.repository.cold.mapper.TDeductBillColdMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * REQ-34526 RE大表治理：扣款单 StarRocks 只读 Mapper。
 */
@Mapper
public interface TDeductBillStarRocksMapper extends TDeductBillColdMapper {
}
