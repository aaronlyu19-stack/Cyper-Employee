package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepaymentBillType;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.common.EarlySettleFeeRuleService;
import cn.caijiajia.repayengine.service.common.FundFeeLimitService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030800ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private EarlySettleFeeRuleService earlySettleFeeRuleService;

    @Autowired
    private FundFeeLimitService fundFeeLimitService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030800;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        ByAmountRepaymentBill repaymentBill = ByAmountRepaymentBill.create();
        repaymentBill.setSplitAmount(0);
        repaymentBill.setUnSplitAmount(repayContext.getBo().getRepayAmount());
        repaymentBill.setRepayAmount(repayContext.getBo().getRepayAmount());
        repaymentBill.setUnDeductAmount(repayContext.getBo().getRepayAmount());
        repaymentBill.setRepaymentBillNo(UUID.randomUUID().toString());
        repaymentBill.setRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        repaymentBill.setUid(repayContext.getUid());
        repaymentBill.setRepayStatus(RepayStatus.INIT);
        repaymentBill.setRepayType(RepayCategory.BILL);
        repaymentBill.setRepaymentBillType(RepaymentBillType.NORMAL);
        List<RepaymentStagePlanItem> repaymentStagePlanItemList = repayContext.getBo().getStagePlanItemList()
                .stream()
                .map(stagePlanItem -> buildRepaymentStagePlanItem(stagePlanItem))
                .collect(Collectors.toList());


        repaymentBill.setStagePlanItemList(repaymentStagePlanItemList);

        List<String> orderNoList = repayContext.getBo().getStagePlanItemList().stream().map(StagePlanItem::getStageOrderNo).collect(Collectors.toList());

        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailByConditions(repayContext.getUid(), null, orderNoList,
                Lists.newArrayList(StageOrderStatus.THIRD_PAYING.name(), StageOrderStatus.LENDING.name(), StageOrderStatus.EXCEED.name()));

        // 获取资金配置中心提前结清规则
        String earlySettleFeeRule = getEarlySettleFeeRule(stageOrderWrapperList);
        if (StringUtils.isNotBlank(earlySettleFeeRule)) {
            repaymentBill.fetchExtInfo().setEarlySettleFeeRule(earlySettleFeeRule);
        }

        // 获取资金配置中心费率挡板配置
        String fundFeeLimit = setFundFeeLimitForStageOrder(stageOrderWrapperList);
        if (StringUtils.isNotBlank(fundFeeLimit)) {
            repaymentBill.fetchExtInfo().setFundFeeLimit(fundFeeLimit);
        }

        repayContext.getBo().setRepaymentBillList(Lists.newArrayList(repaymentBill));
        return createSuccessProcessResult();
    }

    private RepaymentStagePlanItem buildRepaymentStagePlanItem(StagePlanItem stagePlanItem) {
        return RepaymentStagePlanItem.builder()
                .stageOrderNo(stagePlanItem.getStageOrderNo())
                .stagePlanNo(stagePlanItem.getStagePlanNo())
                .stageNo(stagePlanItem.getStageNo())
                .amount(stagePlanItem.getAmount())
                .build();
    }

    private String getEarlySettleFeeRule(List<StageOrderWrapper> stageOrderWrapperList) {

        Map<String, String> earlySettleFeeRuleMap = new HashMap<>();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            earlySettleFeeRuleService.refreshEarlySettleFeeConfig4StageOrder(stageOrderWrapper);
            if (StringUtils.isNotBlank(stageOrderWrapper.getEarlySettleFeeRule())) {
                earlySettleFeeRuleMap.put(stageOrderWrapper.getOrderNo(), stageOrderWrapper.getEarlySettleFeeRule());
            }
        });

        if (earlySettleFeeRuleMap.isEmpty()) {
            return null;
        }
        return JSONObject.toJSONString(earlySettleFeeRuleMap);
    }


    private String setFundFeeLimitForStageOrder(List<StageOrderWrapper> orderWrappers) {
        Map<String, BigDecimal> fundFeeLimitMap = new HashMap<>();
        orderWrappers.forEach(stageOrderWrapper -> {
            fundFeeLimitService.refreshFundFeeLimit4StageOrder(stageOrderWrapper);
            fundFeeLimitMap.put(stageOrderWrapper.getOrderNo(), stageOrderWrapper.getFundFeeLimit());
        });

        if (fundFeeLimitMap.isEmpty()) {
            return null;
        }
        return JSONObject.toJSONString(fundFeeLimitMap);
    }


}
