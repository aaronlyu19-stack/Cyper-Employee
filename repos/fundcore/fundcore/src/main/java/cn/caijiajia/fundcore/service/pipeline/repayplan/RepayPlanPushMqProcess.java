package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ConfigsService;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 还款计划推送MQprocess
 *
 * @Author wangjingyuan
 * @Date 2019-04-16 20:55
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_SYNC_REPAY_PLAN)
public class RepayPlanPushMqProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private StageService stageService;

    @Autowired
    private BankDockingProducer bankDockingProducer;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private LendLogService lendLogService;
    @Autowired
    private ContractTransitService contractTransitService;

    @Autowired
    private ConfigsService configsService;

    /**
     * 借款成功
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        try {
            boolean useLoanCorePlan = configsService.useLoanCorePlan(lendForm.getBank(), lendForm.getAssetId());
            if (!BankEnum.YGXJCFC.name().equals(lendForm.getBank())
                    && !useLoanCorePlan) {
                List<StagePlan> stagePlanList = stageService.queryStagePlansByStageOrderNo(lendForm.getStageOrderNo());
                List<BankStagePlanBo> bankStagePlanBoList = buildBankStagePlanBoList(stagePlanList);
                sendBankRepayDateMsg(lendForm, bankStagePlanBoList);
            }
            // 发送放款成功消息
            lendLogService.sendLendSuccessMessage(lendForm.getStageOrderNo(), lendForm.getBank());
        } catch (Exception e) {
            log.warn("推送还款计划失败", e);
            return createPausedProcessResult("推送还款计划失败");
        }

        //需要在借款成功后生成担保协议的资方，新启动process。生成担保协议
        if (contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(), lendTransBo)) {
            //设置协议传输节点，衔接标准协议流程
            processContext.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.LEND.name());
            processContext.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.AFTER);
            processContext.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
            return createSuccessProcessResult();
        }
        Map<String, String> lendSuccessGenContractMap = configs.getLendSuccessGenContractMap();
        if (!MapUtils.isEmpty(lendSuccessGenContractMap)
                && lendSuccessGenContractMap.containsKey(lendTransBo.getBank())) {
            // 新配置
            String needBizFlow = lendSuccessGenContractMap.get(lendTransBo.getBank());

            // 创建文件上传决策流，触发文件上传业务流
            if (!StringUtils.isBlank(needBizFlow)) {
                String bizSerial = String.join("_", lendForm.getStageOrderNo(), needBizFlow);
                bizFlowFactory.createBizFlow(needBizFlow, bizSerial, Maps.newHashMap(), lendTransBo);
            }

            return createSuccessProcessResult();
        }

        // 兼容 中信老逻辑
        List<String> needgenWarrContract = configs.getNeedgenWarrContract();
        if (!CollectionUtils.isEmpty(needgenWarrContract)
                && needgenWarrContract.contains(lendTransBo.getBank())) {

            bizFlowFactory.createBizFlow("fundcore_esign_push", lendForm.getStageOrderNo() + "_fundcore_esign_push", Maps.newHashMap(), lendTransBo);
        }

        return createSuccessProcessResult();
    }

    /**
     * 根据还款计划构造MQ消息内容
     *
     * @param stagePlanList
     * @return
     */
    private List<BankStagePlanBo> buildBankStagePlanBoList(List<StagePlan> stagePlanList) {
        List<BankStagePlanBo> bankStagePlanBoList = Lists.newArrayList();
        for (StagePlan stagePlan : stagePlanList) {
            bankStagePlanBoList.add(BankStagePlanBo.builder()
                    .stageNo(stagePlan.getStageNo())
                    .stageOrderNo(stagePlan.getStageOrderNo())
                    .repayDate(stagePlan.getRepayDate())
                    .build());
        }
        return bankStagePlanBoList;
    }

    /**
     * 推送MQ消息
     *
     * @param lendForm
     * @param bankStagePlanBoList
     */
    private void sendBankRepayDateMsg(LendForm lendForm, List<BankStagePlanBo> bankStagePlanBoList) {
        BankStageOrderBo bankStageOrderBo = BankStageOrderBo.builder()
                .orderNo(lendForm.getStageOrderNo())
                .uid(lendForm.getUid())
                .bank(lendForm.getBank())
                .stagePlans(bankStagePlanBoList)
                .build();
        log.info("repayDateMsg内容为：{}", bankStageOrderBo);
        bankDockingProducer.sendBankRepayDateMsg(bankStageOrderBo);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
