package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.performer.impl.BankGateWayRepayPerformerImpl;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 资方入账结果查询
 *
 * @author liMingLiang
 * @date 2020/4/2
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP0700342ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private BankGateWayRepayPerformerImpl bankGateWayRepayPerformer;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P0700342;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        String currentDeductBillNo = repayContext.getBo().getCurrentDeductBillNo();
        DeductBill deductBill = deductBillService.getByDeductBillNo(currentDeductBillNo);
        // docking的还款接口，此处仅用于资方入账，此处无还款功能，仅查询资方入账结果
        RepayResp repayResp = bankGateWayRepayPerformer.doIncomeQuery(deductBill);
        if (!StringUtils.equals(RepayQueryResult.RepayResult.SUCCESS.name(), repayResp.getTransResult())) {
            return createPausedProcessResult("资方入账状态异常:" + repayResp.getTransResult());
        }
        repayContext.getBo().setDockingStagePlanComponentList(buildDockingStagePlanInfo(Objects.requireNonNull(repayResp.getBankStageOrderBo(), "bankStageOrderBo 不能为空")));
        repayContext.getBo().setStagePlanRepayComponentList(buildStagePlanRepayComponent(Objects.requireNonNull(repayResp.getAmountDetailList(), "amountDetailList 不能为空")));

        return createSuccessProcessResult();
    }

    private List<StagePlanRepayComponent> buildDockingStagePlanInfo(BankStageOrderBo bankStageOrderBo) {
        return bankStageOrderBo.getStagePlans().stream()
                .map(this::buildBankStagePlan)
                .collect(Collectors.toList());
    }

    private StagePlanRepayComponent buildBankStagePlan(BankStagePlanBo bankStagePlanBo) {
        Map<ComponentsEnum, RepayComponentInfo> componentAmountMap = Maps.newHashMap();
        for (BankStagePlanBo.BalanceItem component : bankStagePlanBo.getComponents()) {
            ComponentsEnum componentsEnum = Objects.requireNonNull(Enums.getIfPresent(ComponentsEnum.class, component.getType()).orNull());
            componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new RepayComponentInfo());
            componentAmountMap.get(componentsEnum).setComponentsEnum(componentsEnum);
            componentAmountMap.get(componentsEnum).setTotalAmount(component.getAmount());
        }
        for (BankStagePlanBo.BalanceItem component : bankStagePlanBo.getOweComponents()) {
            ComponentsEnum componentsEnum = Objects.requireNonNull(Enums.getIfPresent(ComponentsEnum.class, component.getType()).orNull());
            componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new RepayComponentInfo());
            componentAmountMap.get(componentsEnum).setComponentsEnum(componentsEnum);
            componentAmountMap.get(componentsEnum).setLeftAmount(component.getAmount());
        }

        componentAmountMap.remove(ComponentsEnum.AMOUNT);

        StagePlanRepayComponent bankStagePlan = new StagePlanRepayComponent();
        bankStagePlan.setStageNo(bankStagePlanBo.getStageNo());
        bankStagePlan.setRepayComponentInfoList(Lists.newArrayList(componentAmountMap.values()));
        return bankStagePlan;
    }

    private List<StagePlanRepayComponent> buildStagePlanRepayComponent(List<PreRepayResp.AmountDetail> amountDetailList) {
        return amountDetailList.stream().collect(Collectors.groupingBy(PreRepayResp.AmountDetail::getStage)).entrySet().stream()
                .map(item -> StagePlanRepayComponent.builder()
                        .stageNo(item.getKey())
                        .repayComponentInfoList(item.getValue().stream()
                                .filter(amountDetail -> !ComponentsEnum.AMOUNT.name().equals(amountDetail.getRepayBalanceType()))
                                .map(amountDetail -> RepayComponentInfo.builder()
                                        .componentsEnum(Objects.requireNonNull(Enums.getIfPresent(ComponentsEnum.class, amountDetail.getRepayBalanceType()).orNull(),
                                                "值不合法：" + amountDetail.getRepayBalanceType()))
                                        .repayAmount(amountDetail.getAmount())
                                        .build()).collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());
    }
}
