package cn.caijiajia.repayengine.service.query.mapper;

import cn.caijiajia.repayengine.common.vo.RebateBillVo;
import cn.caijiajia.repayengine.repository.dto.TRebateBill;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * REQ-34526 RE大表治理：优惠券返现单归档数据 DTO → Vo 映射器。
 *
 * <p>所有字段均同名，由 MapStruct 自动复制，无需后置处理。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@Mapper
public interface RebateBillQueryMapper {

    RebateBillQueryMapper INSTANCE = Mappers.getMapper(RebateBillQueryMapper.class);

    /**
     * 单条 TRebateBill → RebateBillVo。
     *
     * @param source 优惠券返现单 DTO
     * @return 优惠券返现单视图对象
     */
    RebateBillVo toVo(TRebateBill source);
}