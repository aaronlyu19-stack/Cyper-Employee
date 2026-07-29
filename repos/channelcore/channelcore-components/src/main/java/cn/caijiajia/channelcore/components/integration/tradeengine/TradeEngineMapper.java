package cn.caijiajia.channelcore.components.integration.tradeengine;

import cn.caijiajia.channelcore.components.domain.lend.LendTrialBo;
import cn.caijiajia.channelcore.vo.SubStageOrderInfo;
import cn.caijiajia.channelcore.vo.TrialStageOrderVO;
import cn.caijiajia.channelcore.vo.TrialStagePlanVO;
import cn.caijiajia.channelcore.vo.TrialSubOrderVO;
import cn.caijiajia.loancore.common.bean.JointSubLoanTrial;
import cn.caijiajia.loancore.common.resp.JointSubTermTrial;
import cn.caijiajia.loancore.common.resp.TermTrial;
import cn.caijiajia.tradengine.lend.common.req.LendSchemeTrialReq;
import cn.caijiajia.tradengine.lend.common.resp.LendSchemeTrialResp;
import cn.caijiajia.tradengine.lend.common.resp.bo.SubLoanTrialBo;
import cn.caijiajia.tradengine.lend.common.resp.bo.SubTermTrialBo;
import cn.caijiajia.tradengine.lend.common.resp.bo.TermTrialBo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TradeEngineMapper {
    TradeEngineMapper INSTANCE = Mappers.getMapper(TradeEngineMapper.class);

    @Mapping(source = "reqSerial", target = "bizSerial")
    LendSchemeTrialReq convert(LendTrialBo lendTrialBo);

    @Mapping(source = "totalAmt", target = "amount")
    @Mapping(source = "totalPrincipal", target = "principle")
    @Mapping(source = "totalInterest", target = "interest")
    @Mapping(source = "totalGuaranteeFee", target = "warrantyFee")
    TrialStageOrderVO convertTrialStageOrderVO(LendSchemeTrialResp trialResp);

    @Mapping(source = "termNo", target = "stageNo")
    @Mapping(source = "repaymentDate", target = "repaymentDate")
    @Mapping(source = "totalAmount", target = "amount")
    @Mapping(source = "principal", target = "principle")
    @Mapping(source = "guaranteeFee", target = "warrantyFee")
    @Mapping(source = "couponGuaranteeFee", target = "couponWarrantyFee")
    @Mapping(source = "adjustPrincipal", target = "adjustPrinciple")
    @Mapping(source = "adjustGuaranteeFee", target = "adjustWarrantyFee")
    TrialStagePlanVO termTrialBoToTrialStagePlanVO(TermTrialBo termTrial);

    List<TrialStagePlanVO> convertTrialStagePlanVO(List<TermTrialBo> termTrial);

    @Mapping(source = "contributionRatio", target = "contributionRatio")
    @Mapping(source = "backUp", target = "backUp")
    @Mapping(source = "principal", target = "principle")
    SubStageOrderInfo convertTrialSubOrderVO(SubLoanTrialBo loanTrial);

    List<TrialStagePlanVO> convertSubPlan(List<SubTermTrialBo> subTermTrials);

    @Mapping(source = "termNo", target = "stageNo")
    @Mapping(source = "repaymentDate", target = "repaymentDate")
    @Mapping(source = "totalAmount", target = "amount")
    @Mapping(source = "principal", target = "principle")
    @Mapping(source = "guaranteeFee", target = "warrantyFee")
    @Mapping(source = "couponInterest", target = "couponInterest")
    @Mapping(source = "couponGuaranteeFee", target = "couponWarrantyFee")
    @Mapping(source = "adjustPrincipal", target = "adjustPrinciple")
    @Mapping(source = "adjustGuaranteeFee", target = "adjustWarrantyFee")
    TrialStagePlanVO subTermTrialBoToTrialStagePlanVO(SubTermTrialBo subTermTrialBo);
}