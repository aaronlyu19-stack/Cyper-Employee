package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.util.ThreadPoolUtil;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.tradecommon.tradecollection.common.MsgConstants;
import cn.caijiajia.tradecommon.tradecollection.service.CollectionService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;

/**
 * 发送消息通用类
 *
 * @author hh～～
 * @date 2022/3/8 下午5:13
 */
@Service
@Slf4j
public class SendMsgService {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Autowired
    private CollectionService collectionService;

    private static ExecutorService executorService = ThreadPoolUtil.newCachedThreadExecutor();


    /**
     * 异步发送消息，并且捕获异常，不影响流程
     *
     * @param rabbitKey
     * @param msg
     */
    public void sendMsg(String rabbitKey, Object msg) {
        try {
            log.info("h5借还款提交成功消息:key:{},msg:{}", rabbitKey, JSON.toJSONString(msg));
            executorService.execute(() -> rabbitTemplate.convertAndSend(rabbitKey, null, msg));
        } catch (Exception e) {

            collectionService.saveFailedJobMsg(JSON.toJSONString(msg), MsgConstants.RETRY_MQ, rabbitKey);
            log.error(rabbitKey + "消息发送失败, 消息内容:{}", JSON.toJSONString(msg), e);
        }
    }


}
