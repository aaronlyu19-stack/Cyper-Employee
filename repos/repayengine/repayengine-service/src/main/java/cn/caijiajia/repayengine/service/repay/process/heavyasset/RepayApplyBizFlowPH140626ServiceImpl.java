package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.strategy.RepayStrategyInputPlanBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 还款模式策略入参构建
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140626)
public class RepayApplyBizFlowPH140626ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140626;
    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayApplyContext = (RepayApplyContext) processContext.getRequestParam();

        // 还款模式策略入参
        Map<String, Object> repaymentModeStrategyInput = buildRepaymentModeStrategyInput(repayApplyContext);
        processContext.addFacts(repaymentModeStrategyInput);
    }

    /**
     * 构建还款模式策略入参
     *
     * @param repayApplyContext
     * @return
     */
    private Map<String, Object> buildRepaymentModeStrategyInput(RepayApplyContext repayApplyContext) {
        Map<String, Object> routeFacts = Maps.newHashMap();

        routeFacts.put(RouteFactConstants.UID, repayApplyContext.getUid());

        RepayApplyBo repayApplyBo = repayApplyContext.getBo();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBaseBillNo(), repayApplyBo.getRepaymentBillList());
        routeFacts.put(RouteFactConstants.ASSET_BANK, repaymentBill.getAssetBank().name());
        routeFacts.put(RouteFactConstants.ASSET_ID, repaymentBill.getAssetId());
        // 还款方式
        routeFacts.put(RouteFactConstants.STRATEGY_PARAM_REPAY_WAY, repayApplyBo.getRepayWay().name());
        // 支付工具
        routeFacts.put(RouteFactConstants.STRATEGY_PARAM_PAY_TYPE, repayApplyContext.getReq().getPayToolList().get(0).getPayType().name());
        //扣款方式
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_WAY, fundConfig.getDeductWay(repaymentBill.getAssetBank().name() + Constant.MIDDLE_LINE_SPLIT_CHAR + repaymentBill.getAssetId()));

        // 订单号
        List<StageOrderItem> stageOrderItemList = repaymentBill.getStageOrderItemList();
        if (CollectionUtils.isEmpty(stageOrderItemList)
                || stageOrderItemList.size() > 1) {
            // 订单号信息有误
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_LIGHT_ASSET_ORDER_ERROR, "还款模式策略入参构建异常");
        }
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_ORDER_NO, stageOrderItemList.get(0).getStageOrderNo());
        // 分期信息
        List<StagePlanItem> stagePlanItemList = stageOrderItemList.get(0).getStagePlanItemList();
        routeFacts.put(RouteFactConstants.STRATEGY_PARAM_PLAN_LIST, buildPlanInfoList(stagePlanItemList));

        return routeFacts;
    }

    /**
     * 构建还款模式策略入参，分期信息列表
     *
     * @param stagePlanItemList
     * @return
     */
    private List<RepayStrategyInputPlanBo> buildPlanInfoList(List<StagePlanItem> stagePlanItemList) {
        // 资金订单结清状态
        return stagePlanItemList.stream()
                .map(item ->
                        RepayStrategyInputPlanBo.builder()
                                .planNo(item.getStagePlanNo())
                                .repayScene(item.getRepayScene())
                                .fundPayOff(item.getFundPayOff())
                                .build()
                ).collect(Collectors.toList());
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }


}
