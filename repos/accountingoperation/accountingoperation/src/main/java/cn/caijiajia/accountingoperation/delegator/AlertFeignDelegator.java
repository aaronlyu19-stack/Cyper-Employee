package cn.caijiajia.accountingoperation.delegator;

import org.springframework.cloud.openfeign.FeignClient;

/**
 * date 2019/6/27
 * time 下午2:28
 *
 * @author lilongsheng
 */

@FeignClient(value = "alert", path = "/alert")
public interface AlertFeignDelegator {
    /**
     * 发送邮件
     */
//    @PostMapping(value = "/sendAlert")
//    void sendAlert(@RequestParam("map") Map<String, Object> map);
}
