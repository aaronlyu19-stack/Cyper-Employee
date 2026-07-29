package cn.caijiajia.repayengine.service.adjustment;

import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.resp.AccountLimitResp;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.RiskAccountEngineClient;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.ProductGroupEnum;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.adjustment.HeavyAssetAdjustmentBo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.adjustment.impl.H5AdjustmentTemplate;
import cn.caijiajia.repayengine.service.adjustment.impl.HugeLoanAdjustmentTemplate;
import cn.caijiajia.repayengine.service.adjustment.impl.NormalAdjustmentTemplate;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 重资产调额Service
 */
@Service
@Slf4j
public class NHeavyAssetAdjustmentService {

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;

    @Autowired
    private RiskAccountEngineClient riskAccountEngineClient;

    @Autowired
    private H5AdjustmentTemplate h5AdjustmentTemplate;

    @Autowired
    private HugeLoanAdjustmentTemplate hugeLoanAdjustmentTemplate;

    @Autowired
    private NormalAdjustmentTemplate normalAdjustmentTemplate;

    /**
     * 根据repayApplyNo 获取对应的deductbill，根据入账成功的明细，按订单号和入账本金金额，以及对应扣款流水号 根据订单号从 loan 获取账户号以及业务类型 1 大额贷特殊处理逻辑，以订单维度调额 2
     * H5，根据loan里订单表channel字段判断（H5_APPLY），若是H5，则调额时的业务类型字段固定为：H5_MICROCREDIT 3
     * 其他订单，loan内老逻辑内，调额的流水号是以账户号为维度（accountNo），此处保持一致。 （理论上可以按照UID+businessType来判断，UID+businessType 等价于 accountNo）
     * 目前仅适用还享花重资产额度恢复
     */
    public void handleHeavyAssetAdjust(String repayApplyNo, String uid) {

        List<HeavyAssetAdjustmentBo> heavyAssetAdjustmentBoList = Lists.newArrayList();

        try {
            List<BaseDeductBill> deductBillList = deductBillService.getDeductBillList(repayApplyNo, null);

            deductBillList.stream().filter(deductBill -> DeductStatus.RECORD_SUCCESS == deductBill.getDeductStatus())

                    .forEach(deductBill -> {
                        DeductBillExtInfo deductBillExtInfo = deductBill.fetchExtInfo();

                        if (deductBillExtInfo == null) {
                            return;
                        }
                        List<RepayDetailBo.RepayDetailPlan> repayDetailPlanList = deductBillExtInfo.getRepayDetailList();
                        if (CollectionUtils.isEmpty(repayDetailPlanList)) {
                            return;
                        }
                        List<String> stageOrderNoList = repayDetailPlanList.stream()
                                .map(RepayDetailBo.RepayDetailPlan::getOrderNo).distinct().collect(Collectors.toList());
                        if (CollectionUtils.isEmpty(stageOrderNoList)) {
                            return;
                        }

                        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(
                                deductBill.getUid(), stageOrderNoList, null, ContractQueryRangeEnum.BNP.getRange(),
                                Lists.newArrayList(ProductGroupEnum.DCP_GROUP.name()), null, null);

                        // 获取调用调额接口参数
                        stageOrderWrapperList.forEach(stageOrderWrapper -> {
                            HeavyAssetAdjustmentBo heavyAssetAdjustmentBo =
                                    getHeavyAssetAdjustmentBo(deductBill, repayDetailPlanList, stageOrderWrapper);
                            heavyAssetAdjustmentBoList.add(heavyAssetAdjustmentBo);
                        });
                    });

            if (CollectionUtils.isNotEmpty(heavyAssetAdjustmentBoList)) {
                doHeavyAssetAdjustment(heavyAssetAdjustmentBoList, uid);
            }
        } catch (Exception e) {
            throw REExceptionUtils.newClientException(ErrorCode.HEAVY_ASSET_ADJUSTMENT, repayApplyNo, e);
        }
    }


