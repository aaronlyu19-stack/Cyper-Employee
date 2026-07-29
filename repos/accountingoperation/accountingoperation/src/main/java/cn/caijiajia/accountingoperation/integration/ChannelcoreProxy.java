package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.feignclient.ChannelcoreFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/8 12:02
 */
@Slf4j
@Service
public class ChannelcoreProxy {


    @Autowired
    private ChannelcoreFeignClient channelcoreFeignClient;

    /**
     * 账户查询
     *
     * @param uid
     * @return
     */
    public QueryCardResponse getChannelCardInfo(String uid) {
        return channelcoreFeignClient.getCardInfos(uid);
    }
}
