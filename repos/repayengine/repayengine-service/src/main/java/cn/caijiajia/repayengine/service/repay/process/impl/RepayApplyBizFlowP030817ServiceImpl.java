package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 重资产生成还款单
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030817ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepayEngineFunctions functions;


    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030817;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try{
            List<StagePlanItem> stagePlanItems = repayContext.getBo().getStagePlanItemList();
            List<StagePlanItem> stagePlanItemList = JSONArray.parseArray(JSON.toJSONString(stagePlanItems), StagePlanItem.class);
            Map<BankEnum, List<StagePlanItem>> stagePlanItemByBank = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getAssetBank));
            List<ByStagePlanRepaymentBill> repaymentBillList = splitByBankOrOrder(stagePlanItemByBank, repayContext);
            List<BaseRepaymentBill> baseRepaymentBillList = Lists.newArrayList();
            baseRepaymentBillList.addAll(repaymentBillList);
            repayContext.getBo().setRepaymentBillList(baseRepaymentBillList);
        }catch (Exception e){
            return createErrorProcessResult(e.getMessage());
        }

        return createSuccessProcessResult();
    }

    private boolean simpleWeChatPay(List<PayToolItem> payToolList) {
        if (CollectionUtils.size(payToolList) == 1) {
            return payToolList.get(0).getPayType() == PayType.WECHAT_PAY;
        }
        return false;
    }

    private boolean simpleAoOfflinePay(List<PayToolItem> payToolList) {
        if (CollectionUtils.size(payToolList) == 1) {
            return payToolList.get(0).getPayType() == PayType.AO_OFFLINE_PAY;
        }
        return false;
    }

    private List<ByStagePlanRepaymentBill> createSingleByStagePlanRepaymentBill(Map<BankEnum, List<StagePlanItem>> stagePlanListByBank, List<ByStagePlanRepaymentBill> repaymentBillList, RepayApplyContext repayContext) {
        List<StagePlanItem> stagePlanRespList = stagePlanListByBank.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        BankEnum assetBank = BankEnum.SELF;
        if (MapUtils.size(stagePlanListByBank) == 1) {
            for (BankEnum bank : stagePlanListByBank.keySet()) {
                assetBank = bank;
            }
        }
        Map<String, List<StagePlanItem>> stageOrderMap = stagePlanRespList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        createRepaymentBill(assetBank, repaymentBillList, stageOrderMap, repayContext);
        return repaymentBillList;
    }

    /**
     * 根据assetBank或订单归组stagePlan
     * 生成RepaymentBill
     */
    private List<ByStagePlanRepaymentBill> splitByBankOrOrder(Map<BankEnum, List<StagePlanItem>> stagePlanListByBank, RepayApplyContext repayContext) {
        List<ByStagePlanRepaymentBill> repaymentBillList = Lists.newArrayList();

        // 打包还款(仅支持微信和者线下还款)
        if (simpleWeChatPay(repayContext.getBo().getPayToolItemList())||simpleAoOfflinePay(repayContext.getBo().getPayToolItemList())) {
            return createSingleByStagePlanRepaymentBill(stagePlanListByBank, repaymentBillList, repayContext);
        }
        stagePlanListByBank.forEach((assetBank, stagePlanItemList) -> {
            Map<String, List<StagePlanItem>> stageOrderMap = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem :: getStageOrderNo));
            // 根据配置拆分repaymentBill
            List<String> splitOrdersBanks = configs.getSplitOrdersBanks();
            if (splitOrdersBanks.contains(assetBank.name())) {
                // 每个订单单独还款
                createRepaymentBillList(assetBank, repaymentBillList, stageOrderMap, repayContext);
            } else {
                // 单资方合并所有分期还款
                createRepaymentBill(assetBank, repaymentBillList, stageOrderMap, repayContext);
            }
        });
        return repaymentBillList;
    }

    /**
     * 按资方分别创建repaymentBill
     */
    private void createRepaymentBillList(BankEnum
                                                 assetBank, List<ByStagePlanRepaymentBill> repaymentBillList, Map<String, List<StagePlanItem>> stageOrderMap, RepayApplyContext repayContext) {
        stageOrderMap.forEach((stageOrder, innerStagePlanList) -> {
            Map<String, List<StagePlanItem>> stagePlanByOrderMap = Maps.newHashMap();
            stagePlanByOrderMap.put(stageOrder, innerStagePlanList);
            createRepaymentBill(assetBank, repaymentBillList, stagePlanByOrderMap, repayContext);
        });
    }

    /**
     * 创建一个repaymentBill
     */
    private void createRepaymentBill(BankEnum
                                             assetBank, List<ByStagePlanRepaymentBill> repaymentBillList, Map<String, List<StagePlanItem>> stagePlanByOrderMap, RepayApplyContext repayContext) {
        int amountSum = stagePlanByOrderMap.values().stream().flatMap(Collection::stream).map(StagePlanItem::getAmount).mapToInt(Integer::intValue).sum();
        if (amountSum <= 0) {
            log.warn(JSON.toJSONString(LogPayLoad.of(ErrorCode.REPAYMENT_BILL_AMOUNT_ERROR.getMsg(), stagePlanByOrderMap)));
            throw REExceptionUtils.newClientException(ErrorCode.REPAYMENT_BILL_AMOUNT_ERROR);
        }
        ByStagePlanRepaymentBill byStagePlanRepaymentBill = ByStagePlanRepaymentBill.create(repaymentBillList);
        byStagePlanRepaymentBill.setStageOrderItemMap(stagePlanByOrderMap);
        byStagePlanRepaymentBill.setAssetBank(assetBank);
        byStagePlanRepaymentBill.setRepayAmount(amountSum);
        byStagePlanRepaymentBill.setUnDeductAmount(amountSum);
        byStagePlanRepaymentBill.setRepaymentBillType(RepaymentBillType.NORMAL);
        byStagePlanRepaymentBill.setSplitAmount(0);
        byStagePlanRepaymentBill.setRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        byStagePlanRepaymentBill.setUid(repayContext.getUid());
        byStagePlanRepaymentBill.setRepayStatus(RepayStatus.INIT);
        byStagePlanRepaymentBill.setRepayType(RepayCategory.STAGE);
        byStagePlanRepaymentBill.setRepaymentBillNo(UUID.randomUUID().toString());

        List<RepaymentStagePlanItem> repaymentStagePlanItemList = Lists.newArrayList();
        repayContext.getBo().getStagePlanItemList().forEach(stagePlanItem -> {
            repaymentStagePlanItemList.add(RepaymentStagePlanItem.builder()
                    .stageOrderNo(stagePlanItem.getStageOrderNo())
                    .stagePlanNo(stagePlanItem.getStagePlanNo())
                    .stageNo(stagePlanItem.getStageNo())
                    .amount(stagePlanItem.getAmount()).build());
        });
        byStagePlanRepaymentBill.setStagePlanItemList(repaymentStagePlanItemList);

    }

}
