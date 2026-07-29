package cn.caijiajia.hbloandeal.delegator;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * Created by yuzhimin
 */
@FeignClient(name = "advertiseview", path = "/advertiseview")
public interface AdvertiseViewFeignClient {

    @GetMapping("/cornermarks/get/{uid}/{bizKeys}")
    Map<String, String> getCornerMark(@PathVariable("uid") String uid, @PathVariable("bizKeys") String bizKeys);

}