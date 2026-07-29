package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 福琪还款计划MQprocess
 *
 * @Author wh
 * @Date 2019-09-08 20:55
 * @Version 1.0
 **/
@Slf4j
@Component
public class FuqiRepayPlanPushMqProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private StageService stageService;

    @Autowired
    private BankDockingProducer bankDockingProducer;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;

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
            List<StagePlan> stagePlanList = stageService.queryStagePlansByStageOrderNo(lendForm.getStageOrderNo());
            List<BankStagePlanBo> bankStagePlanBoList = buildBankStagePlanBoList(stagePlanList);
            sendBankRepayDateMsg(lendForm, bankStagePlanBoList);
        } catch (Exception e) {
            log.warn("推送还款计划失败", e);
            return createPausedProcessResult("推送还款计划失败");
        }
        //需要在借款成功后生成担保协议的资方，新启动process。生成担保协议
        Map<String, String> lendSuccessGenContractMap = configs.getLendSuccessGenContractMap();
        if (!MapUtils.isEmpty(lendSuccessGenContractMap)
                && lendSuccessGenContractMap.containsKey(lendTransBo.getBank())) {
            // 新配置
            String needBizFlow = lendSuccessGenContractMap.get(lendTransBo.getBank());

            if (!StringUtils.isBlank(needBizFlow)) {
                String bizSerial = String.join("_", lendForm.getStageOrderNo(), needBizFlow);
                bizFlowFactory.createBizFlow(needBizFlow, bizSerial, Maps.newHashMap(), lendTransBo);
            }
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
                    .repayDate(new DateTime(stagePlan.getRepayDate().getTime()).plusDays(-1).toDate())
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
