package cn.caijiajia.fundcore.support;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 业务流执行工厂
 *
 * @Author wangjingyuan
 * @Date 2019-05-09 10:16
 * @Version 1.0
 **/
@Slf4j
@Component
public class BfTaskThreadFactory {

    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private BizFlowEnhanceClient bizFlowClient;
    @Autowired
    private BizSystemService bizSystemService;
    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;

    public static final String LOCK_PREFIX = "docking trade:%s";


    /**
     * 拉起业务流
     *
     * @param bizSerial
     */

    /**
     * 执行工作流程
     *
     * @param bizSerial 业务序号
     * @param bsKey     业务流Key值
     */
    @Async(value = "bizflowThreadPoolExecutor")
    public void runTask(String bizSerial, String bsKey, String bank) {
        boolean locked = false;
        String redisKey = String.format(LOCK_PREFIX, bizSerial);
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            locked = distributedLock.tryLock(redisKey);
            if (locked) {
                // 判断是否是1.5业务流
                String bizSystemKey = bizSystemService.getBizSystemKey(bank, bsKey);
                bsKey = StringUtils.isNotBlank(bizSystemKey) ? bizSystemKey : bsKey;
                bizFlowClient.runBizFlow(BizFlowReq.builder()
                        .bizKey(bsKey)
                        .bizSerial(bizSerial)
                        .build());
            }
        } catch (Exception ex) {
            log.warn("fundcore pipeline error:" + bizSerial, ex);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
            if (locked) {
                distributedLock.unlock(redisKey);
            }
        }
    }

    /**
     *
     * 这边是对已经存在的业务流重新拉起的方法
     *
     *
     * @param bizSerial
     * @param bsKey
     * @param bank
     */
    @Async(value = "bizflowThreadPoolExecutor")
    public void restoreTask(String bizSerial, String bsKey, String bank) {
        boolean locked = false;
        String redisKey = String.format(LOCK_PREFIX, bizSerial);
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            locked = distributedLock.tryLock(redisKey);
            if (locked) {
                if (bsKey.startsWith("PF")) {
                    planBizSystemTriggerService.rerunSystemPlanV2(bsKey, bizSerial, true);
                } else {
                    bizFlowClient.restoreBizFlow(bsKey, bizSerial).execute();
                }
            }
        } catch (Exception ex) {
            log.warn("fundcore pipeline error:" + bizSerial, ex);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
            if (locked) {
                distributedLock.unlock(redisKey);
            }
        }
    }
}
