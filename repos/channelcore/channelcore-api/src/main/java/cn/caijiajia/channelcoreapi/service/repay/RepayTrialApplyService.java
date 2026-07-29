package cn.caijiajia.channelcoreapi.service.repay;

import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayTrialResp;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.loan.OrderStatus;
import cn.caijiajia.channelcoreapi.constants.repay.RepayTrialStatusEnum;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.loan.StagePlanBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialRecordBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.repay.IRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.repository.RepayTrialRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 还款试算服务
 *
 * @author: wuqingwu
 * @create: 2025/02/10 17:05
 */
@Slf4j
@Service("apiRepayTrialApplyService")
public class RepayTrialApplyService {
    @Autowired
    private RepayCheckService repayCheckService;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private RepayPlanQueryService repayPlanQueryService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private RepayTrialRecordRepository repayTrialRecordRepository;
    @Autowired
    protected ChannelConfigService channelConfigService;

    /**
     * 还款试算幂等性处理
     *
     * @param channel            渠道
     * @param channelRepaySerial 还款试算流水号
     * @return RepayTrialRecordBO
     */
    public RepayTrialRecordBO checkRepayTrialIdempotent(String channel, String channelRepaySerial) {
        return repayTrialRecordRepository.queryByChannelSerialAndChannel(channelRepaySerial, channel);
    }

    /**
     * 还款试算
     *
     * @param repayTrialApplyBo 还款试算对象
     * @return RepayTrialResp
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_TRIAL_API, respFunction = "fillTrackingByRepayTrialResp")
    public RepayTrialResp repayTrial(@TrackingParam(method = "fillTrackingByRepayTrialApplyBO") RepayTrialApplyBO repayTrialApplyBo) {
        // 还款订单查询
        LendRecord lendRecordBO = lendRecordService.queryByChannelLoanIdAndChannel(repayTrialApplyBo.getChannelLoanId(), repayTrialApplyBo.getChannel());
        if (lendRecordBO == null) {
            throw new ApiBizException(ResponseEnum.REPAY_PLAN_NOT_EXIST);
        }
        StageOrderBO stageOrderBo = repayPlanQueryService.stageOrderQuery(lendRecordBO.getUid(), lendRecordBO.getOrderNo(), null);
        if (stageOrderBo == null) {
            throw new ApiBizException(ResponseEnum.REPAY_PLAN_NOT_EXIST);
        }
        repayTrialApplyBo.setUid(lendRecordBO.getUid());
        repayTrialApplyBo.setCuid(lendRecordBO.getCuid());
        repayTrialApplyBo.setOrderNo(lendRecordBO.getOrderNo());
        repayTrialApplyBo.setChannelLoanId(lendRecordBO.getChannelLoanId());
        //获取配置
        RepayConfig repayConfig = channelConfigService.getRepayConfig(repayTrialApplyBo.getChannel());
        // 计算还款期数
        List<Integer> stages = Optional.ofNullable(repayTrialApplyBo.getStages()).orElse(Lists.newArrayList());
        if (Indicator.isTrue(repayTrialApplyBo.getEarlySettle())) {
            stages = stageOrderBo.getStagePlanBos().stream().filter(stagePlanBO -> stagePlanBO.getUnpaidAmount() > 0).map(StagePlanBO::getStageNo).collect(Collectors.toList());
        }
        repayTrialApplyBo.setStages(stages);
        //试算处理
        RepayTrialOrderBO repayTrialOrderBO = this.dealTrial(repayTrialApplyBo, stageOrderBo, repayConfig);
        //返回映射
        return RespUtil.createSuccessResp(RepayMapping.INSTANCE.convertRepayTrialResp(repayTrialOrderBO, stageOrderBo));
    }

    /**
     * 还款试算处理
     * 1. 还款校验
     * 2. 还款试算
     *
     * @param repayTrialApplyBo 还款试算对象
     * @param stageOrderBo      还款订单对象
     * @param repayConfig       还款配置
     * @return RepayTrialOrderBO
     */
    public RepayTrialOrderBO dealTrial(RepayTrialApplyBO repayTrialApplyBo, StageOrderBO stageOrderBo, RepayConfig repayConfig) {
        final RepayCheckResultBO repayCheckResultBO = this.repayTrailCheck(repayTrialApplyBo, stageOrderBo, repayConfig);
        if (repayCheckResultBO != null && !BooleanUtils.isTrue(repayCheckResultBO.getCheckResult())) {
            this.saveRepayTrialRecord(repayTrialApplyBo, stageOrderBo, RepayTrialStatusEnum.FAILED, ResponseEnum.REPAY_CHECK_NOT_PASS, repayCheckResultBO.getMsg());
            return RepayMapping.INSTANCE.convertRepayTrialOrderBO(repayCheckResultBO);
        }
        //还款试算及保存试算记录
        RepayTrialApplyService proxy = (RepayTrialApplyService) AopContext.currentProxy();
        return proxy.repayTrial(repayTrialApplyBo, stageOrderBo);
    }

