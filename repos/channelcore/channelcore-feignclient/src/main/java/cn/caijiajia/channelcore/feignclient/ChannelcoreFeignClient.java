package cn.caijiajia.channelcore.feignclient;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.YzfWithHoldApplyResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.YzfWithHoldResultResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author shaowei.duan
 */
@FeignClient(name = "channelcore", path = "/channelcore")
public interface ChannelcoreFeignClient {
	
	/** 案例 **/
    /*@PostMapping( value = "/webvo/defaults/HellWordJsonObjectRequest" , consumes = {MediaType.APPLICATION_JSON_UTF8_VALUE})
    HellWordJsonObjectResponse invokingChannelcore(@RequestBody HellWordJsonObjectRequest request);*/

    /** 代扣申请 **/
    @GetMapping( value = "/tcjr/withHoldApply" , consumes = {MediaType.APPLICATION_JSON_UTF8_VALUE})
    YzfWithHoldApplyResp withHoldApply(@RequestParam("orderNo") String var1, @RequestParam("deductSeqNo") String var2);

    /** 代扣结果查询 **/
    @GetMapping( value = "/tcjr/withHoldResult" , consumes = {MediaType.APPLICATION_JSON_UTF8_VALUE})
    YzfWithHoldResultResp withHoldResult(@RequestParam("orderNo") String var1, @RequestParam("deductSeqNo") String var2);

    /** 获取撞库结果 **/
    @GetMapping( value = "/access" , consumes = {MediaType.APPLICATION_JSON_UTF8_VALUE})
    DefaultResponseBody getAccessResult(@RequestBody AccessExtendRequest accessV1Request);

    /**
     * 查询API用户渠道绑卡信息
     * @param uid
     * @return
     */
    @GetMapping(value = "/channel/cardInfo")
    QueryCardResponse getCardInfos(@RequestParam(value = "uid") String uid);

}
