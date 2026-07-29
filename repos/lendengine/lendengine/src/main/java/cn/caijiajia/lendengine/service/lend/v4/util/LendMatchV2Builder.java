package cn.caijiajia.lendengine.service.lend.v4.util;

import cn.caijiajia.lendengine.bo.LendPlanResp;
import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.bo.LightLendInfo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.ExecutionItemTypeV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRouteUserPlan;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.dto.output.LendMatchV2Output;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Resp;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LeBizTypeTagUtils;
import cn.caijiajia.lendfacade.common.constans.BusinessExecutionEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Future;

/**
 * @author limingliang
 */
@Slf4j
public class LendMatchV2Builder {

    private LendMatchV2Builder() {
    }

    public static void assembleForBusinessExecutionItem(LendRiskBlockOutputForLendMatch lendRiskBlockOutput) {
        List<ExecutionItemV2> list = Lists.newArrayList();
        list.add(buildBusinessExecutionItem(BusinessExecutionEnum.PEOPLE_CREDIT));
        list.add(buildBusinessExecutionItem(BusinessExecutionEnum.OPEN_ACCOUNT));
        list.add(buildBusinessExecutionItem(BusinessExecutionEnum.DYNAMIC_VERIFICATION_CODE));
        list.add(buildBusinessExecutionItem(BusinessExecutionEnum.TRANSACTION_PWD));
        lendRiskBlockOutput.fetchExecutionItemV2List().addAll(list);
    }

    public static void assembleLendMatchV2Resp(LendMatchV2Resp lendMatchV2Resp, LendMatchV2Output output) {
        if (output.getLendRiskBlockOutput() == null) {
            return;
        }
        LendRiskBlockOutputForLendMatch lendRiskBlockOutput = output.getLendRiskBlockOutput();
        LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp = new LendMatchV2Resp.LendRiskBlockRespForLendMatch();
        lendMatchV2Resp.setLendRiskBlockResp(lendRiskBlockResp);

        lendRiskBlockResp.setRiskRespCode(lendRiskBlockOutput.getRiskRespCode());
        lendRiskBlockResp.setRiskBlockType(TradeUtils.nvl(lendRiskBlockOutput.getRiskBlockType(), LendRiskBlockType.PASS).name());
        lendRiskBlockResp.setExecutionItemV2List(lendRiskBlockOutput.getExecutionItemV2List());
        lendRiskBlockResp.setRbDays(lendRiskBlockOutput.getRbDays());
        lendRiskBlockResp.setRbEdDays(lendRiskBlockOutput.getRbEdDays());
        lendRiskBlockResp.setRbDeregulationDate(lendRiskBlockOutput.getRbDeregulationDate());
    }

    public static void assembleLendMatchV2Output(LendMatchV2Output output, CustomerStrategyV4Resp strategyV2Resp, String lendSource, BizTypeCode bizType, Integer availableLimit) {
        output.setMaxLend(strategyV2Resp.getMaxLend());
        output.setMinLend(strategyV2Resp.getMinLend());
        output.setRepayTypeList(strategyV2Resp.getRepayTypeList());
        output.setAvailableMaxLend(availableLimit);
        //todo
        List<RepayTypeBoV3> repayTypeList = output.getRepayTypeList();
        if (CollectionUtils.isNotEmpty(repayTypeList)) {
            for (RepayTypeBoV3 repayTypeBoV3 : repayTypeList) {
                LendMatchV2Builder.processForRepayTypeBoV3(repayTypeBoV3);
            }
            repayTypeList.stream().min(Comparator.comparingInt(o -> TradeUtils.nvl(o.getPriority(), Integer.MAX_VALUE)))
                    .ifPresent(repayTypeBoV3 -> repayTypeBoV3.setDefaultRepay(true));
            // productCd 赋值
            output.getRepayTypeList().forEach(x -> {
                if (StringUtils.isBlank(x.getProductCd()) || LendSourceService.isHbDs(lendSource)) {
                    x.setProductCd(BizTypeToProductCdConverter.calcProductCd(null, bizType, null, x.getRepayTypCode(),
                            LendSourceService.transferToAlias(lendSource)));
                }
            });
        }
    }

    public static void assembleLendMatchV2Output4LightRoute(LendMatchV2Output output, LendRouteV3Resp lendRouteV3Resp, boolean hasLightAccount) {
        if (lendRouteV3Resp.isLightPreLoan()) {
            output.setLendType(LendTypeCode.LIGHT_PRELOAN.name());
        }
        output.setMaxLend(lendRouteV3Resp.getMaxLend());
        output.setMinLend(lendRouteV3Resp.getMinLend());
        LightLendInfo lightLendInfo = new LightLendInfo();
        lightLendInfo.inject(lendRouteV3Resp);
        lightLendInfo.setHasLightAccount(hasLightAccount);
        output.setLightLendInfo(lightLendInfo);
        output.setRespCode(lendRouteV3Resp.getRespCode());
        output.setRespMsg(lendRouteV3Resp.getRespMsg());
    }

    public static RepayTypeBoV3 processForRepayTypeBoV3(RepayTypeBoV3 repayTypeBoV3) {
        repayTypeBoV3.setEnable(true);
        List<StageBoV3> stageBoV3List = repayTypeBoV3.getStageBoV3List();
        if (stageBoV3List.isEmpty()) {
            return repayTypeBoV3;
        }
        for (StageBoV3 stageBoV3 : stageBoV3List) {
            stageBoV3.setEnable(true);
        }
        stageBoV3List.stream().min(Comparator.comparingInt(o -> TradeUtils.nvl(o.getPriority(), Integer.MAX_VALUE)))
                .ifPresent(stageBoV3 -> stageBoV3.setDefaultStage(true));
        return repayTypeBoV3;
    }

