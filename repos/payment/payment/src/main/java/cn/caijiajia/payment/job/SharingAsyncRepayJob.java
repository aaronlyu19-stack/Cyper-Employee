package cn.caijiajia.payment.job;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.channel.ChannelService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.RejectedExecutionException;

/**
 * @author GengZhuozhuo
 * @date 2020-05-13
 * 处理 异步还款
 */
@Slf4j
@JobInfo(jobName = "sharingAsyncRepayJob")
public class SharingAsyncRepayJob extends JobExecutor {

    /**
     * 单pod单次获取到的event的最大数量
     */
    private static final Integer DEFAULT_EVENT_LIMIT = 1000;

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private PaymentTransService paymentTransService;

    @Resource(name = "paymentAsyncHandleExecutor")
    private ThreadPoolTaskExecutor paymentAsyncHandleExecutor;

    @Autowired
    private ChannelService channelService;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(ShardingContext shardingContext, String s) {

        // 外部参数
        SharingAsyncRepayJob.AsyncRepayJobParams eventJobParams = StringUtils.isNotBlank(s) ? JSON.parseObject(s, SharingAsyncRepayJob.AsyncRepayJobParams.class) : new SharingAsyncRepayJob.AsyncRepayJobParams();

        // 当前分片编号
        Integer shardingItem = shardingContext.getShardingItem();
        if (shardingItem == null) {
            shardingItem = 1;
        }
        eventJobParams.setShardingItem(shardingItem);

        // 分片总数
        Integer shardingTotal = shardingContext.getShardingTotal();
        if (shardingTotal == null || shardingTotal == 0) {
            shardingTotal = 1;
        }
        eventJobParams.setShardingTotal(shardingTotal);

        try {
            String transSerial = eventJobParams.transSerial;
            if (!StringUtils.isBlank(transSerial)) {
                // 执行单个异步还款 payment_trans
                handleAsyncRepayByTransSerial(transSerial);
            } else {
                // 批量处理异步还款 handle_type = default && handle_status in (INIT, RETRY, FAILED)
                handleEvents(eventJobParams);
            }
        } catch (Exception e) {
            log.error("「SharingAsyncRepayJob」处理失败 shardingContext={}, param={}", JSONObject.toJSONString(shardingContext), s, e);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void handleAsyncRepayByTransSerial(String transSerial) {
        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andOrderNoEqualTo(transSerial)
                .andAsyncEqualTo(AsyncFlag.ASYNC.getCode())
                .andResultEqualTo(TransResultStatus.INIT.toString());
        List<PaymentTrans> paymentTrans = paymentTransMapper.selectByExample(example);
        if (!CollectionUtils.isEmpty(paymentTrans)) {
            handleAsyncRepay(paymentTrans.get(0));
        } else {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.ENTITY_NOT_FOUND, "eventNo : " + transSerial);
        }
    }

    private void handleEvents(SharingAsyncRepayJob.AsyncRepayJobParams eventJobParams) {
        int corePoolSize = configs.getAsyncHandleExecutorParamConfig().getCorePoolSize();
        paymentAsyncHandleExecutor.setCorePoolSize(corePoolSize);
        paymentAsyncHandleExecutor.setMaxPoolSize(corePoolSize);

        try {
            int limitNum = eventJobParams.getEventLimitOrDefault() * eventJobParams.getShardingTotal();
            List<PaymentTrans> totalPaymentTrans = paymentTransService.selectNeedHandleAsyncRepay(limitNum);

            if (CollectionUtils.isEmpty(totalPaymentTrans)) {
                log.info("「SharingAsyncRepayJob」无待处理任务，eventJobParams={}", JSONObject.toJSONString(eventJobParams), JSONObject.toJSONString(totalPaymentTrans));
                return;
            }

            // 筛选出当前分片要处理的event
            List<PaymentTrans> sharingExecPaymentTrans = findExecPaymentTrans(eventJobParams, totalPaymentTrans);

            log.info("「SharingAsyncRepayJob」待处理任务，shardingTotal={}, shardingItem={}, totalEventsNum={}, currentExecEventNum={}", eventJobParams.getShardingTotal(), eventJobParams.getShardingItem(), totalPaymentTrans.size(), sharingExecPaymentTrans.size());

            for (PaymentTrans paymentTrans : sharingExecPaymentTrans) {
                try {
                    paymentAsyncHandleExecutor.execute(new SchedulerEventConsumer(paymentTrans));
                } catch (RejectedExecutionException e) {
                    log.warn("「SharingAsyncRepayJob」RejectedExecutionException: the pool is fulled..." + e.getMessage());
                }
            }
        } catch (Exception e) {

            log.error("Exec payment trans error", e);
        }
    }

    public List<PaymentTrans> findExecPaymentTrans(SharingAsyncRepayJob.AsyncRepayJobParams eventJobParams, List<PaymentTrans> toTalPaymentTrans) {

        List<PaymentTrans> sharingExecPaymentTrans = Lists.newArrayList();
        if (CollectionUtils.isEmpty(toTalPaymentTrans)) {
            return sharingExecPaymentTrans;
        }

        for (PaymentTrans dbPaymentTrans : toTalPaymentTrans) {
            if (Long.valueOf(dbPaymentTrans.getOrderNo()) % eventJobParams.getShardingTotal() == eventJobParams.getShardingItem()) {
                sharingExecPaymentTrans.add(dbPaymentTrans);
            }
            if (sharingExecPaymentTrans.size() >= eventJobParams.getEventLimitOrDefault()) {
                break;
            }
        }
        return sharingExecPaymentTrans;
    }

    public class SchedulerEventConsumer implements Runnable {
        private PaymentTrans paymentTrans;

        public SchedulerEventConsumer(PaymentTrans paymentTrans) {
            this.paymentTrans = paymentTrans;
        }

        @Override
        public void run() {
            try {
                log.info("「SharingAsyncRepayJob」 thread execute paymentTrans={}", JSONObject.toJSONString(paymentTrans));
                SharingAsyncRepayJob.this.handleAsyncRepay(paymentTrans);
            } catch (Exception e) {
                log.warn("「SharingAsyncRepayJob」 thread execute paymentTrans={} error", JSONObject.toJSONString(paymentTrans));
            }
        }
    }

    private void handleAsyncRepay(PaymentTrans paymentTrans) {
        try {

            // 重新生成 requestId
            initRequestId();
            log.info("「SharingAsyncRepayJob」处理事件: " + paymentTrans.getOrderNo() + " : " + ParameterThreadLocal.getRequestId());
            String reqParam = paymentTrans.getReqParam();
            if (StringUtils.isBlank(reqParam)) {
                log.error("「SharingAsyncRepayJob req param is null」错误: transSerial={}" + paymentTrans.getOrderNo());
                throw new IllegalArgumentException("reqParam请求参数不能为null");
            }
            UserPayForm form = JSON.parseObject(reqParam, UserPayForm.class);

            PaymentTransExample example = new PaymentTransExample();
            example.createCriteria()
                    .andOrderNoEqualTo(paymentTrans.getOrderNo())
                    .andResultEqualTo(TransResultStatus.INIT.toString());
            PaymentTrans record = new PaymentTrans();
            record.setResult(TransResultStatus.UNKNOWN.toString());

            if (paymentTransMapper.updateByExampleSelective(record, example) == 1) {
                // 抢占任务成功，执行还款逻辑
                channelService.userPayByBizFlow(form);
            }

        } catch (Exception e) {
            log.error("「SharingAsyncRepayJob」异步还款处理发生错误: paymentTrans={}" + JSON.toJSONString(paymentTrans), e);
        }
    }

    private void initRequestId() {
        String requestId = UUID.randomUUID().toString() + ".E";
        ParameterThreadLocal.setRequestId(requestId);
    }

    @Data
    private static class AsyncRepayJobParams {
        /**
         * 核心线程数
         */
        private Integer threadCount;
        /**
         * transSerial编号
         */
        private String transSerial;
        /**
         * 每个分片执行event数量
         */
        private Integer eventLimit;
        /**
         * 当前分片
         */
        private Integer shardingItem;
        /**
         * 分片总数
         */
        private Integer shardingTotal;

        public Integer getEventLimitOrDefault() {
            return TradeUtils.nvl(eventLimit, DEFAULT_EVENT_LIMIT);
        }
    }
}
