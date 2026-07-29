package cn.caijiajia.channelcore.integration.http.feign.etunnel;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author xun.wang
 * @description TradedeskFeignClient
 * @date 2020/9/25 3:04 下午
 */
@FeignClient(name = "tradedesk", path = "/tradedesk")
public interface TradedeskFeignClient {

    @GetMapping("/mobile/getUserTags")
    String getUserByMobileMD5(@RequestParam("channel") String channel, @RequestParam("identifiers")String identifiers, @RequestParam("idType") String idType, @RequestParam("cols") String cols);
}
