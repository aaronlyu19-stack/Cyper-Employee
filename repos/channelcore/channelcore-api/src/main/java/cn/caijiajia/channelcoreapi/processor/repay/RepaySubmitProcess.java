package cn.caijiajia.channelcoreapi.processor.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialOrderBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.repay.RepaySubmitService;
import cn.caijiajia.channelcoreapi.service.repay.RepayTrialApplyService;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

/**
 * 还款提交
 * 还款试算、还款提交、启动异步流程
 * @author: wuqingwu
 * @create: 2025/02/13 19:25
 */
@Service
public class RepaySubmitProcess extends BaseRepaySubmitProcess{

    @Autowired
    private RepayTrialApplyService repayTrialApplyService;
    @Autowired
    private RepaySubmitService repaySubmitService;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    @Qualifier("repayApplySubmitExecutor")
    private ThreadPoolTaskExecutor repayApplySubmitExecutor;

    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        super.loadCheck(bizData);
        RepaySubmitBO repaySubmitBO = bizData.getRepaySubmitBO();
        StageOrderBO stageOrderBO = bizData.getStageOrderBO();
        final RepayConfig repayConfig = bizData.getRepayConfig();
        // 还款试算
        RepaySubmitProcess proxy = (RepaySubmitProcess) AopContext.currentProxy();
        final RepayTrialOrderBO repayTrialOrderBO = proxy.repayTrial(repaySubmitBO, stageOrderBO);
        // 还款金额校验
        if (Indicator.isTrue(repayConfig.getRepayAmountVerificationEnabled())) {
            ValidateUtil.checkArgument(repayTrialOrderBO.getRepayAmount().equals(repaySubmitBO.getRepayAmount()), ResponseEnum.REPAY_SUBMIT_ERROR, "还款金额不一致");
        }
        //还款提交
        repaySubmitService.repayApplySubmit(repaySubmitBO,repayTrialOrderBO);

        if(RepayStatusEnum.SUBMIT_SUCCESS != repaySubmitBO.getRepayStatus()){
            throw new ApiBizException(ResponseEnum.REPAY_SUBMIT_ERROR);
        }

        //发起异步流程
        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.REPAY_NOTICE.getMethod());
        ThreadUtil.execute(repayApplySubmitExecutor,
                () -> bizFlowService.runBizFlowV5(bizFlowKey, repaySubmitBO.getRepaySerial(), bizData, processContext.getFacts()),
                bizFlowKey);

        repaySubmitBO.setCode(ResponseEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    /**
     * 还款试算
     * @param repaySubmitBO 还款提交请求
     * @param stageOrderBO 还款分期
     * @return RepayTrialOrderBO
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_SUBMIT_TRIAL)
    public RepayTrialOrderBO repayTrial(@TrackingParam(method = "fillTrackingByRepaySubmitBO") RepaySubmitBO repaySubmitBO, StageOrderBO stageOrderBO) {
        RepayTrialApplyBO repayTrialApplyBO = RepayMapping.INSTANCE.convertRepayTrialApplyBO(repaySubmitBO);
        repayTrialApplyBO.setChannelRepayTrialSerial(repaySubmitBO.getRepaySerial());
        RepayTrialOrderBO repayTrialOrderBO = repayTrialApplyService.repayTrial(repayTrialApplyBO, stageOrderBO);
        if(repayTrialOrderBO == null){
            throw new ApiBizException(ResponseEnum.REPAY_TRIAL_ERROR);
        }
        return repayTrialOrderBO;
    }

    @Override
    public String getName() {
        return "还款提交";
    }
}
