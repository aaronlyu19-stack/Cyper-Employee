package cn.caijiajia.channelcoreapi.processor.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayExtendInfo;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanNoticeBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.RepayNoticeService;
import cn.caijiajia.channelcoreapi.service.repay.RepayPlanService;
import cn.caijiajia.channelcoreapi.service.repay.RepayResultService;
import cn.caijiajia.channelcoreapi.service.repay.personalized.IRepayPersonalizedNoticeService;
import cn.caijiajia.channelcoreapi.service.repay.personalized.RepayPersonalizedDecision;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 还款结果通知
 *
 * @author: wuqingwu
 * @create: 2025/02/13 19:27
 */
@Slf4j
@Service
public class RepayResultNoticeProcess extends BaseRepaySubmitProcess {

    @Autowired
    private RepayNoticeService repayNoticeService;
    @Autowired
    private RepayResultService repayResultService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private RepayPersonalizedDecision repayPersonalizedDecision;

    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        List<RepayRecordBO> repayRecordBOList = repaySubmitService.queryListRepayRecordByRepaySerial(bizData.getRepaySerial());
        //数禾内部事件通知。暂定有且只有条还款记录时进行通知事件。在非API发起的还款可能存在多笔订单打包还款，会有多条记录(re的结果消息处理时)
        if (repayRecordBOList.size() == 1) {
            RepayRecordBO repayRecordBO = repayRecordBOList.get(0);
            RepayQueryResultBO repayQueryResultBO = repayResultService.queryApplyResult(repayRecordBO);
            StageOrderBO stageOrderBO = repayPlanQueryService.stageOrderQuery(repayRecordBO.getUid(), repayRecordBO.getOrderNo(), repayRecordBO.getStages());
            repayNoticeService.repayEventNotice(repayRecordBO, stageOrderBO, repayQueryResultBO);
        }
        boolean existPushFail = false;

        for (RepayRecordBO repayRecord : repayRecordBOList) {
            // 还款配置获取
            RepayConfig repayConfig = getRepayConfig(repayRecord);
            IRepayPersonalizedNoticeService repayPersonalizedNotice = repayPersonalizedDecision.fetchRepayPersonalizedNotice(repayRecord.getChannel());
            boolean noticeSuccess = repayPersonalizedNotice == null ? repayNotice(repayRecord, repayConfig) : repayPersonalizedNotice.repayNotice(repayRecord, repayConfig);
            if (!noticeSuccess) {
                existPushFail = true;
            }
        }
        if (existPushFail) {
            return createPausedProcessResult("还款通知渠道方失败-重试");
        }
        return createSuccessProcessResult();
    }

    /**
     * 获取还款配置
     *
     * @param repayRecordBOList 还款记录
     * @return 还款配置
     */
    private RepayConfig getRepayConfig(List<RepayRecordBO> repayRecordBOList) {
        if (CollectionUtils.isEmpty(repayRecordBOList)
                || repayRecordBOList.get(0) == null
                || StringUtils.isBlank(repayRecordBOList.get(0).getChannel())) {
            return new RepayConfig();
        }
        return channelConfigService.getRepayConfig(repayRecordBOList.get(0).getChannel());
    }

    /**
     * 获取还款配置
     *
     * @param repayRecordBO 还款记录
     * @return 还款配置
     */
    private RepayConfig getRepayConfig(RepayRecordBO repayRecordBO) {
        if (repayRecordBO == null
                || StringUtils.isBlank(repayRecordBO.getChannel())) {
            return new RepayConfig();
        }
        return channelConfigService.getRepayConfig(repayRecordBO.getChannel());
    }

    /**
     * 还款结果通知渠道方
     *
     * @param repayRecord 还款纪录
     * @param repayConfig 还款配置
     * @return true-全部推送成功，false-存在推送失败
     */
    private boolean repayNotice(RepayRecordBO repayRecord, RepayConfig repayConfig) {
        RepayExtendInfo extendInfo = ObjectUtils.defaultIfNull(repayRecord.getRepayInfo(), new RepayExtendInfo());
        // 还款结果通知渠道方成功
        boolean repayResultNotifySuccess = false;
        // 还款计划推送渠道方成功
        boolean repayPlanNotifySuccess = false;
        // 是否全部推送成功
        boolean allPushSuccess = true;

        if (!Indicator.isTrue(extendInfo.getRepayResultNoticeSuccess())) {
            try {
                // 还款结果未通知成功过，需要通知渠道方
                repayResultNotifySuccess = repayNoticeService.repayResultNotify(repayRecord, repayConfig);
                extendInfo.setRepayResultNoticeSuccess(repayResultNotifySuccess ? Indicator.Y : Indicator.N);
                if (!repayResultNotifySuccess) {
                    allPushSuccess = false;
                }
            } catch (Exception e) {
                log.error("还款结果通知渠道方失败，repaySerial:{}", repayRecord.getRepaySerial(), e);
                allPushSuccess = false;
            }
        }

        if (!Indicator.isTrue(extendInfo.getRepayPlanNoticeSuccess())) {
            try {
                // 还款计划未通知成功过，需要推送渠道方
                repayPlanNotifySuccess = repayPlanNotify(repayRecord, repayConfig);
                extendInfo.setRepayPlanNoticeSuccess(repayPlanNotifySuccess ? Indicator.Y : Indicator.N);
                if (!repayPlanNotifySuccess) {
                    allPushSuccess = false;
                }
            } catch (Exception e) {
                log.error("还款计划通知渠道方失败，repaySerial:{}", repayRecord.getRepaySerial(), e);
                allPushSuccess = false;
            }
        }

        if (repayResultNotifySuccess || repayPlanNotifySuccess) {
            // 推送成功，更新扩展信息
            repayRecord.setRepayInfo(extendInfo);
            repaySubmitService.repayUpdate(repayRecord);
        }

        return allPushSuccess;
    }


    @Override
    public String getName() {
        return "还款结果通知";
    }

    /**
     * 是否重试
     * 目前bizflow无法获取是否最后一次重试,如果使用bziflow自带的重试,最后一次执行完之后会自动中断bizflow,导致业务数据仍然处理中
     * 需要业务系统判断是否重试,bizflow配置一直重试,直到业务系统判断不需要重试再中断
     * 节点自定义重试配置,调度任务每分钟重试一次,重试半小时后指定次数后自动退出
     *
     * @param processContext 业务流上下文
     * @param bizData        业务数据
     * @param exception      异常
     * @return 是否重试
     */
    @Override
    protected boolean retryOnException(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData, Exception exception) {
        return true;
    }

    @Override
    protected void handException(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData, Exception exception) {

    }

    private boolean repayPlanNotify(RepayRecordBO repayRecord, RepayConfig repayConfig) {
        String repayPlanNotifyUrl = repayConfig.getRepayPlanNotify();
        if (StringUtils.isBlank(repayPlanNotifyUrl)) {
            return true;
        }
        RepayPlanNoticeBO repayPlanNoticeBO = RepayMapping.INSTANCE.convertRepayPlanNoticeBO(repayRecord);
        LendRecord lendRecord = lendRecordService.queryByChannelLoanIdAndChannel(repayRecord.getChannelLoanId(), repayRecord.getChannel());
        repayPlanNoticeBO.setLendSerial(Optional.ofNullable(lendRecord).map(LendRecord::getLendSerial).orElse(null));
        BaseChannelGwResult baseFundGwResult = repayPlanService.repayPlanNotice(repayPlanNotifyUrl, repayPlanNoticeBO);
        return baseFundGwResult != null && ChannelGwStatus.SUCCESS.equals(baseFundGwResult.getStatus());
    }
}
