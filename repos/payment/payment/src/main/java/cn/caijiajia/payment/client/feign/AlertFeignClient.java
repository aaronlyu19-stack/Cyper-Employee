package cn.caijiajia.payment.client.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-08-09
 */
@FeignClient(value = LocalServiceConstant.ALERT_SERVICE_NAME, path = LocalServiceConstant.ALERT_ROOT_URL)
public interface AlertFeignClient {

    @RequestMapping(value = "/pushMsg/sendEmails", method = RequestMethod.POST)
    void sendEmail(@RequestBody Map<String, Object> request);
}

