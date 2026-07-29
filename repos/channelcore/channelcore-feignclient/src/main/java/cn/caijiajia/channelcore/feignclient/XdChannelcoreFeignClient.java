package cn.caijiajia.channelcore.feignclient;

import cn.caijiajia.channelcore.req.UserMappingQueryRequest;
import cn.caijiajia.channelcore.resp.UserMappingQueryResponse;
import cn.caijiajia.channelcore.resp.XdFeatureResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * <pre>
 * 小贷channelcore服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/7/19
 */
@FeignClient(name = "xdchannelcore", path = "/xdchannelcore")
public interface XdChannelcoreFeignClient {

    /**
     * 用户映射关系查询
     *
     * @param userMappingQueryRequest 查询参数
     * @return 用户映射关系
     **/
    @PostMapping(value = "/operation/queryUserMapping")
    UserMappingQueryResponse queryUserMapping(@RequestBody UserMappingQueryRequest userMappingQueryRequest);

    /**
     * 用户在渠道的uid
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return 渠道的uid
     */
    @GetMapping(value = "/feature/channel/uid")
    XdFeatureResp getChannelUid(@RequestParam(value = "uid") String uid, @RequestParam(value = "channel") String channel);

    /**
     * 用户在渠道的订单号
     *
     * @param orderNo 订单号
     * @param channel 渠道
     * @return 渠道的订单号
     */
    @GetMapping(value = "/feature/channel/orderNo")
    XdFeatureResp getChannelOrderNo(@RequestParam(value = "orderNo") String orderNo, @RequestParam(value = "channel") String channel);

}