    private void doHeavyAssetAdjustment(List<HeavyAssetAdjustmentBo> heavyAssetAdjustmentBoList, String uid) {
        Map<String, List<HeavyAssetAdjustmentBo>> heavyAssetAdjustmentBoMap =
                heavyAssetAdjustmentBoList.stream().collect(Collectors.groupingBy(HeavyAssetAdjustmentBo::getBusinessType));
        List<String> repayApplyNoList = heavyAssetAdjustmentBoList.stream().map(HeavyAssetAdjustmentBo::getRepayApplyNo)
                .distinct().collect(Collectors.toList());
        heavyAssetAdjustmentBoMap.forEach((businessType, adjustmentBoList) -> {

            getAdjustmentHanderTemplate(businessType).adjustmentHandler(adjustmentBoList,
                    CollectionUtils.isEmpty(repayApplyNoList) ? CommonConst.REPAYENGINE_NA : repayApplyNoList.get(0), uid,
                    businessType);

        });
    }

    private HeavyAssetAdjustmentBo getHeavyAssetAdjustmentBo(BaseDeductBill deductBill,
                                                             List<RepayDetailBo.RepayDetailPlan> repayDetailPlanList, StageOrderWrapper stageOrderWrapper) {
        Map<String, List<RepayDetailBo.RepayDetailPlan>> repayDetailPlan =
                repayDetailPlanList.stream().collect(Collectors.groupingBy(RepayDetailBo.RepayDetailPlan::getOrderNo));
        if (ObjectUtils.isEmpty(stageOrderWrapper.getAccountNo())) {
            AccountLimitResp accountLimitResp = riskAccountEngineClient.listAcctLimitsByUidAndBusinessType(
                    stageOrderWrapper.getUid(), obtainStageOrderBusinessType(stageOrderWrapper));
            stageOrderWrapper.setAccountNo(ObjectUtils.defaultIfNull(accountLimitResp.getAccountNo(), ""));
        }
        return HeavyAssetAdjustmentBo.builder().businessType(obtainStageOrderBusinessType(stageOrderWrapper))
                .orderNo(stageOrderWrapper.getOrderNo()).repaymentBillNo(deductBill.getRepaymentBillNo())
                .deductBillNo(deductBill.getDeductBillNo()).uid(deductBill.getUid())
                .repayApplyNo(deductBill.getRepayApplyNo())
                .accountNo(stageOrderWrapper.getAccountNo())
                .amount(obtainAdjustmentAmount(repayDetailPlan, stageOrderWrapper)).build();
    }

    private AdjustmentHanderTemplate getAdjustmentHanderTemplate(String businessType) {
        if (BusinessTypeEnum.HUGE_LOAN.name().equals(businessType)) {
            return hugeLoanAdjustmentTemplate;
        } else if (CommonConst.H5_APPLY.equals(businessType)) {
            return h5AdjustmentTemplate;
        } else {
            return normalAdjustmentTemplate;
        }
    }

    private Integer obtainAdjustmentAmount(Map<String, List<RepayDetailBo.RepayDetailPlan>> repayDetailPlan,
                                           StageOrderWrapper stageOrderWrapper) {
        List<RepayDetailBo.RepayDetailPlan> repayDetailPlanList = repayDetailPlan.get(stageOrderWrapper.getOrderNo());
        if (CollectionUtils.isEmpty(repayDetailPlanList)) {
            return 0;
        }
        return repayDetailPlanList.stream().mapToInt(item -> ObjectUtils.defaultIfNull(item.getPrinciple(), 0)).sum();

    }

    private String obtainStageOrderBusinessType(StageOrderWrapper stageOrderWrapper) {
        if (CommonConst.H5_APPLY.equals(stageOrderWrapper.getChannel())) {
            return CommonConst.H5_MICROCREDIT;
        }
        return stageOrderWrapper.getBusinessType().name();
    }

