package cn.caijiajia.channelcoreapi.processor.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.loan.StagePlanBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.service.repay.RepayCheckService;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 还款检查处理
 * 渠道维度、账务维度校验
 *
 * @author wuqingwu
 * @create 2025/02/13 19:20
 */
@Service
public class RepayPreCheckProcess extends BaseRepaySubmitProcess {

    @Autowired
    private RepayCheckService repayCheckService;

    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        final RepaySubmitBO repaySubmitBO = bizData.getRepaySubmitBO();
        StageOrderBO stageOrderBO = bizData.getStageOrderBO();
        // 计算还款期数
        List<Integer> stages = Optional.ofNullable(repaySubmitBO.getStages()).orElse(Lists.newArrayList());
        if (Indicator.isTrue(repaySubmitBO.getEarlySettle())) {
            stages = stageOrderBO.getStagePlanBos().stream().filter(stagePlanBO -> stagePlanBO.getUnpaidAmount() > 0).map(StagePlanBO::getStageNo).collect(Collectors.toList());
        }
        repaySubmitBO.setStages(stages);
        //获取配置
        RepayConfig repayConfig = channelConfigService.getRepayConfig(bizData.getChannel());
        bizData.setRepayConfig(repayConfig);
        RepayPreCheckProcess proxy = (RepayPreCheckProcess) AopContext.currentProxy();
        //渠道维度检查
        RepayCheckResultBO repayChanelCheckResult = proxy.repaySubmitChanelCheck(repaySubmitBO, stageOrderBO, repayConfig);
        resultCheck(repayChanelCheckResult);
        //账务维度检查
        RepayCheckResultBO repayLoanCheckResult = proxy.repaySubmitLoanCheck(repaySubmitBO, stageOrderBO, repayConfig);
        resultCheck(repayLoanCheckResult);
        // 最终过滤实际期数
        stageOrderBO.setStagePlanBos(stageOrderBO.getStagePlanBos().stream().filter(item -> repaySubmitBO.getStages().contains(item.getStageNo())).collect(Collectors.toList()));

        return createSuccessProcessResult();
    }

    /**
     * 渠道维度还款检查-还款提交场景
     *
     * @param stageOrderBo  订单信息
     * @param repaySubmitBO 还款对象
     * @param repayConfig   还款配置
     * @return 检查结果
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_SUBMIT_API_CHECK, respFunction = "fillTrackingByRepayCheckResultBO")
    public RepayCheckResultBO repaySubmitChanelCheck(@TrackingParam(method = "fillTrackingByRepaySubmitBO") RepaySubmitBO repaySubmitBO, StageOrderBO stageOrderBo, RepayConfig repayConfig) {
        return repayCheckService.repayChanelCheck(stageOrderBo, repaySubmitBO.getStages(), repayConfig);
    }

    /**
     * 账务维度还款检查，调用repayfront进行检查-还款提交场景
     *
     * @param repaySubmitBO 还款对象
     * @param stageOrderBO  订单信息
     * @return 检查结果
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_SUBMIT_REPAY_FRONT_CHECK, respFunction = "fillTrackingByRepayCheckResultBO")
    public RepayCheckResultBO repaySubmitLoanCheck(@TrackingParam(method = "fillTrackingByRepaySubmitBO") RepaySubmitBO repaySubmitBO, StageOrderBO stageOrderBO, RepayConfig repayConfig) {
        return repayCheckService.repayLoanCheck(repaySubmitBO.getRepaySerial(), stageOrderBO, repayConfig, repaySubmitBO.getStages());
    }

    /**
     * 检查结果处理
     *
     * @param repayChanelCheckResult 检查结果
     */
    private void resultCheck(RepayCheckResultBO repayChanelCheckResult) {
        if (BooleanUtils.isNotTrue(repayChanelCheckResult.getCheckResult())) {
            throw new ApiBizException(ResponseEnum.REPAY_CHECK_NOT_PASS.getCode(),
                    StringUtils.isNotBlank(repayChanelCheckResult.getMsg()) ? repayChanelCheckResult.getMsg() : ResponseEnum.REPAY_CHECK_NOT_PASS.getMsg());
        }
    }

    @Override
    public String getName() {
        return "还款检查处理";
    }
}
