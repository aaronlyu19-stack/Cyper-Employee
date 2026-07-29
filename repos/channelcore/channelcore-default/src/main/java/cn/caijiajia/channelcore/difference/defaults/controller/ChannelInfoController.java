package cn.caijiajia.channelcore.difference.defaults.controller;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.channel.impl.ChannelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@Slf4j
@RequestMapping("/channel")
public class ChannelInfoController {

    @Autowired
    private ChannelService channelService;
    @Autowired
    private ICardBasicService cardBasicService;

    /**
     * 客服查询API渠道信息接口
     */
    @GetMapping(value = "/info")
    public DefaultResponseBody getSignInfos(@RequestParam(value = "uid") String uid,
                                            @RequestParam("orderNo")String orderNo){
        log.info("客服查询API渠道信息 doing...uid={},orderNo={}",uid,orderNo);
        return channelService.getChannelInfo(uid,orderNo);
    }


    /**
     * 查询API用户渠道绑卡信息
     */
    @GetMapping(value = "/cardInfo")
    public QueryCardResponse getCardInfos(@RequestParam(value = "uid") String uid) {
        log.info("getCardInfos doing...uid={}", uid);
        return cardBasicService.getUserCards(uid);
    }



}
