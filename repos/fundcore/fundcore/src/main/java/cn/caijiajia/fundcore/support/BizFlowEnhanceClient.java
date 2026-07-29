package cn.caijiajia.fundcore.support;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

/**
 * 复写以支持动态数据源
 *
 * @Author wangjingyuan
 * @Date 2019-08-14 10:43
 * @Version 1.0
 **/
@Slf4j
@Service
public class BizFlowEnhanceClient extends BizFlowClient {

    /**
     * 异步执行线程池 自定义bean
     */
    @Autowired
    @Qualifier("bizflowThreadPoolExecutor")
    private ThreadPoolTaskExecutor bizflowThreadPoolExecutor;

}
