package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.lendcommonservice.service.cache.NewCacheService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * 借款资方头寸缓存保存job
 *
 * @author 付晓飞
 * @date 2022/10/11 11:05 上午
 */
@Slf4j
@JobInfo(jobName = "lendBankTcCacheSaveJob")
public class LendBankTcCacheSaveJob extends JobExecutor {

    @Autowired
    private TcInputMySqlSalveService tcInputMySqlService;

    @Autowired
    private NewCacheService newCacheService;

    @Override
    public JobResult execute(String externalData) {
        try {
            saveTcAssetIdForRedis();
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("「lendBankTcCacheSaveJob」头寸缓存job保存更新失败", externalData));
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    public void saveTcAssetIdForRedis() {
        Map<String, Map<String, String>> tcAssetInfoValue = tcInputMySqlService.getTcAssetInfoValue(false);
        newCacheService.set(TcInputMySqlSalveService.TC_ASSET_ID_CACHE_KEY_NEW, JSON.toJSONString(tcAssetInfoValue));
    }


}
