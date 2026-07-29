package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderRebuildBO;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * <pre>
 * api订单重建任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/4/12
 */
@Slf4j
@JobInfo(jobName = "apiOrderRebuildJob")
public class ApiOrderRebuildJob extends JobExecutor {

    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public JobResult execute(String externalData) {
        log.info("apiOrderRebuildJob executing...externalData:{}", externalData);
        if (StringUtils.isBlank(externalData)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        // 重建订单
        final List<OrderRebuildBO> orderRebuildList = JSON.parseArray(externalData).toJavaList(OrderRebuildBO.class);
        for (OrderRebuildBO orderRebuildBO : orderRebuildList) {
            lendBasicService.rebuildOrder(orderRebuildBO);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
