package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * 报文网关回调，存储redis并拉起业务流
 *
 * @Author wangjingyuan
 * @Date 2020-02-07 10:14
 * @Version 1.0
 **/
@Slf4j
public abstract class FgCallbackByRedisAndFlowHandler<T extends IBaseResult> extends BaseFgCallbackWithBizFlowHandler {

    @Resource(name = "fundcore")
    private RedisClient redisClient;
    @Autowired
    private BfTaskThreadFactory bizFlowFactory;
    @Autowired
    private BizFlowEngineService bizFlowEngineService;

    /**
     * 存储业务的redisKey，规则为 fundcore:{bank}:{业务类型}:{业务流水号}
     */
    public static final String REDIS_KEY = "fundcore:%s:%s:%s";

    public static final String FUNDGW_CALLBACK_REDIS_KEY = "fundgw:callback:%s:%s:%s";

    /**
     * @param event
     * @return
     */
    @Override
    protected String handleInternal(FundGwCallbackEvent event) {
        // 获取业务流Key
        String bsKey = getBsKey(event);
        T result = analyzeBizContent(event.getContent());
        String bizSerial = getBizSerial(result);
        // 存储消息到redis中，有效时长30分钟
        redisClient.getRedisOps().opsForValue().set(String.format(REDIS_KEY, event.getBank().toString(), event.getBizSupport().name(), bizSerial),
                JSONObject.toJSONString(result), 30, TimeUnit.MINUTES);

        // 拉起业务流并处理
        try {
            BfFlowInfo bfFlowInfo = bizFlowEngineService.findBizFlowTaskByBizKeyAndSerial(bsKey, bizSerial);
            if (bfFlowInfo == null) {
                return error(result);
            } else if (BizFlowStatus.RUNNING.toString().equals(bfFlowInfo.getExecStatus())) {
                throw new CjjClientException(1001, "bizFlow异常执行不需要 忽略");
            } else {
                log.info("回调拉起业务流:【bsKey】-{},【bizSerial】-{},【当前process】-{}", bsKey, bizSerial, getCurProcessBeanName());
                bizFlowFactory.restoreTask(bfFlowInfo.getBizSerial(), bfFlowInfo.getBizKey(), event.getBank().name());
            }
            return success(result);
        } catch (Exception e) {
            log.warn("执行回调失败", e);
        }
        return error(result);
    }

    /**
     * 解析业务数据内容
     *
     * @param content
     * @return
     */
    protected abstract T analyzeBizContent(String content);

    /**
     * 获取业务流的值
     *
     * @param bizContent
     * @return
     */
    protected abstract String getBizSerial(T bizContent);

    /**
     * 错误处理
     *
     * @param bizContent
     * @return
     */
    protected abstract String error(T bizContent);

    /**
     * 业务成功
     *
     * @param bizContent
     * @return
     */
    protected abstract String success(T bizContent);
}
