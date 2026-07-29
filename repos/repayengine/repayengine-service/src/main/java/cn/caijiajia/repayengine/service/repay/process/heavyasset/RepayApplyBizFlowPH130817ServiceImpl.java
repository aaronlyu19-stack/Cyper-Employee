package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.vo.DeductDetailInfo;
import cn.caijiajia.repayengine.common.vo.RepayOrderInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.dto.RepaymentBillDefinition;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 拆还款单
 * @author: wuqingwu
 * @create: 2023/08/23 18:31
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130817)
public class RepayApplyBizFlowPH130817ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH130817;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            RepayApplyBo repayApplyBo = repayContext.getBo();
            List<StagePlanItem> stagePlanItemList = repayApplyBo.getStagePlanItemList();
            Map<String, List<StagePlanItem>> stagePlanItemByOrderNo = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
            List<ByStagePlanRepaymentBill> repaymentBillList = splitAndCreateRepaymentBill(stagePlanItemByOrderNo, repayApplyBo);
            List<BaseRepaymentBill> baseRepaymentBillList = Lists.newArrayList();
            baseRepaymentBillList.addAll(repaymentBillList);
            repayApplyBo.setRepaymentBillList(baseRepaymentBillList);

            // StagePlanItem归组到repaymentBill中，则在通用业务上下文中不需要保存，以节省空间
            repayApplyBo.setStagePlanItemList(null);
        } catch (Exception e) {
            RE_LOG.warn(e, "重资产生成还款单「PH130817」异常");
            repayContext.setMessage(e.getMessage());
            throw e;
        }
        return createSuccessProcessResult();
    }

    /**
     * 根据订单归组stagePlan，或者合并扣款，生成RepaymentBill
     * 微信、线下还款等时，仅生成一个repaymentBill；一般场景下，一个订单生成一个repaymentBill；
     */
    private List<ByStagePlanRepaymentBill> splitAndCreateRepaymentBill(Map<String, List<StagePlanItem>> stagePlanListByStageOrderNo, RepayApplyBo repayApplyBo) {
        List<ByStagePlanRepaymentBill> repaymentBillList = Lists.newArrayList();

        //线下还款特殊拆单场景
        if(CollectionUtils.isNotEmpty(repayApplyBo.getOffLineRepayList())){
            return createOffLineRepaymentBill(stagePlanListByStageOrderNo, repaymentBillList, repayApplyBo);
        }
        // 特定支付方式合并
        if (simpleRepayMerged(repayApplyBo.getPayToolItemList())) {
            return createSingleByStagePlanRepaymentBill(stagePlanListByStageOrderNo, repaymentBillList, repayApplyBo);
        }

        stagePlanListByStageOrderNo.forEach((stageOrderNo, stagePlanItemByOrderList) -> {
            RepaymentBillDefinition repaymentBillDefinition = splitStagePlanItemList(stagePlanItemByOrderList);
            createRepaymentBill(repaymentBillDefinition, repaymentBillList, repayApplyBo);
        });
        return repaymentBillList;
    }



    private List<ByStagePlanRepaymentBill> createSingleByStagePlanRepaymentBill(Map<String, List<StagePlanItem>> stagePlanListByStageOrderNo, List<ByStagePlanRepaymentBill> repaymentBillList, RepayApplyBo repayApplyBo) {
        List<StagePlanItem> stagePlanItemList = stagePlanListByStageOrderNo.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        List<BankEnum> bankEnumList = stagePlanListByStageOrderNo.values().stream().flatMap(Collection::stream).map(StagePlanItem::getAssetBank).distinct().collect(Collectors.toList());
        List<String> assetIdList = stagePlanListByStageOrderNo.values().stream().flatMap(Collection::stream).map(StagePlanItem::getAssetId).distinct().collect(Collectors.toList());
        List<String> loanSubjects = stagePlanListByStageOrderNo.values().stream().flatMap(Collection::stream).map(StagePlanItem::getLoanSubject).distinct().collect(Collectors.toList());
        BankEnum assetBank = BankEnum.SELF;
        String assetId = BankEnum.SELF.name();
        String loanSubject = null;
        if (CollectionUtils.size(bankEnumList) == 1) {
            assetBank = bankEnumList.get(0);
        }
        if (CollectionUtils.size(assetIdList) == 1) {
            assetId = assetIdList.get(0);
        }
        if (CollectionUtils.size(loanSubjects) == 1) {
            loanSubject = loanSubjects.get(0);
        }
        Map<String, List<StagePlanItem>> stageOrderMap = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        RepaymentBillDefinition definition = RepaymentBillDefinition.builder()
                .baseRepaymentBillNo(IDUtils.genUUID())
                .assetBank(assetBank)
                .assetId(assetId)
                .loanSubject(loanSubject)
                .stagePlanByOrderMap(stageOrderMap)
                .build();
        createRepaymentBill(definition, repaymentBillList, repayApplyBo);
        return repaymentBillList;
    }

    /**
     * 创建还款单
     * @param stagePlanListByStageOrderNo 分期明细
     * @param repaymentBillList 还款单
     * @param repayApplyBo 还款对象
     * @return 还款单列表
     */
    private List<ByStagePlanRepaymentBill> createOffLineRepaymentBill(Map<String, List<StagePlanItem>> stagePlanListByStageOrderNo, List<ByStagePlanRepaymentBill> repaymentBillList, RepayApplyBo repayApplyBo) {
        repayApplyBo.getOffLineRepayList().forEach( offLineRepayInfo -> {
            List<RepayOrderInfo> repayOrderInfoList = offLineRepayInfo.getRepayOrderInfoList();
            List<StagePlanItem> currStagePlanList = Lists.newArrayList();
            repayOrderInfoList.forEach(repayOrderInfo -> {
                 currStagePlanList.addAll(stagePlanListByStageOrderNo.get(repayOrderInfo.getStageOrderNo()));
            });
            List<BankEnum> bankEnumList = currStagePlanList.stream().map(StagePlanItem::getAssetBank).distinct().collect(Collectors.toList());
            List<String> assetIdList = currStagePlanList.stream().map(StagePlanItem::getAssetId).distinct().collect(Collectors.toList());
            List<String> loanSubjects = currStagePlanList.stream().map(StagePlanItem::getLoanSubject).distinct().collect(Collectors.toList());
            BankEnum assetBank = BankEnum.SELF;
            String assetId = BankEnum.SELF.name();
            String loanSubject = null;
            if (CollectionUtils.size(bankEnumList) == 1) {
                assetBank = bankEnumList.get(0);
            }
            if (CollectionUtils.size(assetIdList) == 1) {
                assetId = assetIdList.get(0);
            }
            if (CollectionUtils.size(loanSubjects) == 1) {
                loanSubject = loanSubjects.get(0);
            }
            Map<String, List<StagePlanItem>> stageOrderMap = currStagePlanList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
            RepaymentBillDefinition definition = RepaymentBillDefinition.builder()
                    .baseRepaymentBillNo(IDUtils.genUUID())
                    .assetBank(assetBank)
                    .assetId(assetId)
                    .loanSubject(loanSubject)
                    .stagePlanByOrderMap(stageOrderMap)
                    .deductDetailInfos(offLineRepayInfo.getDeductDetailInfoList())
                    .build();
            createRepaymentBill(definition, repaymentBillList, repayApplyBo);
        });
        return repaymentBillList;

    }


    /**
     * 根据规则将单个订单的分期列表进行分组
     * 当前规则：
     * - 根据是否代偿进行分组
     */
    private RepaymentBillDefinition splitStagePlanItemList(List<StagePlanItem> stagePlanItemByOrderList) {
        StagePlanItem stagePlanItem = stagePlanItemByOrderList.get(0);

        RepaymentBillDefinition baseRepaymentBillDefinition = new RepaymentBillDefinition();
        baseRepaymentBillDefinition.setAssetBank(stagePlanItem.getAssetBank());
        baseRepaymentBillDefinition.setAssetId(stagePlanItem.getAssetId());
        baseRepaymentBillDefinition.setBaseRepaymentBillNo(IDUtils.genUUID());
        baseRepaymentBillDefinition.setLoanSubject(stagePlanItem.getLoanSubject());
        baseRepaymentBillDefinition.setAmcCode(stagePlanItem.getAmcCode());
        baseRepaymentBillDefinition.setStagePlanByOrderMap(stagePlanItemByOrderList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo)));
        return baseRepaymentBillDefinition;

    }
    /**
     * 创建一个repaymentBill
     */
    private void createRepaymentBill(RepaymentBillDefinition repaymentBillDefinition, List<ByStagePlanRepaymentBill> repaymentBillList, RepayApplyBo repayApplyBo) {
        int amountSum = repaymentBillDefinition.getStagePlanByOrderMap().values().stream().flatMap(Collection::stream)
                .filter(item -> item.getAmount() != null).map(StagePlanItem::getAmount).mapToInt(Integer::intValue).sum();
        if (amountSum <= 0) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAYMENT_BILL_AMOUNT_ERROR.getMsg(), repaymentBillDefinition));
            throw REExceptionUtils.newClientException(ErrorCode.REPAYMENT_BILL_AMOUNT_ERROR);
        }
        if(CollectionUtils.isNotEmpty(repaymentBillDefinition.getDeductDetailInfos())){
            int deductAmt = repaymentBillDefinition.getDeductDetailInfos().stream().mapToInt(DeductDetailInfo::getDeductAmount).sum();
            if(deductAmt != amountSum){
                RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_AMOUNT_ERROR.getMsg(), "扣款明细总金额:" + deductAmt + ",订单还款总金额:" + amountSum));
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_ERROR);
            }
        }


        ByStagePlanRepaymentBill byStagePlanRepaymentBill = ByStagePlanRepaymentBill.create(repaymentBillList);
        byStagePlanRepaymentBill.setStageOrderItemList(repaymentBillDefinition.getStagePlanByOrderMap().entrySet().stream()
                .map(this::buildStageOrderItem)
                .collect(Collectors.toList()));
        byStagePlanRepaymentBill.setAssetBank(repaymentBillDefinition.getAssetBank());
        byStagePlanRepaymentBill.setAssetId(repaymentBillDefinition.getAssetId());
        byStagePlanRepaymentBill.setRepayAmount(amountSum);
        byStagePlanRepaymentBill.setRepaymentBillType(RepaymentBillType.NORMAL);
        byStagePlanRepaymentBill.setRepayApplyNo(repayApplyBo.getRepayApplyNo());
        byStagePlanRepaymentBill.setUid(repayApplyBo.getUid());
        byStagePlanRepaymentBill.setRepayStatus(RepayStatus.INIT);
        byStagePlanRepaymentBill.setRepayType(repayApplyBo.getRepayCategory());
        byStagePlanRepaymentBill.setRepaymentBillNo(repaymentBillDefinition.getBaseRepaymentBillNo());
        byStagePlanRepaymentBill.setRepaymentBillBaseNo(repaymentBillDefinition.getBaseRepaymentBillNo());
        byStagePlanRepaymentBill.setRepaymentBillSeqNo(0);
        byStagePlanRepaymentBill.setDeductDetailInfos(repaymentBillDefinition.getDeductDetailInfos());
        byStagePlanRepaymentBill.fetchExtInfo().setRepayApplyDate(repayApplyBo.getRepayApplyDate());
        byStagePlanRepaymentBill.fetchExtInfo().setAssetId(repaymentBillDefinition.getAssetId());
        byStagePlanRepaymentBill.fetchExtInfo().setLoanSubject(repaymentBillDefinition.getLoanSubject());
        byStagePlanRepaymentBill.fetchExtInfo().setPartnerCode(repaymentBillDefinition.getAmcCode());
        byStagePlanRepaymentBill.fetchExtInfo().setChargeUpRecord(repayApplyBo.getExtInfoMap() != null ? repayApplyBo.getExtInfoMap().get(Constant.CHARGE_UP_RECORD) : StringUtils.EMPTY);

//        vh301  创建包含字段。暂不用。
//                .splitAmount(0)
//                .unDeductAmount(repaymentBillAmount)
//                .repayType(RepayCategory.STAGE)
//                .stageOrderItemList(convert(stagePlanItemList))

    }


    private boolean simpleRepayMerged(List<PayToolItem> payToolList) {
        if (CollectionUtils.size(payToolList) == 1) {
            PayType payType = payToolList.get(0).getPayType();
            return payType == PayType.AO_OFFLINE_PAY || payType == PayType.WECHAT_PAY
                    || payType == PayType.FUND_OFFLINE_PAY || payType == PayType.ALIPAY_SDK ;
        }
        throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TOOL_ERROR);
    }

    private StageOrderItem buildStageOrderItem(Map.Entry<String, List<StagePlanItem>> stringListEntry) {
        return StageOrderItem.builder()
                .stageOrderNo(stringListEntry.getKey())
                .stagePlanItemList(stringListEntry.getValue())
                .build();
    }
}
