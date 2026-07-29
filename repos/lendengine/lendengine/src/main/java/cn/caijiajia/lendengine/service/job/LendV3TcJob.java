package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.lendcommonservice.service.input.InputKeysService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 借款头寸job
 * 
 * @author 付晓飞
 * @date 2025/8/1 11:18
 */
@Slf4j
@JobInfo(jobName = "lendV3TcJob")
public class LendV3TcJob extends JobExecutor {

    @Autowired
    private TcInputMySqlSalveService tcInputMySqlService;

    @Autowired
    private InputKeysService inputKeysService;

    @Override
    public JobResult execute(String externalData) {
        long start = System.currentTimeMillis();
        helpLoadTcForRedis();
        log.info("helpLoadTcForRedis spend {}ms", System.currentTimeMillis() - start);
        start = System.currentTimeMillis();
        helpLoadTcAssetIdForRedis();
        log.info("helpLoadTcAssetIdForRedis spend {}ms", System.currentTimeMillis() - start);
        start = System.currentTimeMillis();
        helpLoadFuseForRedis();
        log.info("helpLoadFuseForRedis spend {}ms", System.currentTimeMillis() - start);
        start = System.currentTimeMillis();
        helpLoadHeavyLendInfoForRedis();
        log.info("helpLoadHeavyLendInfoForRedis spend {}ms", System.currentTimeMillis() - start);
        start = System.currentTimeMillis();
        helpLoadTcInfoNotByBankForRedis();
        log.info("helpLoadTcInfoNotByBankForRedis spend {}ms", System.currentTimeMillis() - start);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 加载资产熔断信息
     */
    public void helpLoadFuseForRedis() {
        inputKeysService.getFusingKeysByAllAssetId(false);
    }

    /**
     * 加载资方头寸信息
     */
    public void helpLoadTcForRedis() {
        tcInputMySqlService.getTcAssetTotalValue(false);
    }

    /**
     * 加载资金包头寸信息
     */
    public void helpLoadTcAssetIdForRedis() {
        tcInputMySqlService.getTcAssetInfoValue(false);
    }

    /**
     * 加载头寸信息
     */
    public void helpLoadTcInfoNotByBankForRedis() {
        tcInputMySqlService.getTcInfoNotByBank(false);
    }

    /**
     * 加载heavyLendInfo信息
     */
    public void helpLoadHeavyLendInfoForRedis() {
        tcInputMySqlService.getHeavyLendInfo(false);
    }
}
