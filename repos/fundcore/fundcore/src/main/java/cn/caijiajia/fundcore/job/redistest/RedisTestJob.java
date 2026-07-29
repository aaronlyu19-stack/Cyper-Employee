package cn.caijiajia.fundcore.job.redistest;

import cn.caijiajia.fundcore.bo.redistest.RedisTestBo;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 通过job修复卡running或者error的业务流
 * <p>
 * Created by huangshimin on 2021-09-27.
 */
@JobInfo
public class RedisTestJob extends JobExecutor {

    @Autowired
    private RedisSerivce redisService;
    @Autowired
    private DistributedLock distributedLock;

    @Override
    public JobResult execute(String externalData) {
        RedisTestBo redisTestBo = JSONObject.parseObject(externalData, RedisTestBo.class);
        // 存储
        if (redisTestBo.getType().equals("set")) {
            redisService.set(redisTestBo.getKey(), redisTestBo.getValue());
        }
        if (redisTestBo.getType().equals("del")) {
            redisService.delete(new String[]{redisTestBo.getKey()});
        }
        if (redisTestBo.getType().equals("lock")) {
            distributedLock.lock(redisTestBo.getKey());
        }
        if (redisTestBo.getType().equals("unlock")) {
            distributedLock.unlock(redisTestBo.getKey());
        }
        if (redisTestBo.getType().equals("get")) {
            String value  = redisService.get(redisTestBo.getKey());
            return new JobResult(JobCodeMessages.SUCCESS_CODE, value);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
