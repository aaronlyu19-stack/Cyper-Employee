package cn.caijiajia.channelcoreapi.service.repay.personalized;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.repay.RepayExtendInfo;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanNoticeBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.RepayNoticeService;
import cn.caijiajia.channelcoreapi.service.repay.RepayPlanService;
import cn.caijiajia.channelcoreapi.service.repay.RepaySubmitService;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 拍拍贷个性化通知服务实现类
 *
 * @author liuchenglong
 * @date 2025-07-22 12:10
 */
@Slf4j
@Service
public class XYKJRepayNoticeServiceImpl implements IRepayPersonalizedNoticeService {
    @Autowired
    private RepayNoticeService repayNoticeService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    protected RepaySubmitService repaySubmitService;
    /**
     * 还款结果通知查询
     */
    private static final String REPAY_NOTIFY_QUERY = "xykj.repay.notify.query";

    private static final String XYKJ = "XYKJ";


    @Override
    public List<String> supportChannels() {
        return Collections.singletonList(XYKJ);
    }

    @Override
    public boolean repayNotice(RepayRecordBO repayRecord, RepayConfig repayConfig) {
        RepayExtendInfo extendInfo = ObjectUtils.defaultIfNull(repayRecord.getRepayInfo(), new RepayExtendInfo());
        // 还款结果通知
        repayResultNotice(repayRecord, repayConfig, extendInfo);
        // 还款计划通知
        repayPlanNoticeIfNecessary(repayRecord, repayConfig, extendInfo);
        // 更新通知结果
        repayRecord.setRepayInfo(extendInfo);
        repaySubmitService.repayUpdate(repayRecord);
        // 推送成功
        return Indicator.isTrue(extendInfo.getRepayResultNoticeApplySuccess())
                && Indicator.isTrue(extendInfo.getRepayResultNoticeSuccess())
                && Indicator.isTrue(extendInfo.getRepayPlanNoticeSuccess());
    }

    private void repayResultNotice(RepayRecordBO repayRecord, RepayConfig repayConfig, RepayExtendInfo extendInfo) {
        // 还款结果通知申请成功 且 还款结果通知成功，不做处理
        if (Indicator.isTrue(extendInfo.getRepayResultNoticeApplySuccess()) && Indicator.isTrue(extendInfo.getRepayResultNoticeSuccess())) {
            return;
        }
        try {
            // 还款结果通知申请未成功过，需要申请
            if (!Indicator.isTrue(extendInfo.getRepayResultNoticeApplySuccess())) {
                // 设置还款结果通知流水号
                String repayNotifySerial = IDUtils.genUUID();
                repaySubmitService.updateRepayNotifySerial(repayRecord.getId(), repayNotifySerial);
                repayRecord.setRepayNotifySerial(repayNotifySerial);
                // 还款结果通知申请未成功
                boolean repayResultApplySuccess = repayNoticeService.repayResultNotify(repayRecord, repayConfig);
                extendInfo.setRepayResultNoticeApplySuccess(repayResultApplySuccess ? Indicator.Y : Indicator.N);
                if (!repayResultApplySuccess) {
                    // 还款结果通知申请响应失败，返回；等待下次重试
                    return;
                }
            }

            // 还款结果通知查询未成功，执行查询操作
            if (!Indicator.isTrue(extendInfo.getRepayResultNoticeSuccess())) {
                repayConfig.setRepayResultNotifyUrl(REPAY_NOTIFY_QUERY);
                boolean repayResultQuerySuccess = repayNoticeService.repayResultNotify(repayRecord, repayConfig);
                extendInfo.setRepayResultNoticeSuccess(repayResultQuerySuccess ? Indicator.Y : Indicator.N);
                if (Objects.equals(ChannelGwStatus.FAIL, extendInfo.getRepayResultNoticeStatus())) {
                    // 通知失败的，重置申请结果，以便下次重试，重新执行申请
                    extendInfo.setRepayResultNoticeApplySuccess(Indicator.N);
                }
            }

        } catch (Exception e) {
            log.error("还款结果通知渠道方失败，repaySerial:{}", repayRecord.getRepaySerial(), e);
        }
    }

    private void repayPlanNoticeIfNecessary(RepayRecordBO repayRecord, RepayConfig repayConfig, RepayExtendInfo extendInfo) {
        // 还款结果通知未成功 或者 还款计划通知已经成功，立即返回不继续处理
        if (!Indicator.isTrue(extendInfo.getRepayResultNoticeSuccess()) || Indicator.isTrue(extendInfo.getRepayPlanNoticeSuccess())) {
            return;
        }
        try {
            boolean repayPlanNotifySuccess = repayPlanNotify(repayRecord, repayConfig);
            extendInfo.setRepayPlanNoticeSuccess(repayPlanNotifySuccess ? Indicator.Y : Indicator.N);
        } catch (Exception e) {
            log.error("还款计划通知渠道方失败，repaySerial:{}", repayRecord.getRepaySerial(), e);
        }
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
