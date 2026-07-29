package cn.caijiajia.payment.job;

import cn.caijiajia.payment.common.configuration.entity.CreditCardRepayMarketingBalanceAlertConfig.ChannelConfigItem;
import cn.caijiajia.payment.service.common.mail.AlertDelegator;
import cn.caijiajia.payment.service.paychannel.yqb.IYqbDelegator;
import cn.caijiajia.payment.service.paychannel.yqb.bo.resp.YqbMerchantAmountResp;
import cn.caijiajia.payment.service.paychannel.yqb.impl.YqbDelegatorImpl;
import cn.caijiajia.payment.service.paychannel.yqb.impl.YqbFunctions;
import cn.caijiajia.payment.util.MoneyUtil;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-04-30
 */
@Slf4j
@Service
@JobInfo(jobName = "marketingBalancePollingJob")
public class MarketingBalancePollingJob extends JobExecutor {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Resource(type = YqbDelegatorImpl.class)
    private IYqbDelegator yqbDelegator;

    @Autowired
    private YqbFunctions yqbFunctions;

    @Autowired
    private AlertDelegator alertDelegator;

    @Override
    public JobResult execute(String externalData) {
        YqbMerchantAmountResp resp;
        ChannelConfigItem config = yqbFunctions.getMarketingBalanceAlertConfig();
        try {
            resp = yqbDelegator.systemMerchantAmount();
        } catch (Exception e) {
            PAY_LOG.warn(e, "平安付营销池余额查询出现异常");
            sendEmail(config.getEmailAddressList(), config.getTitle(), "平安付营销池余额查询失败" + e.toString());
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        Long threshold = config.getMarketingBalanceThreshold();
        Long paymentAccountAmount = resp.getPaymentAccount();
        if (threshold == null || paymentAccountAmount == null || paymentAccountAmount < threshold) {
            sendEmail(config.getEmailAddressList(), config.getTitle(), buildEmailContent(config.getContent(), paymentAccountAmount, threshold));
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private String buildEmailContent(String content, Long paymentAccountAmount, Long threshold) {
        String marketingAmount = paymentAccountAmount == null ? "未获取到" : MoneyUtil.fenLong2YuanBigDecimal(paymentAccountAmount).toString() + "元";
        String thresholdStr = threshold == null ? "未获取到" : MoneyUtil.fenLong2YuanBigDecimal(threshold).toString() + "元";
        return String.format(content, marketingAmount, thresholdStr);
    }

    private void sendEmail(List<String> userEmails, String title, String content) {
        if (CollectionUtils.isEmpty(userEmails) || StringUtils.isBlank(title) || StringUtils.isBlank(content)) {
            PAY_LOG.error(null, "营销池余额告警邮件配置有误");
            return;
        }
        alertDelegator.sendEmail(userEmails, title, content);
    }
}
