//package cn.caijiajia.channelcoreapi.consumer;
//
//import cn.caijiajia.channelcoreapi.domain.lend.LeLendResultMessage;
//import cn.caijiajia.channelcoreapi.domain.lend.RightInfoChangeMessage;
//import cn.caijiajia.channelcoreapi.service.equity.EquityService;
//import com.alibaba.fastjson.JSON;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.messaging.handler.annotation.Payload;
//import org.springframework.stereotype.Component;
//
///**
// * 借款结果消息消费
// *
// * @author liuchenglong
// * @date 2025-02-28 11:20
// */
//@Slf4j
//@Component
//public class RightInfoChangeConsumer {
//
//    @Autowired
//    private EquityService equityService;
//
//    public void receiveRightInfoChange(@Payload RightInfoChangeMessage message) {
//        log.info("收到权益消息:{}",  JSON.toJSONString(message));
//        equityService.handleRightInfoChangeNotify(message);
//    }
//
//
//
//    private LeLendResultMessage convertToLeLendResultMessage(Object message) {
//        if (message instanceof String) {
//            return JSON.parseObject((String) message, LeLendResultMessage.class);
//        }
//        return JSON.parseObject(JSON.toJSONString(message), LeLendResultMessage.class);
//    }
//}
