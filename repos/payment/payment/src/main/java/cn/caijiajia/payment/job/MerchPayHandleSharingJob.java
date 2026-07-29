package cn.caijiajia.payment.job;

import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.PayToolEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayContext;
import cn.caijiajia.payment.domain.bo.common.task.MerchPayTaskInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayeeInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import cn.caijiajia.payment.service.common.task.TaskExecutorService;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.StringUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 处理代付
 */
@Slf4j
@JobInfo(jobName = "merchPayHandleSharingJob")
public class MerchPayHandleSharingJob extends JobExecutor {

    /**
     * 单pod单次获取到的event的最大数量
     */
    private static final Integer DEFAULT_EVENT_LIMIT = 1000;

    /**
     * 待处理交易时间跨度
     */
    private static final Integer DEFAULT_CREATED_INTERVAL = -24;

    /**
     * 待处理交易时间跨度结束时间
     */
    private static final Integer DEFAULT_END_CREATED_INTERVAL = -6;

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private TaskExecutorService taskExecutorService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private BankInfoService bankInfoService;

    @Override
    public JobResult execute(ShardingContext shardingContext, String s) {

        // 外部参数
        MerchPaySharingJobInput merchPaySharingJobInput = StringUtils.isNotBlank(s) ? JSON.parseObject(s, MerchPaySharingJobInput.class) : new MerchPaySharingJobInput();

        // 当前分片编号
        Integer shardingItem = shardingContext.getShardingItem();
        if (shardingItem == null) {
            shardingItem = 1;
        }
        merchPaySharingJobInput.setShardingItem(shardingItem);

        // 分片总数
        Integer shardingTotal = shardingContext.getShardingTotal();
        if (shardingTotal == null || shardingTotal == 0) {
            shardingTotal = 1;
        }
        merchPaySharingJobInput.setShardingTotal(shardingTotal);

        try {
            String orderNo = merchPaySharingJobInput.getOrderNo();
            if (!StringUtils.isBlank(orderNo)) {
                // 执行单个代收
                handleSingleMerchPay(orderNo);
            } else {
                // 批量执行代收,result in (APPLY)
                handleMerchPay(merchPaySharingJobInput);
            }
        } catch (Exception e) {
            log.error("「MerchPayHandleSharingJob」处理失败 shardingContext={}, param={}", JSONObject.toJSONString(shardingContext), s, e);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void handleSingleMerchPay(String orderNo) {
        PaymentTransInfo paymentTransInfo = paymentTransService.getByOrderNo(orderNo);
        doMerchPay(paymentTransInfo);
    }

    private void handleMerchPay(MerchPaySharingJobInput merchPaySharingJobInput) {

        int limitNum = merchPaySharingJobInput.getPodLimitOrDefault() * merchPaySharingJobInput.getShardingTotal();
        Date beginDate = DateUtil.addAndSubtractHour(merchPaySharingJobInput.getCreatedIntervalOrDefault());
        Date endDate = DateUtil.addAndSubtractHour(merchPaySharingJobInput.getEndCreatedIntervalOrDefault());
        List<PaymentTransInfo> paymentTransInfoList = paymentTransRepository.listTransTypeResultCreatedAscLimit(TransType.MERCH_PAY, Lists.newArrayList(TransResultStatus.APPLY.name()), beginDate, endDate, limitNum);
        if (CollectionUtils.isEmpty(paymentTransInfoList)) {
            log.info("「MerchPayHandleSharingJob」无待处理任务，eventJobParams={}", JSONObject.toJSONString(merchPaySharingJobInput));
            return;
        }

        // 筛选出当前分片要处理的event
        List<PaymentTransInfo> podPaymentTransInfoList = filterPodExecutePaymentTransInfo(merchPaySharingJobInput, paymentTransInfoList);

        log.info("「MerchPayHandleSharingJob」待处理任务，shardingTotal={}, shardingItem={}, totalEventsNum={}, currentExecEventNum={}", merchPaySharingJobInput.getShardingTotal(), merchPaySharingJobInput.getShardingItem(), paymentTransInfoList.size(), podPaymentTransInfoList.size());

        for (PaymentTransInfo paymentTransInfo : podPaymentTransInfoList) {
            doMerchPay(paymentTransInfo);
        }
    }

    private void doMerchPay(PaymentTransInfo paymentTransInfo) {
        try {

            // 1.组装任务执行参数
            MerchPayApplyInput merchPayApplyInput = JSONObject.parseObject(paymentTransInfo.getReqParam(), MerchPayApplyInput.class);
            // 完善银行卡信息
            fullBankCardInfo(merchPayApplyInput);
            MerchPayApplyContext merchPayApplyContext = MerchPayContext.mapMerchPayApplyInput2This(merchPayApplyInput);

            // 2.执行代收任务
            MerchPayTaskInput merchPayTaskInput = MerchPayTaskInput.builder()
                    .merchPayApplyContext(merchPayApplyContext)
                    .build();
            taskExecutorService.executeMerchPayTask(merchPayTaskInput);

        } catch (Exception e) {
            log.error("MerchPay apply 异常, bizSerial={}", paymentTransInfo.getBizSerial(), e);
        }
    }

    private List<PaymentTransInfo> filterPodExecutePaymentTransInfo(MerchPaySharingJobInput merchPaySharingJobInput, List<PaymentTransInfo> paymentTransInfoList) {

        List<PaymentTransInfo> podPaymentTransInfoList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(paymentTransInfoList)) {
            return podPaymentTransInfoList;
        }

        for (PaymentTransInfo dbPaymentTransInfo : paymentTransInfoList) {
            if (Long.valueOf(dbPaymentTransInfo.getOrderNo()) % merchPaySharingJobInput.getShardingTotal() == merchPaySharingJobInput.getShardingItem()) {
                podPaymentTransInfoList.add(dbPaymentTransInfo);
            }
            if (podPaymentTransInfoList.size() >= merchPaySharingJobInput.getPodLimitOrDefault()) {
                break;
            }
        }
        return podPaymentTransInfoList;
    }

    @Data
    public static class MerchPaySharingJobInput {

        /**
         * orderNo 编号
         */
        private String orderNo;

        /**
         * 每个分片执行event数量
         */
        private Integer podLimit = 100;

        /**
         * 当前分片
         */
        private Integer shardingItem;

        /**
         * 分片总数
         */
        private Integer shardingTotal;

        /**
         * 间隔时间
         */
        private Integer createdInterval = -24;

        /**
         * 间隔时间,created_at <= now() - createdInterval
         */
        private Integer createdEndInterval = -3;

        public Integer getPodLimitOrDefault() {
            return TradeUtils.nvl(podLimit, DEFAULT_EVENT_LIMIT);
        }

        /**
         * 待处理交易时间范围，created_at between now-createdInterval and now
         *
         * @return
         */
        public int getCreatedIntervalOrDefault() {
            if (this.createdInterval == 0) {
                return DEFAULT_CREATED_INTERVAL;
            }
            if (this.createdInterval > 0) {
                return -this.createdInterval;
            }

            return this.createdInterval;
        }

        /**
         * 待处理交易时间范围，created_at between now-createdInterval and now-createdEndInterval
         *
         * @return
         */
        public int getEndCreatedIntervalOrDefault() {
            if (this.createdEndInterval == 0) {
                return DEFAULT_END_CREATED_INTERVAL;
            }
            if (this.createdEndInterval > 0) {
                return -this.createdEndInterval;
            }

            return this.createdEndInterval;
        }
    }

    /**
     * 完善银行卡信息
     *
     * @param merchPayApplyInput
     * @return
     */
    private void fullBankCardInfo(MerchPayApplyInput merchPayApplyInput) {
        MerchPayTransInfo merchPayTransInfo = merchPayApplyInput.getMerchPayTransInfo();
        AccountTypeEnum accountTypeEnum = merchPayTransInfo.getAccountTypeEnum();

        MerchPayPayeeInfo merchPayPayeeInfo = merchPayApplyInput.getMerchPayPayeeInfo();
        if (Objects.isNull(merchPayPayeeInfo)) {
            return;
        }
        CardBinBo cardInfo;
        if (AccountTypeEnum.TO_C.equals(accountTypeEnum)) {
            cardInfo = new CardBinBo();
            cardInfo.setCardType(merchPayPayeeInfo.getPayeeCardType().name());
            cardInfo.setBankName(merchPayPayeeInfo.getPayeeBankName());
        } else {
            if (!Objects.isNull(merchPayTransInfo.getPayToolEnum())
                    && !PayToolEnum.DEBIT_CARD.equals(merchPayTransInfo.getPayToolEnum())) {
                return;
            }

            try {
                cardInfo = bankInfoService.getCardInfo(merchPayPayeeInfo.getPayeeCardNo(), merchPayPayeeInfo.getPayeeCardType(), false, false);
            } catch (Exception e) {
                log.warn("fullBankCardInfo getCardInfo error", e);
                cardInfo = new CardBinBo();
            }
            if (!StringUtil.isNullOrEmpty(cardInfo.getUnipayBankCode())) {
                cardInfo.setShortBankCode(cardInfo.getUnipayBankCode().substring(0, 4));
            }
            if (!Objects.isNull(cardInfo) && !StringUtils.isBlank(cardInfo.getBankName())) {
                merchPayPayeeInfo.setPayeeBankName(cardInfo.getBankName());
            }
        }
        merchPayPayeeInfo.setCardBinBoFullParam(cardInfo);
    }
}