    /**
     * 还享花新恢复额度接口
     * 新流程入账信息deduct_bill中不存，使用时去核心获取
     * @param repayApplyNo
     * @param uid
     * @param stageOrderNoList
     */
    public void handleEnjoyAdjust(String repayApplyNo, String uid,List<StagePlanRepayComponent> stagePlanRepayComponentList) {

        List<HeavyAssetAdjustmentBo> heavyAssetAdjustmentBoList = Lists.newArrayList();
        try {
            if(CollectionUtils.isEmpty(stagePlanRepayComponentList)){
                return;
            }
            List<String> stageOrderNoList = stagePlanRepayComponentList.stream().map(StagePlanRepayComponent::getStageOrderNo).collect(Collectors.toList());
            List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(
                    uid, stageOrderNoList, null, ContractQueryRangeEnum.BNP.getRange(),
                    Lists.newArrayList(ProductGroupEnum.DCP_GROUP.name()), null, null);

            // 获取调用调额接口参数
            stageOrderWrapperList.forEach(stageOrderWrapper -> {
                HeavyAssetAdjustmentBo heavyAssetAdjustmentBo =
                        getHeavyAssetAdjustmentBo(repayApplyNo,uid, stagePlanRepayComponentList, stageOrderWrapper);
                heavyAssetAdjustmentBoList.add(heavyAssetAdjustmentBo);
            });

            if (CollectionUtils.isNotEmpty(heavyAssetAdjustmentBoList)) {
                doHeavyAssetAdjustment(heavyAssetAdjustmentBoList, uid);
            }
        } catch (Exception e) {
            throw REExceptionUtils.newClientException(ErrorCode.HEAVY_ASSET_ADJUSTMENT, repayApplyNo, e);
        }
    }
    private HeavyAssetAdjustmentBo getHeavyAssetAdjustmentBo(String repayApplyNo,String uid,
                                                             List<StagePlanRepayComponent> stagePlanRepayComponentList, StageOrderWrapper stageOrderWrapper) {
        Map<String, List<StagePlanRepayComponent>> inComeDetailByOrderNoMap =
                stagePlanRepayComponentList.stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getStageOrderNo));
        if (ObjectUtils.isEmpty(stageOrderWrapper.getAccountNo())) {
            AccountLimitResp accountLimitResp = riskAccountEngineClient.listAcctLimitsByUidAndBusinessType(
                    stageOrderWrapper.getUid(), obtainStageOrderBusinessType(stageOrderWrapper));
            stageOrderWrapper.setAccountNo(ObjectUtils.defaultIfNull(accountLimitResp.getAccountNo(), ""));
        }
        return HeavyAssetAdjustmentBo.builder().businessType(obtainStageOrderBusinessType(stageOrderWrapper))
                .orderNo(stageOrderWrapper.getOrderNo())
                .deductBillNo(inComeDetailByOrderNoMap.get(stageOrderWrapper.getStageOrderNo()).get(0).getDeductBillNo())
                .uid(uid)
                .repayApplyNo(repayApplyNo)
                .accountNo(stageOrderWrapper.getAccountNo())
                .amount(sumAdjustmentAmount(inComeDetailByOrderNoMap, stageOrderWrapper)).build();
    }
    private Integer sumAdjustmentAmount(Map<String, List<StagePlanRepayComponent>> inComeDetailByOrderNoMap,
                                           StageOrderWrapper stageOrderWrapper) {
        List<StagePlanRepayComponent> inComeDetailList = inComeDetailByOrderNoMap.get(stageOrderWrapper.getOrderNo());
        if (CollectionUtils.isEmpty(inComeDetailList)) {
            return 0;
        }
        return inComeDetailList.stream()
                .map(StagePlanRepayComponent::getRepayComponentInfoList)
                .flatMap(Collection::stream)
                .filter(item -> ComponentsEnum.PRINCIPAL == item.getComponentsEnum())
                .mapToInt(item -> ObjectUtils.defaultIfNull(item.getRepayAmount(), 0)).sum();
    }
}
