package cn.caijiajia.repayengine.service.query.mapper;

import cn.caijiajia.repayengine.common.vo.RepayApplyStagePlanItemVo;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * REQ-34526 RE大表治理：分期计划项归档数据 DTO → Vo 映射器。
 *
 * <p>所有字段均同名，由 MapStruct 自动复制，无需后置处理。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Mapper
public interface RepayApplyStagePlanItemQueryMapper {

    RepayApplyStagePlanItemQueryMapper INSTANCE = Mappers.getMapper(RepayApplyStagePlanItemQueryMapper.class);

    RepayApplyStagePlanItemVo toVo(TRepayApplyStagePlanItem source);

    List<RepayApplyStagePlanItemVo> toVoList(List<TRepayApplyStagePlanItem> source);
}