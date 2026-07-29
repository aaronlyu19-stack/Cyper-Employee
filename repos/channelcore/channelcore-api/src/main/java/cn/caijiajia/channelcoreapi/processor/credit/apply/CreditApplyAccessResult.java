package cn.caijiajia.channelcoreapi.processor.credit.apply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyExtendFacts;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import cn.caijiajia.channelcoreapi.processor.credit.BaseCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 进件撞库结果处理
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class CreditApplyAccessResult extends BaseCreditApplyProcess {

    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    @Qualifier("creditApplySubmitExecutor")
    private ThreadPoolTaskExecutor creditApplySubmitExecutor;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;


    /**
     * 1.处理撞库结果
     * 2.更新进件记录
     * 3.转换进件出参
     * 4.发起异步处理流程
     *
     * @param processContext     业务上下文
     * @param creditApplyContext 进件上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        // 处理撞库结果,转换进件出参
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        final AccessBO accessBO = creditApplyContext.getAccessBO();
        this.setAccessResult(creditApplyBO, accessBO);
        // 更新进件记录
        creditApplyService.updateApplyRecord(creditApplyBO);
        // 发起异步流程
        if (CreditApplyStatus.PRE_PROCESSING.equals(creditApplyBO.getCreditApplyStatus())) {
            String bizKeyFlow = channelApiConfigs.getBizFlowKeyMapping().get(Method.CREDIT_SUBMIT.getMethod());
            ThreadUtil.execute(creditApplySubmitExecutor,
                    () -> bizFlowService.runBizFlowV5(bizKeyFlow, creditApplyBO.getLawId(), creditApplyContext, processContext.getFacts()),
                    Method.CREDIT_SUBMIT.getMethod());
        }

        return createSuccessProcessResult();
    }

    /**
     * 转换进件出参
     *
     * @param creditApplyBO 进件入参
     * @param accessBO      撞库出参
     * @return CreditApplyOutBO
     */
    private void setAccessResult(CreditApplyBO creditApplyBO, AccessBO accessBO) {
        // 进件撞库失败
        if (accessBO == null || !AccessStatus.ACCEPTED.equals(accessBO.getAccessStatus())) {
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL);
            creditApplyBO.setCode(ResponseEnum.CREDIT_ACCESS_RISK_REJECT);
            creditApplyBO.setMsg(Optional.ofNullable(accessBO).map(AccessBO::getMsg).orElse(ResponseEnum.CREDIT_ACCESS_RISK_REJECT.getMsg()));
        } else {
            creditApplyBO.setCreditApplyStatus(CreditApplyStatus.PRE_PROCESSING);
            creditApplyBO.setCode(ResponseEnum.SUCCESS);
            creditApplyBO.setMsg(CreditApplyStatus.PRE_PROCESSING.getMessage());
            // 透传撞库扩展参数
            final RiskAccessBO riskAccessBO = accessBO.getRiskAccessBO();
            if (riskAccessBO != null && riskAccessBO.getOuts() != null) {
                final CreditApplyExtendFacts creditApplyExtendFacts = Optional.ofNullable(creditApplyBO.getCreditApplyExtendFacts()).orElse(new CreditApplyExtendFacts());
                creditApplyExtendFacts.setIfSwapIn(riskAccessBO.getOuts().getIfSwapIn());
                creditApplyBO.setCreditApplyExtendFacts(creditApplyExtendFacts);
            }
        }

    }


    @Override
    public String getName() {
        return "进件撞库结果处理";
    }
}
