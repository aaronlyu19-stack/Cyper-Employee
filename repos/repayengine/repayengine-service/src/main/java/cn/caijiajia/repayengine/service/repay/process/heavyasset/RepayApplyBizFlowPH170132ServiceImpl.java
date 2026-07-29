package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.IncomeBillStatusEnum;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.IncomeBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.performer.impl.BankGateWayRepayPerformerImpl;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentIncomeBillService;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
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
 * @create: 2024/04/19 15:57
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170132)
public class RepayApplyBizFlowPH170132ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    public static final String IGNORE_REPAY_RESULT = "ignoreRepayResult";
    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private BankGateWayRepayPerformerImpl bankGateWayRepayPerformer;

    @Autowired
    private IRepaymentIncomeBillService repaymentIncomeBillService;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170132;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        RepaymentIncomeBill repaymentIncomeBill = repaymentIncomeBillService.getByIncomeBillNo(repayApplyBo.getCurrentIncomeBillNo());
        if(repaymentIncomeBill == null || !repaymentIncomeBill.getIncomeStatus().isIncoming()){
            throw REExceptionUtils.newClientException(ErrorCode.INCOME_BILL_STATUS_ERROR);
        }
        String incomeBillNo = repaymentIncomeBill.getIncomeBillNo();
        IncomeBillExtInfo incomeBillExtInfo = repaymentIncomeBill.fetchExtInfo();
        //资方扣款时，以扣款单流水号查询明细。
        if(incomeBillExtInfo != null && StringUtils.isNotBlank(incomeBillExtInfo.getDeductBillNo())){
            incomeBillNo = incomeBillExtInfo.getDeductBillNo();
        }
        DeductBill deductBill = deductBillService.getByDeductBillNo(incomeBillNo);


        // docking的还款接口，此处仅用于资方入账，此处无还款功能，仅查询资方入账结果
        RepayResp repayResp = bankGateWayRepayPerformer.doIncomeQuery(deductBill);
        if (!StringUtils.equals(RepayQueryResult.RepayResult.SUCCESS.name(), repayResp.getTransResult())) {
            return createPausedProcessResult("资方未入账,等待入账结果" + repayResp.getTransResult());
        }
        if(MapUtils.isNotEmpty(repayResp.getExt()) && repayResp.getExt().get(IGNORE_REPAY_RESULT) != null && Boolean.TRUE.equals(RouteConvertUtils.toBoolean(repayResp.getExt().get(IGNORE_REPAY_RESULT)))){
            //当进到此逻辑时，表示不需要资方账明细。
            return createSuccessProcessResult();
        }
        //整合资方入账明细及还款计划金额
        List<StagePlanRepayComponent> planRepayComponentList = buildStagePlanRepayComponent(repayResp.getAmountDetailList(), repayResp.getBankStageOrderBo(),repaymentIncomeBill.getRepayScene());
        repaymentIncomeBillService.updateByIncomeBillNo(repayApplyBo.getCurrentIncomeBillNo(),
                RepaymentIncomeBill.builder().incomeStatus(IncomeBillStatusEnum.INCOME_SUCCESS)
                        .fundIncomeDetail(JSON.toJSONString(planRepayComponentList))
                        .build());
        repayContext.getBo().setStagePlanRepayComponentList(planRepayComponentList);
        return createSuccessProcessResult();
    }


    private List<StagePlanRepayComponent> buildStagePlanRepayComponent(List<PreRepayResp.AmountDetail> amountDetailList, BankStageOrderBo bankStageOrderBo,String repayScene) {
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
                    stagePlanRepayComponentList.add(StagePlanRepayComponent.builder().stageOrderNo(bankStageOrderBo.getOrderNo()).stageNo(bankStagePlanBo.getStageNo()).repayScene(repayScene).repayComponentInfoList(Lists.newArrayList(componentAmountMap.values())).build());
                });
        return stagePlanRepayComponentList;
    }
}
