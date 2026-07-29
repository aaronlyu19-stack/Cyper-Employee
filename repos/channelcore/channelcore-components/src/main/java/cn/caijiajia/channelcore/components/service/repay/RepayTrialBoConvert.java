package cn.caijiajia.channelcore.components.service.repay;

import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayStagePlanInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayTrialOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayTrialStagePlanInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.req.RepayOrderInfo;
import cn.caijiajia.channelcore.req.RepayStagePlanInfo;
import cn.caijiajia.channelcore.req.RepayTrialRequest;
import cn.caijiajia.channelcore.resp.RepayTrialOrderInfo;
import cn.caijiajia.channelcore.resp.RepayTrialResponse;
import cn.caijiajia.channelcore.resp.RepayTrialStagePlanInfo;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * 还款试算操作 bo vo 转换相关服务
 */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class RepayTrialBoConvert {

    @Mapping(target = "repayOrderInfoBoList", source = "repayOrderInfoList")
    public abstract RepayTrialBo req2RepayTrialBo(RepayTrialRequest repayTrialRequest);

    @Mapping(target = "repayStagePlanInfoBoList", source = "repayStagePlanInfoList")
    public abstract RepayOrderInfoBo req2RepayOrderInfoBo(RepayOrderInfo repayOrderInfo);

    public abstract RepayStagePlanInfoBo req2RepayStagePlanInfoBo(RepayStagePlanInfo repayStagePlanInfo);

    @Mapping(target = "repayStageOrderList", source = "repayTrialOrderInfoBoList")
    public abstract RepayTrialResponse resp2RepayTrialResponse(RepayTrialBo repayTrialBo);

    @Mapping(target = "repayAmount", source = "orderRepayAmount")
    @Mapping(target = "repayPrinciple", source = "repayPrincipal")
    @Mapping(target = "repayTrialStagePlanInfoList", source = "repayTrialStagePlanInfoBoList")
    public abstract RepayTrialOrderInfo resp2RepayTrialResponse(RepayTrialOrderInfoBo repayTrialOrderInfoBo);

    @Mapping(target = "repayAmount", source = "planRepayAmount")
    @Mapping(target = "repayPrinciple", source = "repayPrincipal")
    @Mapping(target = "principle", source = "scheduledPrincipal")
    @Mapping(target = "interest", source = "scheduledInterest")
    public abstract RepayTrialStagePlanInfo resp2RepayTrialResponse(RepayTrialStagePlanInfoBo repayTrialStagePlanInfoBo);

    @Mapping(target = "repayTotalAmount", ignore = true)
    @Mapping(target = "repayTrialOrderInfoBoList", ignore = true)
    public abstract RepayTrialBo bo2RepayTrialBo(RepayApplyBo repayApplyBo);

}