package cn.caijiajia.user.feignclient;

import cn.caijiajia.user.common.constant.ServiceConstant;
import cn.caijiajia.user.common.resp.IpAggregationQueryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 反欺诈相关Feign接口
 *
 * @author wuyichao
 * @date 2026/02/03
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL + "/antifraud")
public interface AntiFraudFeignClient {

    /**
     * 查询指定IP在最近1小时内的不同用户数
     *
     * @param ip  IP地址
     * @param uid 用户UID
     * @return 查询结果
     */
    @GetMapping("/ipaggr/query")
    IpAggregationQueryResponse queryIpAggregation(@RequestParam("ip") String ip, @RequestParam("uid") String uid);
}

