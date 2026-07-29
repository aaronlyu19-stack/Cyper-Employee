package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.OrderStatusExEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 放款业务入口process
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 16:07
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_PREPARE)
public class LendEntranceProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private Configs configs;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StageService stageService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ContractTransitService contractTransitService;

    /**
     * 放款process起始节点
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context,
                                      LendTransBo lendTransBo) {
        Optional.ofNullable(context.getFacts()).ifPresent(v -> v.putIfAbsent("bank", lendTransBo.getBank()));
        LendForm lendForm = lendTransBo.getLendForm();
        StageOrder order = stageOrderService.getStageOrderBizSerial(lendForm.getBizSerial());
        String bank = lendTransBo.getBank();
        //当前资方是否有处理中订单，有就hold住
        if (configs.getHoldLendUnknownOrderFund() != null && configs.getHoldLendUnknownOrderFund().contains(bank)) {
            List<StageOrder> stageOrders = stageService.queryStageOrderByUid(lendTransBo.getUid(), Lists.newArrayList(OrderStatusExEnum.UNKNOWN.name()));
            if (CollectionUtil.isNotEmpty(stageOrders)) {
                //按订单id排序，第一个订单不用hold
                stageOrders.sort(Comparator.comparing(StageOrder::getId));
                if (!StringUtils.equals(lendTransBo.getStageOrderNo(), stageOrders.get(0).getStageOrderNo())) {
                    return createPausedProcessResult(String.format("资方%s，用户%s,存在未返回终态订单，先hold住", bank, lendTransBo.getUid()));
                }
            }
        }
        // 构造初始化参数，以便存储业务过程中生成的新值
        LendProcessParam param = lendTransBo.getLendProcess();
        if (param == null) {
            param = LendProcessParam.builder()
                    .stageOrder(lendForm.getStageOrderNo())
                    .amount(lendForm.getAmount())
                    .entrustDt(order.getCreatedAt())
                    .build();
            lendTransBo.setLendProcess(param);
        } else if (param.getEntrustDt() == null) {
            param.setEntrustDt(order.getCreatedAt());
        }

        if (configs.getSupSecondCreditApply().contains(lendForm.getBank())) {
            lendTransBo.setBizSupport(BizSupportEnum.LEND);
            if (StringUtils.isBlank(lendTransBo.getLendProcess().getApplyNo())) {
                String applyNo = sequenceUtil.getSeqNo(lendForm.getBank(), BizSupportEnum.LEND);
                lendTransBo.getLendProcess().setApplyNo(applyNo);
            }
        }

        if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(),lendTransBo)){
            //设置协议传输节点，衔接标准协议流程
            context.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.LEND.name());
            context.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
            context.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
        }

        return ProcessResult.builder()
                .processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
