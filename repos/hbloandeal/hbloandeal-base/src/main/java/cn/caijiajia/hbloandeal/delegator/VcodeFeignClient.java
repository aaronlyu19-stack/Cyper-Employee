package cn.caijiajia.hbloandeal.delegator;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * Created by gyk
 */
@FeignClient(name = "vcode", path = "vcode")
public interface VcodeFeignClient {

    @PostMapping("/verify")
    void verifyCode(@RequestBody Map<String, String> param);

    @PostMapping("/send")
    String sendCode(Map<String, String> params);
}
