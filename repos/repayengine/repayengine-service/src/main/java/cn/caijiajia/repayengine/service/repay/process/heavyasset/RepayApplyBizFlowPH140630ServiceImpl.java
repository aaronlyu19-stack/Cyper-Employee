package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.strategy.RepayStrategyOutputBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 聚合还款单元数据
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140630)
public class RepayApplyBizFlowPH140630ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IRepayCommonTrialService repayCommonTrialService;

    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140630;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        // 原还款单信息
        BaseRepaymentBill baseRepaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBaseBillNo(), repayApplyBo.getRepaymentBillList());
        // 还款模式策略出参
        List<RepayStrategyOutputBo> repaymentStrategyRespBoList = baseRepaymentBill.getStrategyRespBoList();
        if (CollectionUtils.size(repaymentStrategyRespBoList) <= 1) {
            baseRepaymentBill.setRepayStrategyFinished(Boolean.TRUE);
            baseRepaymentBill.setRepayBySeq(Boolean.FALSE);
            return createSuccessProcessResult();
        }

        BaseRepaymentBill baseRepaymentBillDCR = JSON.parseObject(JSON.toJSONString(baseRepaymentBill, SerializerFeature.DisableCircularReferenceDetect), BaseRepaymentBill.class);
        List<BaseRepaymentBill> repaymentBillSplitList = Lists.newArrayList();
        // 根据还款模式策略出参重新拆还款单
        repaymentStrategyRespBoList.forEach(item ->
                {
                    String repaymentBillBaseNo = baseRepaymentBillDCR.getRepaymentBillBaseNo();
                    RepayTrialBill repayTrialBill = repayCommonTrialService.safetyGetOneByTrialBillNo(repaymentBillBaseNo);
                    BaseRepaymentBill baseRepaymentBillSplit = createNewRepaymentBill(item, baseRepaymentBillDCR, repayTrialBill);
                    repaymentBillSplitList.add(baseRepaymentBillSplit);
                }
        );

        // 校验新生成的还款单元数据总金额和原还款单元数据总金额是否一致
        checkAmount(repaymentBillSplitList, baseRepaymentBillDCR);

        // 刷新上下文中当前还款单数据
        refreshRepayApplyBoCurrentRepaymentBillInfo(repayApplyBo, repaymentBillSplitList);
        return createSuccessProcessResult();
    }

    private void refreshRepayApplyBoCurrentRepaymentBillInfo(RepayApplyBo repayApplyBo, List<BaseRepaymentBill> repaymentBillSplitList) {
        // 从上线中移除原还款单数据
        repayApplyBo.getRepaymentBillList().removeIf(item -> item.getRepaymentBillNo().equals(repaymentBillSplitList.get(0).getRepaymentBillBaseNo()));
        // 上下文中添加新生成的还款单数据
        repayApplyBo.getRepaymentBillList().addAll(repaymentBillSplitList);
    }

    private BaseRepaymentBill createNewRepaymentBill(RepayStrategyOutputBo repayStrategyOutputBo, BaseRepaymentBill baseRepaymentBill, RepayTrialBill repayTrialBill) {
        // 原始还款单号
        String repaymentBillNo = baseRepaymentBill.getRepaymentBillNo();
        // 还款序号
        Integer repaySeqNo = repayStrategyOutputBo.getRepaySeqNo();

        BaseRepaymentBill baseRepaymentBillSplit = BaseRepaymentBill.builder()
                .repaymentBillNo(String.join(Constant.REPAYMENT_BILL_NO_MIDDLE_LINE_SPLIT_CHAR, repaymentBillNo, String.valueOf(repaySeqNo)))
                .repaymentBillSeqNo(repaySeqNo)
                .repaymentBillBaseNo(repaymentBillNo)
                .repayStrategyFinished(Boolean.TRUE)
                .repayBySeq(Boolean.TRUE)
                .build();

        // 原还款单中订单信息
        StageOrderItem stageOrderItem = baseRepaymentBill.getStageOrderItemList().get(0);
        // 原还款单分期信息 + 还款模式重新拆还款单后当前还款单对应分期信息 = 当前还款单对应分期信息
        List<StagePlanItem> stagePlanItemListSplit = stageOrderItem.getStagePlanItemList().stream()
                .filter(stagePlanItem -> repayStrategyOutputBo.getPlanNoList().contains(stagePlanItem.getStagePlanNo()))
                .collect(Collectors.toList());
        StageOrderItem stageOrderItemSplit = new StageOrderItem();
        BeanUtils.copyProperties(stageOrderItem, stageOrderItemSplit);
        stageOrderItemSplit.setStagePlanItemList(stagePlanItemListSplit);
        baseRepaymentBillSplit.setStageOrderItemList(Arrays.asList(stageOrderItemSplit));

        // 当前还款单总金额
        int amountSum = stagePlanItemListSplit.stream()
                .filter(stagePlanItem -> stagePlanItem.getAmount() != null)
                .map(StagePlanItem::getAmount)
                .mapToInt(Integer::intValue)
                .sum();
        baseRepaymentBillSplit.setRepayAmount(amountSum);

        baseRepaymentBillSplit.setRepayStatus(RepayStatus.INIT);

        baseRepaymentBillSplit.setAssetBank(baseRepaymentBill.getAssetBank());
        baseRepaymentBillSplit.setAssetId(baseRepaymentBill.getAssetId());
        baseRepaymentBillSplit.setRepaymentBillType(baseRepaymentBill.getRepaymentBillType());
        baseRepaymentBillSplit.setRepayApplyNo(baseRepaymentBill.getRepayApplyNo());
        baseRepaymentBillSplit.setUid(baseRepaymentBill.getUid());
        baseRepaymentBillSplit.setRepayType(baseRepaymentBill.getRepayType());

        List<String> stagePlanNoList = stagePlanItemListSplit.stream().map(StagePlanItem::getStagePlanNo).collect(Collectors.toList());
        List<RepayTrialV3Resp.StageOrderRepayComponent> stageOrderRepayComponentList = repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList();
        List<RepayTrialV3Resp.StagePlanRepayComponent> repaymentTrialPlanRepayComponentList = stageOrderRepayComponentList.stream()
                .map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .filter(stagePlanItem -> stagePlanNoList.contains(stagePlanItem.getStagePlanNo()))
                .collect(Collectors.toList());
        baseRepaymentBillSplit.setDeductBillExtInfo(baseRepaymentBill.fetchExtInfo());
        baseRepaymentBillSplit.fetchExtInfo().setEarlySettle(EarlySettleTypeEnum.ALL_EARLY_SETTLE == stageOrderRepayComponentList.get(0).getEarlySettleType());
        baseRepaymentBillSplit.fetchExtInfo().setFeeAmount(calAmt(repaymentTrialPlanRepayComponentList, ComponentsEnum.FEE));
        baseRepaymentBillSplit.fetchExtInfo().setEarlySettleFee(calAmt(repaymentTrialPlanRepayComponentList, ComponentsEnum.EARLY_SETTLE_FEE));


        return baseRepaymentBillSplit;
    }

    private void checkAmount(List<BaseRepaymentBill> repaymentBillSplitList, BaseRepaymentBill baseRepaymentBill) {
        int newAllRepayAmount = repaymentBillSplitList.stream()
                .mapToInt(BaseRepaymentBill::getRepayAmount)
                .sum();
        int oldAllRepayAmount = baseRepaymentBill.getRepayAmount();
        if (newAllRepayAmount != oldAllRepayAmount) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_BILL_AMOUNT_ERROR);
        }
    }

    private Integer calAmt(List<RepayTrialV3Resp.StagePlanRepayComponent> repaymentTrialPlanRepayComponentList, ComponentsEnum componentsEnum) {
        if (CollectionUtils.isEmpty(repaymentTrialPlanRepayComponentList)) {
            return null;
        }
        List<RepayComponentInfo> repayComponentInfoList = repaymentTrialPlanRepayComponentList.stream().map(RepayTrialV3Resp.StagePlanRepayComponent::getRepayComponentInfoList).flatMap(Collection::stream).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repayComponentInfoList)) {
            return null;
        }
        return repayComponentInfoList.stream().filter(item -> item.getComponentsEnum() == componentsEnum).mapToInt(RepayComponentInfo::getRepayAmount).sum();
    }
}
