package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.common.bo.RepairBo;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

/**
 * 轻资产订单修复job
 *
 * @author 付晓飞
 * @date 2023/5/18 10:08 上午
 */
@Slf4j
@JobInfo(jobName = "lightOrderRepairJob")
public class LightOrderRepairJob extends JobExecutor {

    /**
     * 待修复的订单在redis中的key
     */
    private static final String LIGHT_ORDER_TO_REPAIR_LIST_KEY = "LE:lightOrder:toRepair";
    private static final String LIGHT_ORDER_TO_REPAIR_LIST_BACKUP_KEY = "LE:lightOrder:toRepair:backup";

    /**
     * 每次job修复的订单数量
     */
    private final int repair_number_pre_job = 100;

    @Autowired
    private LendFunctionService lendFunctionService;

    @Autowired
    @Resource(name = "lendengineRedisClient")
    private RedisClient redisClient;

    @Override
    public JobResult execute(String externalData) {
        // 开始遍历
        for (int i = 0; i < repair_number_pre_job; i++) {
            // 1. 获取需要修复的数据，并将数据放入备份key
            String value = redisClient.getRedisOps().opsForList().rightPopAndLeftPush(LIGHT_ORDER_TO_REPAIR_LIST_KEY, LIGHT_ORDER_TO_REPAIR_LIST_BACKUP_KEY);
            if (StringUtils.isBlank(value)) {
                break;
            }
            // 2. 补数据执行
            boolean success = lendFunctionService.lightOrderRepair(JSON.parseObject(value, RepairBo.class));
            // 3. 如果成功，从备份key中删除数据
            if (success) {
                redisClient.getRedisOps().opsForList().rightPop(LIGHT_ORDER_TO_REPAIR_LIST_BACKUP_KEY);
            }
        }
        // 最后将备份列表中的数据再放入待修复的列表中
        for (int i = 0; i < repair_number_pre_job; i++) {
            String value = redisClient.getRedisOps().opsForList().rightPopAndLeftPush(LIGHT_ORDER_TO_REPAIR_LIST_BACKUP_KEY, LIGHT_ORDER_TO_REPAIR_LIST_KEY);
            if (StringUtils.isBlank(value)) {
                break;
            }
        }
        Long size = redisClient.getRedisOps().opsForList().size(LIGHT_ORDER_TO_REPAIR_LIST_KEY);
        if (size > 0) {
            LELog.warn(log, null, () -> LogPayLoad.of("轻资产订单有待修复任务", size));
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    public void addJob(RepairBo repairBo) {
        if (repairBo == null || StringUtils.isBlank(repairBo.getOderNo())) {
            LELog.warn(log, null, () -> LogPayLoad.of("订单修复任务保存异常", repairBo));
            return;
        }
        // 保存到redis 待修复订单列表中
        try {
            redisClient.getRedisOps().opsForList().leftPush(LIGHT_ORDER_TO_REPAIR_LIST_KEY, JSON.toJSONString(repairBo));
        } catch (Exception e) {
            // 放入失败时重试
            LELog.warn(log, null, () -> LogPayLoad.of("订单修复任务保存Redis异常", repairBo));
            redisClient.getRedisOps().opsForList().leftPush(LIGHT_ORDER_TO_REPAIR_LIST_KEY, JSON.toJSONString(repairBo));
        }
    }
}
