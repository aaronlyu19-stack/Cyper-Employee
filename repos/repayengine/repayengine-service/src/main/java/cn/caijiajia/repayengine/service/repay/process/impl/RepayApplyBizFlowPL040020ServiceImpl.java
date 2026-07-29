package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepaymentBillType;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @description: 轻资产生成还款单
 * @author: wuqingwu
 * @create: 2021/07/30 09:54
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPL040020ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL040020;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try{
            List<ByStagePlanRepaymentBill> repaymentBillList = splitByOrder(repayContext);
            List<BaseRepaymentBill> baseRepaymentBillList = Lists.newArrayList();
            baseRepaymentBillList.addAll(repaymentBillList);
            repayContext.getBo().setRepaymentBillList(baseRepaymentBillList);
        }catch (Exception e){
            return createPausedProcessResult(e.getMessage());
        }

        return createSuccessProcessResult();
    }

    /**
     * 根据订单归组stagePlan
     * 生成RepaymentBill
     */
    private List<ByStagePlanRepaymentBill> splitByOrder(RepayApplyContext repayContext) {
        List<ByStagePlanRepaymentBill> repaymentBillList = Lists.newArrayList();
        Map<String, List<StagePlanItem>> stageOrderMap = repayContext.getBo().getStagePlanItemList().stream().collect(Collectors.groupingBy(StagePlanItem :: getStageOrderNo));
        // 根据配置拆分repaymentBill
        stageOrderMap.forEach((stageOrder, innerStagePlanList) -> {
            Map<String, List<StagePlanItem>> stagePlanByOrderMap = Maps.newHashMap();
            stagePlanByOrderMap.put(stageOrder, innerStagePlanList);
            createRepaymentBill(innerStagePlanList.get(0).getAssetBank(), repaymentBillList, stagePlanByOrderMap, repayContext);
        });
        return repaymentBillList;
    }
    /**
     * 创建一个repaymentBill
     */
    private void createRepaymentBill(BankEnum assetBank, List<ByStagePlanRepaymentBill> repaymentBillList,
                                     Map<String, List<StagePlanItem>> stagePlanByOrderMap, RepayApplyContext repayContext) {
        int amountSum = stagePlanByOrderMap.values().stream().flatMap(Collection::stream).map(StagePlanItem::getAmount).mapToInt(Integer::intValue).sum();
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
        stagePlanByOrderMap.values().stream().flatMap((Collection::stream)).collect(Collectors.toList()).forEach(stagePlanItem -> {
            repaymentStagePlanItemList.add(RepaymentStagePlanItem.builder()
                    .stageOrderNo(stagePlanItem.getStageOrderNo())
                    .stagePlanNo(stagePlanItem.getStagePlanNo())
                    .stageNo(stagePlanItem.getStageNo())
                    .amount(stagePlanItem.getAmount()).build());
        });
        byStagePlanRepaymentBill.setStagePlanItemList(repaymentStagePlanItemList);

        // 轻资产拆还款单设置轻资产属性
        byStagePlanRepaymentBill.fetchExtInfo().setLightAsset(Boolean.TRUE);
    }

}
