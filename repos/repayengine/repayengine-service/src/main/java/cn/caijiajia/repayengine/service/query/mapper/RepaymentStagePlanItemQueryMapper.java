package cn.caijiajia.repayengine.service.query.mapper;

import cn.caijiajia.repayengine.common.vo.RepaymentStagePlanItemArchiveVo;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * REQ-34526 RE大表治理：还款分期计划项归档数据 DTO → Vo 映射器。
 *
 * <p>所有字段均同名，由 MapStruct 自动复制。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@Mapper
public interface RepaymentStagePlanItemQueryMapper {

    RepaymentStagePlanItemQueryMapper INSTANCE = Mappers.getMapper(RepaymentStagePlanItemQueryMapper.class);

    /**
     * 单条 TRepaymentStagePlanItem → StagePlanItemArchiveVo。
     */
    RepaymentStagePlanItemArchiveVo toVo(TRepaymentStagePlanItem source);

    /**
     * 批量 TRepaymentStagePlanItem → StagePlanItemArchiveVo 列表。
     */
    List<RepaymentStagePlanItemArchiveVo> toVoList(List<TRepaymentStagePlanItem> source);
}