package cn.caijiajia.payment.job;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.signcontract.SyncSignContractResultInput;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.cache.IRedisCacheService;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 刷新签约状态
 */
@Slf4j
@JobInfo(jobName = "syncAbortedSignContractHandleSharingJob")
public class SyncAbortedSignContractHandleSharingJob extends JobExecutor {

    /**
     * 单pod单次获取到的event的最大数量
     */
    private static final Integer DEFAULT_EVENT_LIMIT = 500;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private ISignContractService signContractService;

    @Autowired
    private IRedisCacheService redisCacheService;

    @Override
    public JobResult execute(ShardingContext shardingContext, String s) {

        try {
            // 外部参数
            SyncAbortedSharingJobInput syncAbortedSharingJobInput = JSON.parseObject(s, SyncAbortedSharingJobInput.class);
            Args.notNull(syncAbortedSharingJobInput.getThirdPartyChannel(), "thirdPartyChannel");
            Args.check(syncAbortedSharingJobInput.getEndId() > 0, "syncAbortedSharingJobInput.getMaxId() <= 0");

            // 当前分片编号
            Integer shardingItem = shardingContext.getShardingItem();
            if (shardingItem == null) {
                shardingItem = 1;
            }
            syncAbortedSharingJobInput.setShardingItem(shardingItem);

            // 分片总数
            Integer shardingTotal = shardingContext.getShardingTotal();
            if (shardingTotal == null || shardingTotal == 0) {
                shardingTotal = 1;
            }
            syncAbortedSharingJobInput.setShardingTotal(shardingTotal);

            handleSyncAbortedSignContract(syncAbortedSharingJobInput);
        } catch (Exception e) {
            log.error("「SyncAbortedSignContractHandleSharingJob」处理失败 shardingContext={}, param={}", JSONObject.toJSONString(shardingContext), s, e);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void handleSyncAbortedSignContract(SyncAbortedSharingJobInput syncAbortedSharingJobInput) {

        Integer podLimit = syncAbortedSharingJobInput.getPodLimitOrDefault();
        int step = podLimit * syncAbortedSharingJobInput.getShardingTotal();

        String startIdRedisKey = buildRedisKey(syncAbortedSharingJobInput.getThirdPartyChannel(), syncAbortedSharingJobInput.getShardingItem());
        Optional<String> startIdRedisOptional = redisCacheService.get(startIdRedisKey);
        if (startIdRedisOptional.isPresent()) {
            String startIdStr = startIdRedisOptional.get();
            Long startId = Long.valueOf(startIdStr);
            Long endId = syncAbortedSharingJobInput.getEndId();
            if (startId >= endId) {
                // 周期结束

                if (syncAbortedSharingJobInput.isContinueExcNextPeriodFlag()) {
                    // 继续执行下个周期
                    redisCacheService.setTimeoutHour(startIdRedisKey, syncAbortedSharingJobInput.getStartId(), syncAbortedSharingJobInput.getRedisStartIdTimeOutHour());
                    log.info("「SyncAbortedSignContractHandleSharingJob」finish，continueExcNextPeriod，startId={}, endId={}, shardingTotal={}, shardingItem={}", startId, endId, syncAbortedSharingJobInput.getShardingTotal(), syncAbortedSharingJobInput.getShardingItem());
                    return;
                }
                long nextExcCountDownTimeMinute = redisCacheService.getKeyExpire(startIdRedisKey, TimeUnit.MINUTES);
                log.info("「SyncAbortedSignContractHandleSharingJob」finish，startId={}, endId={}, shardingTotal={}, shardingItem={}, nextExcCountDownTimeMinute={}", startId, endId, syncAbortedSharingJobInput.getShardingTotal(), syncAbortedSharingJobInput.getShardingItem(), nextExcCountDownTimeMinute);
                return;
            }
            syncAbortedSharingJobInput.setStartId(startId);
        } else {
            // 初始化redis 中 startId
            redisCacheService.setTimeoutHour(startIdRedisKey, syncAbortedSharingJobInput.getStartId(), syncAbortedSharingJobInput.getRedisStartIdTimeOutHour());
        }

        Long startId = syncAbortedSharingJobInput.getStartId();

        // 1.捞
        long startTimeMillisDB = System.currentTimeMillis();
        long maxId = startId + step;
        Long endId = syncAbortedSharingJobInput.getEndId();
        if (maxId > endId) {
            maxId = endId;
        }
        List<Long> signSuccessIdList = paymentTransRepository.listBatchHandleRecordAscLimit(startId, maxId, TransType.SIGN_CONTRACT.name(), syncAbortedSharingJobInput.getThirdPartyChannel().name(), TransResultStatus.SUCCESS.name(), step);
        long endTimeMillisDB = System.currentTimeMillis();
        log.info("「SyncAbortedSignContractHandleSharingJob」step1，startId={}, endId={}, shardingTotal={}, shardingItem={}, totalTaskNum={}, executeTime={}",
                startId, maxId, syncAbortedSharingJobInput.getShardingTotal(), syncAbortedSharingJobInput.getShardingItem(), signSuccessIdList.size(), (endTimeMillisDB - startTimeMillisDB));
        if (CollectionUtils.isEmpty(signSuccessIdList)) {
            // 下一次开始Id
            redisCacheService.incrementExpireHour(startIdRedisKey, step, syncAbortedSharingJobInput.getRedisStartIdTimeOutHour());
            return;
        }

        // 2.分
        List<Long> podSignSuccessIdList = filterPodExecuteId(syncAbortedSharingJobInput, signSuccessIdList);
        log.info("「SyncAbortedSignContractHandleSharingJob」step2，startId={}, podNum={}", startId, podSignSuccessIdList.size());
        if (CollectionUtils.isEmpty(podSignSuccessIdList)) {
            // 下一次开始Id
            redisCacheService.incrementExpireHour(startIdRedisKey, step, syncAbortedSharingJobInput.getRedisStartIdTimeOutHour());
            return;
        }

        // 3.do
        long startTimeMillis = System.currentTimeMillis();
        // 同步签约结果
        doSyncSignContractStatus(podSignSuccessIdList, syncAbortedSharingJobInput);
        long endTimeMillis = System.currentTimeMillis();
        log.info("「SyncAbortedSignContractHandleSharingJob」step3，startId={}, podNum={}, executeTime={}", startId, podSignSuccessIdList.size(), (endTimeMillis - startTimeMillis));

        // 4.设置下一次开始id
        redisCacheService.incrementExpireHour(startIdRedisKey, step, syncAbortedSharingJobInput.getRedisStartIdTimeOutHour());
    }

    private List<Long> filterPodExecuteId(SyncAbortedSharingJobInput syncAbortedSharingJobInput, List<Long> signSuccessIdList) {

        List<Long> idList = signSuccessIdList.stream()
                .filter(id -> id % syncAbortedSharingJobInput.getShardingTotal() == syncAbortedSharingJobInput.getShardingItem())
                .collect(Collectors.toList());
        return idList;
    }

    private void doSyncSignContractStatus(List<Long> podSignSuccessIdList, SyncAbortedSharingJobInput syncAbortedSharingJobInput) {
        int inLimit = syncAbortedSharingJobInput.getInLimit();
        int count = podSignSuccessIdList.size() / inLimit;
        int inStartIdx = 0;
        int inEndIdx;
        do {
            inEndIdx = inStartIdx + inLimit;
            if (inEndIdx > podSignSuccessIdList.size()) {
                inEndIdx = podSignSuccessIdList.size();
            }
            List<Long> inIdList = podSignSuccessIdList.subList(inStartIdx, inEndIdx);

            long startTimeMillis = System.currentTimeMillis();
            SyncSignContractResultInput syncSignContractResultInput = new SyncSignContractResultInput();
            syncSignContractResultInput.setIdList(inIdList);
            Long startId = syncAbortedSharingJobInput.getStartId();
            syncSignContractResultInput.setStartId(startId);
            syncSignContractResultInput.setThirdPartyChannel(syncAbortedSharingJobInput.getThirdPartyChannel());
            // 同步解约状态
            signContractService.syncSignResult(syncSignContractResultInput);
            long endTimeMillis = System.currentTimeMillis();
            log.info("「SyncAbortedSignContractHandleSharingJob」step3-1，startId={}, podNum={}, inStartIdx={}, inEndIdx={}, countNum={}, size={}, executeTime={}", startId, podSignSuccessIdList.size(), inStartIdx, inEndIdx, count, inIdList.size(), (endTimeMillis - startTimeMillis));

            inStartIdx = inEndIdx;
            count--;
        } while (count >= 0);
    }

    @Data
    public static class SyncAbortedSharingJobInput {

        /**
         * 编号
         */
        private Long startId = 0L;

        /**
         * 支付渠道
         */
        private ThirdPartyChannel thirdPartyChannel;

        /**
         * redis有效时间，周期执行间隔时间，计算规则当前周期结束后下个周期开始间隔
         */
        private int redisStartIdTimeOutHour = 1;

        /**
         * 一个周期任务结束Id，待 redis 中 key 失效后会重新从 startId 开始执行
         */
        private Long endId;

        /**
         * 是否连续执行下个周期，true：是，false：否待 redis 中 key 失效后会重新从 startId 开始执行
         */
        private boolean continueExcNextPeriodFlag = false;

        /**
         * 每个分片执行event数量
         */
        private Integer podLimit = 300;

        /**
         * 当前分片
         */
        private Integer shardingItem;

        /**
         * 分片总数
         */
        private Integer shardingTotal;

        /**
         * id in limit
         */
        private int inLimit = 200;

        public Integer getPodLimitOrDefault() {
            return TradeUtils.nvl(podLimit, DEFAULT_EVENT_LIMIT);
        }

    }

    /**
     * redis key
     * 维度：pod channel
     *
     * @param thirdPartyChannel
     * @param shardingItem
     * @return
     */
    private String buildRedisKey(ThirdPartyChannel thirdPartyChannel, Integer shardingItem) {
        String startIdRedisKey = "signContract:syncAborted:startId:podNum:" + shardingItem + ":channel:" + thirdPartyChannel.name();
        return startIdRedisKey;
    }
}
