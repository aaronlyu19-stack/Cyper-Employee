package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.route.decisionroute.DecisionRouteFactCreator;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.*;
import lombok.experimental.SuperBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;


/**
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayRouteP040026ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_ROUTE_PROCESS_NODE_P040026;
    }

    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Autowired
    private FundConfig fundConfig;

    @Override
    public void destroy() {

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayContext.getBo();
        StagePlanItem stagePlanItem = repayApplyBo.getStagePlanItemList().stream().min(Comparator.comparing(StagePlanItem::getRepaymentDate)).orElseThrow(() -> REExceptionUtils.newServerException(ErrorCode.ERROR));

        Map<String, Object> routeFacts = Maps.newHashMap();
        routeFacts.put(RouteFactConstants.ASSET_BANK, stagePlanItem.getAssetBank().name());
        routeFacts.put(RouteFactConstants.ASSET_ID, stagePlanItem.getAssetId());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, getPayType(repayContext.getBo().getPayToolItemList()));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ALL_AMOUNT_REPAY, !DecisionRouteFactCreator.calcPartRepayByPlanAmount(
                repayApplyBo.getStagePlanItemList(),
                BooleanUtils.isTrue(repayApplyBo.getRepaymentBillList().get(0).fetchExtInfo().getEarlySettle()),
                repayApplyBo.getRepayAmount())
        );
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_COMPONENTS, repayApplyBo.getStagePlanItemList().stream().anyMatch(DecisionRouteFactCreator::calcDownAmountForStagePlan));

        String assetKey = new StringBuffer(stagePlanItem.getAssetBank().name())
                .append(Constant.MIDDLE_LINE_SPLIT_CHAR).append(stagePlanItem.getAssetId()).toString();
        BankStageOrderBo bankStageOrderBo = getBankStageOrderBo(stagePlanItem.getAssetBank().name(), stagePlanItem.getStageOrderNo(), repayContext.getUid());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ASSET_PAY_OFF, getBankStatusByPlan(repayApplyBo.getStagePlanItemList(),bankStageOrderBo.getStagePlans()));//资方结清标记
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_DAYS, fundConfig.getIsOverdueLimit(stagePlanItem.getRepaymentDate(), assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_IN_DARK_TIME, fundConfig.compareNowAndExeDate(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_BUSINESS_TYPE, stagePlanItem.getBusinessType().name());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_ORDER_NO, stagePlanItem.getStageOrderNo());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_REPAY_WAY, repayApplyBo.getRepayWay().name());

        processContext.addFacts(routeFacts);
    }

    private Boolean getBankStatusByPlan(List<StagePlanItem> stagePlanItemList, List<BankStagePlanBo> stagePlans) {
        if(CollectionUtils.isEmpty(stagePlans)){
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND, JSON.toJSONString(stagePlans));
        }
        List<BankStagePlanBo> repayStagePlans = stagePlans.stream().filter(
                t -> stagePlanItemList.stream().anyMatch(t2 -> t2.getStageNo() == t.getStageNo())
        ).collect(Collectors.toList());
        if(repayStagePlans.stream().anyMatch(item -> StagePlanStatusEnum.PAY_OFF.name().equals(item.getFundStatus()))){
            return true;
        }
        return false;
    }

    private String getPayType(List<PayToolItem> payToolItemList) {
        if (payToolItemList.size() != 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAY_TOOL_ERROR, JSON.toJSONString(payToolItemList));
        }
        return payToolItemList.get(0).getPayType().name();
    }

    private BankStageOrderBo getBankStageOrderBo(String bankName, String orderNo, String uid) {
        GetStageOrderReq getStageOrderReq = GetStageOrderReq.builder()
                .orderNo(orderNo)
                .bank(bankName)
                .uid(uid)
                .build();
        BankStageOrderBo stageOrder = bankGateWayClient.getStageOrder(getStageOrderReq);
        if(Objects.isNull(stageOrder)){
            throw REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
        return stageOrder;
    }



    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
