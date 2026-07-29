package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bankgateway.common.resp.IncomeNotifyDetailResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 获取资方入账明细
 * @author: wuqingwu
 * @create: 2024/01/08 16:01
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070032)
public class RepayApplyBizFlowPE070032ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    private static final RELog RE_LOG = RELog.of(log);


    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070032;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext.getBo());
        } catch (Exception e) {
            RE_LOG.warn(e, "获取资方入账明细「PE070032」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyBo repayApplyBo) {

        List<StagePlanRepayComponent> stagePlanRepayComponentList = Lists.newArrayList();
        //查询数禾扣款资方入账明细
        dealPaymentDeduct(repayApplyBo,stagePlanRepayComponentList);
        //查询资方扣款资方入账明细
        dealDockingDeduct(repayApplyBo,stagePlanRepayComponentList);

        repayApplyBo.setStagePlanRepayComponentList(stagePlanRepayComponentList);

    }


    private void dealPaymentDeduct(RepayApplyBo repayApplyBo, List<StagePlanRepayComponent> stagePlanRepayComponentList) {

        Map<String, RepaymentBillHandleForDcp> repaymentBillHandleForDcpMap = repayApplyBo.getRepaymentBillHandleForDcpList()
                .stream().filter(item -> StringUtils.isNotBlank(item.getIncomeNotifyBizSerial()))
                .collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
        if(MapUtils.isEmpty(repaymentBillHandleForDcpMap)){
            return;
        }

        repaymentBillHandleForDcpMap.forEach((repaymentBillNo,repaymentBillHandleForDcp) -> {
            List<BankEnum> assetBankList = repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList().stream().
                    filter(item -> configFunctions.needFundIncomeEarly(item.getAssetBank(), item.getAssetId())).map(RepayTrialPlanListComponent::getAssetBank).distinct().collect(Collectors.toList());
            assetBankList.forEach(assetBank -> {
                queryIncomeDetail(assetBank.name(), assetBank + "_" + repaymentBillHandleForDcp.getIncomeNotifyBizSerial(),stagePlanRepayComponentList);
             });
        });
    }


    private void dealDockingDeduct(RepayApplyBo repayApplyBo, List<StagePlanRepayComponent> stagePlanRepayComponentList) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
        if(CollectionUtils.isEmpty(deductBillList)){
            return;
        }
        List<DeductBill> successDeductBillList = deductBillList.stream().filter(
                item -> item.getPayChannel().isDocking()
                        && DeductStatus.DEDUCT_SUCCESS == item.getDeductStatus()
                        && configFunctions.needFundIncomeEarly(item.getAssetBank(),item.fetchExtInfo().getAssetId()))
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(successDeductBillList)){
            return;
        }

        Map<String, Boolean> fundIncomeByRepaymentNoMap = repayApplyBo.getRepaymentBillHandleForDcpList().stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, item ->
                item.fetchUnmergeRepayTrialPlanListComponentList().stream()
                        .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                        .flatMap(Collection::stream)
                        .anyMatch(planInfo -> repayTrialV3Tool.checkRechargeType(planInfo.getRechargeType()))));

        successDeductBillList.forEach(deductBill -> {
            if(BooleanUtils.isTrue(fundIncomeByRepaymentNoMap.get(deductBill.getRepaymentBillNo()))){
                queryIncomeDetail(deductBill.getAssetBank().name(), deductBill.getDeductBillNo(),stagePlanRepayComponentList);
            }
        });
    }

    private void queryIncomeDetail(String assetBank, String bizSerial, List<StagePlanRepayComponent> stagePlanRepayComponentList) {
        List<IncomeNotifyDetailResp> incomeNotifyDetailRespList = bankGateWayClient.incomeNotifyDetail(assetBank, bizSerial);
        if(CollectionUtils.isEmpty(incomeNotifyDetailRespList)){
            throw REExceptionUtils.newServerException(ErrorCode.QUERY_INCOME_NOTIFY_DETAIL_ERROR,"返回为空");
        }
        incomeNotifyDetailRespList.forEach(incomeNotifyDetail -> {
            if(IncomeNotifyDetailResp.IncomeStatus.IGNORE == incomeNotifyDetail.getIncomeStatus()
                || IncomeNotifyDetailResp.IncomeStatus.HOLD == incomeNotifyDetail.getIncomeStatus()){
                stagePlanRepayComponentList.add(StagePlanRepayComponent.builder()
                        .stageOrderNo(incomeNotifyDetail.getOrderNo())
                        .fundIncomeStatus(incomeNotifyDetail.getIncomeStatus().name())
                        .build());
                return;
            }
            if(IncomeNotifyDetailResp.IncomeStatus.NORMAL != incomeNotifyDetail.getIncomeStatus()){
                throw REExceptionUtils.newServerException(ErrorCode.QUERY_INCOME_NOTIFY_DETAIL_ERROR,"等待资方入账");
            }
            if(CollectionUtils.isEmpty(incomeNotifyDetail.getBalanceItemList())){
                throw REExceptionUtils.newServerException(ErrorCode.QUERY_INCOME_NOTIFY_DETAIL_ERROR,"资方入账明细返回为空");
            }
            incomeNotifyDetail.getBalanceItemList().forEach(balanceItemPlan -> {
                stagePlanRepayComponentList.add(buildBankStagePlanComponent(balanceItemPlan,incomeNotifyDetail.getOrderNo(),incomeNotifyDetail.getIncomeStatus()));
            });
        });
    }

    private StagePlanRepayComponent buildBankStagePlanComponent(IncomeNotifyDetailResp.BalanceItemPlan balanceItemPlan,String orderNo,IncomeNotifyDetailResp.IncomeStatus incomeStatus) {
        Map<ComponentsEnum, RepayComponentInfo> componentAmountMap = Maps.newHashMap();
        for (IncomeNotifyDetailResp.BalanceItem component : balanceItemPlan.getCurrentItems()) {
            ComponentsEnum componentsEnum = Objects.requireNonNull(Enums.getIfPresent(ComponentsEnum.class, component.getType()).orNull());
            componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new RepayComponentInfo());
            componentAmountMap.get(componentsEnum).setComponentsEnum(componentsEnum);
            componentAmountMap.get(componentsEnum).setRepayAmount(component.getAmount());
        }
        for (IncomeNotifyDetailResp.BalanceItem component : balanceItemPlan.getBalanceItems()) {
            ComponentsEnum componentsEnum = Objects.requireNonNull(Enums.getIfPresent(ComponentsEnum.class, component.getType()).orNull());
            componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new RepayComponentInfo());
            componentAmountMap.get(componentsEnum).setComponentsEnum(componentsEnum);
            componentAmountMap.get(componentsEnum).setTotalAmount(component.getAmount());
        }
        return StagePlanRepayComponent.builder().stageOrderNo(orderNo).fundIncomeStatus(incomeStatus != null ? incomeStatus.name() : null)
                    .stageNo(balanceItemPlan.getStage()).repayComponentInfoList(Lists.newArrayList(componentAmountMap.values())).build();
    }

}