    public static CustomerStrategyV4Req buildCustomerStrategyV2Req(LendMatchV2Input lendMatchV2Input, Integer availableLimit, Future<LendPlanResp> lendPlanResp) {
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setBizSerial(lendMatchV2Input.getBizSerial());
        req.setBizType(lendMatchV2Input.getBizType());
        req.setUid(lendMatchV2Input.getUid());
        req.setAvailableLimitSupplier(availableLimit);
        req.setLendType(lendMatchV2Input.getLendType());
        req.setCustomerLimitSupport(lendMatchV2Input.getCustomerLimitSupport());
        req.setBizTypeTagCodeSet(LeBizTypeTagUtils.parseBizTypeTag(lendMatchV2Input.getBizTypeTag()));
        req.setAssetType(lendMatchV2Input.getAssetType().name());
        req.setLendStep(LendengineConstants.LEND_STEP_LEND_MATCH);
        req.setLendPlanRespFuture(lendPlanResp);
        return req;
    }

    public static LendRouteV3Req buildLendRouteV3Req(LendMatchV2Input lendMatchV2Input, LendMatchV2Output output) {
        LendRouteV3Req req = new LendRouteV3Req();
        req.setUid(lendMatchV2Input.getUid());
        req.setBizType(lendMatchV2Input.getBizType().name());
        req.setLendSource(LendSourceService.transferToAlias(lendMatchV2Input.getLendSource()));

        LendRouteUserPlan defaultLendPlan = findDefaultLendPlan(output);
        if (defaultLendPlan == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.DEFAULT_USER_PLAN_BULID_ERROR);
        }
        req.setLendAmount(calcDefaultRouteAmount(output.getMaxLend()));
        req.setStage(defaultLendPlan.getStage());
        req.setRepayType(defaultLendPlan.getRepayType());
        req.setBizSerial(lendMatchV2Input.getBizSerial());
        req.setAssetType(lendMatchV2Input.getAssetType().name());
        req.setLendType(LendTypeCode.LOAN.name());
        req.setBizTypeTag(lendMatchV2Input.getBizTypeTag());
        req.setProductCd(defaultLendPlan.getProductCd());
        return req;
    }

    @VisibleForTesting
    static Integer calcDefaultRouteAmount(Integer amount) {
        if (amount == null) {
            return null;
        }
        int resAmount = amount / 10000 * 10000;
        return resAmount > 0 ? resAmount : amount;
    }

    private static ExecutionItemV2 buildBusinessExecutionItem(BusinessExecutionEnum businessExecutionEnum) {
        ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
        executionItemV2.setCode(businessExecutionEnum.name());
        executionItemV2.setType(ExecutionItemTypeV2.BUSINESS.name());
        return executionItemV2;
    }

    private static LendRouteUserPlan findDefaultLendPlan(LendMatchV2Output output) {
        LendRouteUserPlan defalutUserPlan = new LendRouteUserPlan();
        defalutUserPlan.setAmount(output.getMaxLend());

        RepayTypeBoV3 repayTypeBoV3 = findRepayTypeBoV3(output);
        if (repayTypeBoV3 == null) {
            return null;
        }
        StageBoV3 stageBoV3 = findDefaultStageBoV3(repayTypeBoV3);
        if (stageBoV3 == null) {
            return null;
        }
        defalutUserPlan.setRepayType(repayTypeBoV3.getRepayTypCode());
        defalutUserPlan.setStage(stageBoV3.getStage());
        defalutUserPlan.setProductCd(repayTypeBoV3.getProductCd());
        return defalutUserPlan;
    }

    private static RepayTypeBoV3 findRepayTypeBoV3(LendMatchV2Output output) {
        for (RepayTypeBoV3 repayTypeBoV3 : output.getRepayTypeList()) {
            if (repayTypeBoV3.isDefaultRepay() && repayTypeBoV3.isEnable() && findDefaultStageBoV3(repayTypeBoV3) != null) {
                return repayTypeBoV3;
            }
        }
        LELog.warn(log, null, () -> "「默认借款方案异步执行丘比特路由」 未找到默认且有效的借款方案");
        for (RepayTypeBoV3 repayTypeBoV3 : output.getRepayTypeList()) {
            if (repayTypeBoV3.isEnable() && findDefaultStageBoV3(repayTypeBoV3) != null) {
                return repayTypeBoV3;
            }
        }
        LELog.warn(log, null, () -> "「默认借款方案异步执行丘比特路由」 未找到有效的借款方案");
        return null;
    }

    private static StageBoV3 findDefaultStageBoV3(RepayTypeBoV3 repayTypeBoV3) {
        if (CollectionUtils.isEmpty(repayTypeBoV3.getStageBoV3List())) {
            LELog.warn(log, null, () -> "「默认借款方案异步执行丘比特路由」 借款方案中无可用分期");
            return null;
        }
        for (StageBoV3 stageBoV3 : repayTypeBoV3.getStageBoV3List()) {
            if (stageBoV3.isDefaultStage() && stageBoV3.isEnable()) {
                return stageBoV3;
            }
        }
        LELog.warn(log, null, () -> "「默认借款方案异步执行丘比特路由」 未找到默认且有效的分期");
        for (StageBoV3 stageBoV3 : repayTypeBoV3.getStageBoV3List()) {
            if (stageBoV3.isEnable()) {
                return stageBoV3;
            }
        }
        LELog.warn(log, null, () -> "「默认借款方案异步执行丘比特路由」 未找到有效的分期");
        return null;
    }
}
