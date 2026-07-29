package cn.caijiajia.channelcoreapi.processor.credit.apply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountCheckService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 单笔单批授信申请
 *
 * @author liuchenglong
 * @date 2025-05-06 18:01
 */
@Service
public class SingleBatchCreditApply extends BaseProcess<CreditApplyContext> {
    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private RiskAccountCheckService riskAccountCheckService;
    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    @Qualifier("creditApplySubmitExecutor")
    private ThreadPoolTaskExecutor creditApplySubmitExecutor;
    @Autowired
    private BizFlowService bizFlowService;

    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        final String channel = creditApplyContext.getChannel();
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();
        final String uid = creditApplyBO.getUid();
        RiskAccountLimitBO riskAccountLimit = riskAccountService.queryRiskAccountLimit(channel, uid);
        RiskAccountCheckResultBO riskAccountCheckResultBO = riskAccountCheckService.checkRiskAccount(riskAccountLimit);
        boolean riskAccountCheckNotPass = riskAccountCheckResultBO.isNotPass()
                && (Objects.equals(riskAccountCheckResultBO.getCode(), ResponseEnum.CREDIT_ACCOUNT_FROZEN)
                || Objects.equals(riskAccountCheckResultBO.getCode(), ResponseEnum.CREDIT_ACCOUNT_BLOCKED));
        if (riskAccountCheckNotPass) {
            // 账户冻结 || 账户被管制，做授信失败处理
            creditApplyService.makeCreditFail(creditApplyBO, riskAccountCheckResultBO.getCode(), riskAccountCheckResultBO.getMsg());
            return createSuccessProcessResult();
        }
        Integer riskAvailableAcl = riskAccountLimit.getRiskAvailableAcl();
        // 可用额度小于授信申请额度
        if (riskAvailableAcl < creditApplyBO.getAmount()) {
            // 做授信失败处理
            creditApplyService.makeCreditFail(creditApplyBO, ResponseEnum.CREDIT_LIMIT_NOT_ENOUGH, ResponseEnum.CREDIT_LIMIT_NOT_ENOUGH.getMsg());
            return createSuccessProcessResult();
        }
        // 可用额度大于等于授信申请额度
        creditApplyService.singleBatchCreditDirectSuccess(creditApplyBO);
        // 异步拉起补件流程
        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get("creditSupplement");
        ThreadUtil.execute(creditApplySubmitExecutor,
                () -> bizFlowService.runBizFlowV5(bizFlowKey, creditApplyBO.getLawId(), creditApplyContext, null),
                bizFlowKey);
        return createSuccessProcessResult();
    }

    @Override
    protected void handException(ProcessContext<CreditApplyContext> processContext, CreditApplyContext bizData, Exception exception) {
        processContext.getFacts().put(BizFactConstant.END_FLAG.getCode(), Indicator.Y.name());
    }

    @Override
    public String getName() {
        return "单笔单批授信申请";
    }
}