    /**
     * 还款试算校验
     *
     * @param repayTrialApplyBo 还款试算对象
     * @param stageOrderBo      还款订单
     * @param repayConfig       还款配置
     * @return RepayCheckResultBO
     */
    public RepayCheckResultBO repayTrailCheck(RepayTrialApplyBO repayTrialApplyBo, StageOrderBO stageOrderBo, RepayConfig repayConfig) {
        // 校验订单状态
        if (!OrderStatus.isLending(stageOrderBo.getOrderStatus())) {
            return RepayCheckResultBO.notPass(ResponseEnum.REPAY_CHECK_NOT_PASS, "订单状态异常");
        }
        RepayTrialApplyService proxy = (RepayTrialApplyService) AopContext.currentProxy();
        //资产车间前置校验
        RepayCheckResultBO channelCheckResult = proxy.repayTrialChanelCheck(repayTrialApplyBo, stageOrderBo, repayConfig);
        if (channelCheckResult != null && !BooleanUtils.isTrue(channelCheckResult.getCheckResult())) {
            return channelCheckResult;
        }
        //repayfront还款校验
        RepayCheckResultBO loanCheckResult = proxy.repayTrialLoanCheck(repayTrialApplyBo, stageOrderBo, repayConfig);
        if (loanCheckResult != null) {
            return loanCheckResult;
        }
        return null;
    }

