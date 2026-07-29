package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.common.config.LendHoldAutoReleaseConfig;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.Map;
import java.util.Set;

/**
 * 借款hold账自动释放job
 *
 * @author 付晓飞
 * @date 2022/10/11 11:05 上午
 */
@Slf4j
@JobInfo(jobName = "lendHoldAutoReleaseJob")
public class LendHoldAutoReleaseJob extends JobExecutor {

    @Autowired
    private ILendHoldService lendHoldService;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        // 1. 根据配置获取所有需要自动释放hold账的资金包
        Map<String, LendHoldAutoReleaseConfig> autoRelease = configs.getLendHoldAutoRelease();
        if (CollectionUtils.isEmpty(autoRelease)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        autoRelease.forEach((assetId, config) -> {
            if (StringUtils.equals("POLLING", assetId)) {
                return;
            }
            // 2. 遍历配置中所有资方，进行hold账自动释放
            if (config.getHours() > 12) {
                LELog.warn(log, null, () -> LogPayLoad.of("hold账释放的间隔时间不支持超过12个小时", config));
                return;
            }
            // 2-1. 判断当日小时数是否可以整除配置的小时间隔，不整除直接继续
            if (DateUtil.hourToday() % config.getHours() != 0) {
                return;
            }
            // 2-2. 若hold账订单小于配置，则释放
            Set<String> holdOrders = lendHoldService.getHoldOrders(assetId);
            if (holdOrders.size() <= config.getMaxNumber()) {
                holdOrders.forEach(orderNo -> lendHoldService.releaseOrder(orderNo, config.getBank(), assetId));
            } else {
                LELog.warn(log, null, () -> LogPayLoad.of("hold账的订单超过自动释放阈值", config, holdOrders));
            }
        });
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
