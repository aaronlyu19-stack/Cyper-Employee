package cn.caijiajia.customercenter.card.controller;

import cn.caijiajia.customercenter.base.msg.CardBinMsg;
import cn.caijiajia.customercenter.card.consumer.CardBinConsumer;
import cn.caijiajia.customercenter.card.consumer.DeleteCardConsumer;
import cn.caijiajia.customercenter.customer.consumer.CustomerConsumer;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 测试controller 用来测试消息，job等相关的方法
 *
 * @author 黄昊
 * @date 2024/5/8 10:02 AM
 */
@RestController
@Api(tags = " 测试controller 用来测试消息，job等相关的方法")
public class TestController {

    @Resource
    private CardBinConsumer cardBinConsumer;

    @Resource
    private DeleteCardConsumer deleteCardConsumer;

    @Resource
    private CustomerConsumer customerConsumer;



    /**
     * 接收卡bin信息并进行处理-测试
     *
     * @param msg
     */
    @GetMapping(value = "/testReceiveCardBinInfo")
    public void testReceiveCardBinInfo(String msg) {
        cardBinConsumer.receiveCardBinInfo(JSON.parseObject(msg, CardBinMsg.class));
    }

    /**
     * 接收删除卡信息并进行处理-测试
     *
     * @param msg
     */
    @GetMapping(value = "/testReceiveDeleteCardMsg")
    public void testReceiveDeleteCardMsg(String msg) {
        deleteCardConsumer.receiveDeleteCardMsg(JSON.parseObject(msg));
    }

    /**
     * 接收用户关闭信息并进行处理-测试
     *
     * @param msg
     */
    @GetMapping(value = "/testReceiveUserCloseMsg")
    public void testReceiveUserCloseMsg(String msg) {
        deleteCardConsumer.receiveUserCloseMsg(msg);
    }


    /**
     * 接收用户修改手机号并进行处理-测试
     *
     * @param msg   手机号变更消息
     */
    @GetMapping(value = "/testReceiveMobileChangeSuccess")
    public void receiveMobileChangeSuccess(String msg) {
        customerConsumer.receiveMobileChangeSuccess(JSON.parseObject(msg));
    }


}