    /**
     * 渠道维度还款检查-还款试算场景
     *
     * @param stageOrderBo      订单信息
     * @param repayTrialApplyBo 还款试算对象
     * @param repayConfig       还款配置
     * @return 检查结果
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_TRIAL_API_CHECK, respFunction = "fillTrackingByRepayCheckResultBO")
    public RepayCheckResultBO repayTrialChanelCheck(@TrackingParam(method = "fillTrackingByRepayTrialApplyBO") RepayTrialApplyBO repayTrialApplyBo, StageOrderBO stageOrderBo, RepayConfig repayConfig) {
        return repayCheckService.repayChanelCheck(stageOrderBo, repayTrialApplyBo.getStages(), repayConfig);
    }

    /**
     * 账务维度还款检查，调用repayfront进行检查-借款试算场景
     *
     * @param repayTrialApplyBo 还款试算对象
     * @param stageOrderBO      订单信息
     * @return 检查结果
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_TRIAL_REPAY_FRONT_CHECK, respFunction = "fillTrackingByRepayCheckResultBO")
    public RepayCheckResultBO repayTrialLoanCheck(@TrackingParam(method = "fillTrackingByRepayTrialApplyBO") RepayTrialApplyBO repayTrialApplyBo, StageOrderBO stageOrderBO, RepayConfig repayConfig) {
        return repayCheckService.repayLoanCheck(repayTrialApplyBo.getChannelRepayTrialSerial(), stageOrderBO, repayConfig, repayTrialApplyBo.getStages());
    }

    /**
     * 保存还款试算记录
     *
     * @param repayTrialApplyBO    还款试算对象
     * @param stageOrderBO         还款订单对象
     * @param repayTrialStatusEnum 还款试算状态
     * @param code                 响应码
     * @param message              响应信息
     */
    public void saveRepayTrialRecord(RepayTrialApplyBO repayTrialApplyBO, StageOrderBO stageOrderBO, RepayTrialStatusEnum repayTrialStatusEnum, ResponseEnum code, String message) {
        RepayTrialRecordBO repayTrialRecordBO = new RepayTrialRecordBO()
                .setChannelRepayTrialSerial(repayTrialApplyBO.getChannelRepayTrialSerial())
                .setChannel(repayTrialApplyBO.getChannel())
                .setCuid(repayTrialApplyBO.getCuid())
                .setUid(repayTrialApplyBO.getUid())
                .setChannelLoanId(repayTrialApplyBO.getChannelLoanId())
                .setOrderNo(repayTrialApplyBO.getOrderNo())
                .setStages(repayTrialApplyBO.getStages())
                .setBank(stageOrderBO.getAssetBank())
                .setAssetId(stageOrderBO.getAssetId())
                .setRepayTrialStatus(repayTrialStatusEnum.name())
                .setCode(code)
                .setMessage(code.getMsg() + "-" + message);
        repayTrialRecordRepository.save(repayTrialRecordBO);
    }

    /**
     * 还款试算及保存试算记录
     *
     * @param repayTrialApplyBo 试算请求对象
     * @param stageOrderBo      订单信息
     * @return 试算结果
     */
    @Tracking(trackingNode = TrackingNode.API_REPAY_TRIAL_TRIAL, respFunction = "fillTrackingByRepayTrialOrderBO")
    public RepayTrialOrderBO repayTrial(@TrackingParam(method = "fillTrackingByRepayTrialApplyBO") RepayTrialApplyBO repayTrialApplyBo, StageOrderBO stageOrderBo) {
        try {
            IRepayEngineDelegator repayEngineDelegator = delegatorFactory.getRepayEngineDelegator();
            RepayTrialOrderBO repayTrialOrderBO = repayEngineDelegator.repayTrial(repayTrialApplyBo.getChannelRepayTrialSerial(), stageOrderBo, repayTrialApplyBo.getStages());
            if (repayTrialOrderBO == null || repayTrialOrderBO.getRepayAmount() == null) {
                repayTrialOrderBO = (RepayTrialOrderBO) new RepayTrialOrderBO().setCode(ResponseEnum.REPAY_TRIAL_ERROR).setMsg(ResponseEnum.REPAY_TRIAL_ERROR.getMsg());
                this.saveRepayTrialRecord(repayTrialApplyBo, stageOrderBo, RepayTrialStatusEnum.FAILED, ResponseEnum.REPAY_TRIAL_ERROR, ResponseEnum.REPAY_TRIAL_ERROR.getMsg());
            } else {
                repayTrialOrderBO.setCode(ResponseEnum.SUCCESS).setMsg(ResponseEnum.SUCCESS.getMsg());
                this.saveRepayTrialRecord(repayTrialApplyBo, stageOrderBo, RepayTrialStatusEnum.SUCCESS, ResponseEnum.SUCCESS, "还款试算成功");
            }
            return repayTrialOrderBO;
        } catch (Exception e) {
            log.warn("repayTrial error", e);
            this.saveRepayTrialRecord(repayTrialApplyBo, stageOrderBo, RepayTrialStatusEnum.FAILED, ResponseEnum.REPAY_TRIAL_ERROR, e.getMessage());
            return (RepayTrialOrderBO) new RepayTrialOrderBO().setCode(ResponseEnum.REPAY_TRIAL_ERROR).setMsg(e.getMessage());
        }
    }

}
