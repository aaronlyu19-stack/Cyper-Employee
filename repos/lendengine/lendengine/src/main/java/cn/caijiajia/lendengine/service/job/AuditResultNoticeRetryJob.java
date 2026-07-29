package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Optional;

/**
 * 用户补发审核消息
 * <p>
 * 入参：订单号，多个用英文逗号隔开；
 *
 * @author 刘豪
 * @date 2024/10/29 14:23
 */
@Slf4j
@JobInfo(jobName = "auditResultNoticeRetryJob")
public class AuditResultNoticeRetryJob extends JobExecutor {

    private static final String SPLIT_ICON = ",";
    @Autowired
    private ILendApplyService lendApplyService;
    @Autowired
    private LendengineProducer lendengineProducer;
    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Override
    public JobResult execute(String externalData) {
        log.info("auditResultNoticeRetryJob start: recevied params {}", externalData);
        String[] split = externalData.split(SPLIT_ICON);
        for (String orderNo : split) {
            try {
                LendApply lendApply = lendApplyService.getByOrderNo(orderNo, false);
                if (lendApply == null) {
                    continue;
                }
                Map<String, Object> notifyParams = Maps.newHashMap();
                Optional<CardBo> lendCard =
                        Optional.ofNullable(lendBizCacheProxyService.safetyLendCard(lendApply.getBizSerial(),
                                lendApply.getLendCardId()
                                , null));
                Optional<CardBo> repayCard =
                        Optional.ofNullable(lendBizCacheProxyService.safetyRepayCard(lendApply.getBizSerial(),
                                lendApply.getRepayCardId(), null));
                notifyParams.put("stage", lendApply.getStage());
                notifyParams.put("amount", lendApply.getLendAmount());
                notifyParams.put("lnRate", lendApply.getLendFeeRate());
                notifyParams.put("annualFeeRate", lendApply.getLendFeeRate());
                notifyParams.put("lendSource", lendApply.getSource());
                notifyParams.put("auditResult", lendApply.getApplyStatus().name());
                notifyParams.put("uid", lendApply.getUid());
                notifyParams.put("bizSerial", lendApply.getBizSerial());
                notifyParams.put("lendCardNo", lendCard.map(CardBo::getCardNo).orElse(null));
                notifyParams.put("lendCardReservedPhone", lendCard.map(CardBo::getMobile).orElse(null));
                notifyParams.put("repayCardNo", repayCard.map(CardBo::getCardNo).orElse(null));
                notifyParams.put("repayCardReservedPhone", repayCard.map(CardBo::getMobile).orElse(null));
                notifyParams.put("stageOrderNo", orderNo);
                notifyParams.put("comUseType", lendApply.getLendPurpose());
                notifyParams.put("auditTime", lendApply.getUpdatedAt());
                lendengineProducer.sendLendAuditResult(notifyParams);
                log.info("auditResultNoticeRetryJob order {} end", orderNo);
            } catch (Exception e) {
                log.error("auditResultNoticeRetryJob have error", e);
            }
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
