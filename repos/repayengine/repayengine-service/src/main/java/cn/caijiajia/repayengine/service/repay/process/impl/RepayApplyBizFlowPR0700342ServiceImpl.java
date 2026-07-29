package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.performer.impl.BankGateWayRepayPerformerImpl;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 获取资方入账明细
 * @author: wuqingwu
 * @create: 2022/07/11 14:40
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR0700342)
public class RepayApplyBizFlowPR0700342ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private BankGateWayRepayPerformerImpl bankGateWayRepayPerformer;

    public static final String IGNORE_REPAY_RESULT = "ignoreRepayResult";
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR0700342;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        DeductBill deductBill = deductBillService.getByDeductBillNo(currentDeductBillNo);
        // docking的还款接口，此处仅用于资方入账，此处无还款功能，仅查询资方入账结果
        RepayResp repayResp = bankGateWayRepayPerformer.doIncomeQuery(deductBill);
        if (!StringUtils.equals(RepayQueryResult.RepayResult.SUCCESS.name(), repayResp.getTransResult())) {
            return createPausedProcessResult("资方未入账,等待入账结果" + repayResp.getTransResult());
        }
        if(MapUtils.isNotEmpty(repayResp.getExt()) && repayResp.getExt().get(IGNORE_REPAY_RESULT) != null && RouteConvertUtils.toBoolean(repayResp.getExt().get(IGNORE_REPAY_RESULT))){
            //当进到此逻辑时，表示不需要资方账明细。
            return createSuccessProcessResult();
        }
        //整合资方入账明细及还款计划金额
        repayContext.getBo().setStagePlanRepayComponentList(buildStagePlanRepayComponent(repayResp.getAmountDetailList(),repayResp.getBankStageOrderBo()));

        return createSuccessProcessResult();
    }

    private List<StagePlanRepayComponent> buildStagePlanRepayComponent(List<PreRepayResp.AmountDetail> amountDetailList, BankStageOrderBo bankStageOrderBo) {
        if(CollectionUtils.isEmpty(amountDetailList)){
            throw REExceptionUtils.newServerException(ErrorCode.ERROR,"未返回资方入账明细");
        }
        if(bankStageOrderBo == null || CollectionUtils.isEmpty(bankStageOrderBo.getStagePlans())){
            throw REExceptionUtils.newServerException(ErrorCode.ERROR,"未返回资方分期计划明细");
        }
        List<StagePlanRepayComponent> stagePlanRepayComponentList = Lists.newArrayList();
        Map<Integer, List<PreRepayResp.AmountDetail>> amountDetailByStageMap = amountDetailList.stream().collect(Collectors.groupingBy(PreRepayResp.AmountDetail::getStage));
        bankStageOrderBo.getStagePlans().stream().filter(item -> amountDetailByStageMap.containsKey(item.getStageNo()))
                .forEach(bankStagePlanBo -> {
                    List<PreRepayResp.AmountDetail> repayDetailList = amountDetailByStageMap.get(bankStagePlanBo.getStageNo());
                    Map<ComponentsEnum, RepayComponentInfo> componentAmountMap = Maps.newHashMap();
                    for (BankStagePlanBo.BalanceItem component : bankStagePlanBo.getComponents()) {
                        ComponentsEnum componentsEnum = Objects.requireNonNull(Enums.getIfPresent(ComponentsEnum.class, component.getType()).orNull());
                        componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new RepayComponentInfo());
                        componentAmountMap.get(componentsEnum).setComponentsEnum(componentsEnum);
                        componentAmountMap.get(componentsEnum).setTotalAmount(component.getAmount());
                    }
                    if(CollectionUtils.isNotEmpty(repayDetailList)){
                        for (PreRepayResp.AmountDetail repayDetail : repayDetailList) {
                            ComponentsEnum componentsEnum = Objects.requireNonNull(Enums.getIfPresent(ComponentsEnum.class, repayDetail.getRepayBalanceType()).orNull());
                            componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new RepayComponentInfo());
                            componentAmountMap.get(componentsEnum).setComponentsEnum(componentsEnum);
                            componentAmountMap.get(componentsEnum).setRepayAmount(repayDetail.getAmount());
                        }
                    }
                    componentAmountMap.remove(ComponentsEnum.AMOUNT);
                    stagePlanRepayComponentList.add(StagePlanRepayComponent.builder().stageNo(bankStagePlanBo.getStageNo()).repayComponentInfoList(Lists.newArrayList(componentAmountMap.values())).build());
                });
        return stagePlanRepayComponentList;
    }
}
