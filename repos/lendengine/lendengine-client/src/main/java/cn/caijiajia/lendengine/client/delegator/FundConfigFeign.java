package cn.caijiajia.lendengine.client.delegator;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Name: cn.caijiajia.lendengine.client.delegator<br>
 * Date: 2020-11-27<br>
 * Time: 11:07<br>
 *
 * @author zhangzhiwei
 */
@FeignClient(value = "fundconfig", path = "/fundconfig")
public interface FundConfigFeign {

    @GetMapping("/fundsSchedule/receiveFusingCommand")
    void sendToFundConfig();

}
