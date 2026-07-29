package cn.caijiajia.hbloandeal.delegator;

import com.alibaba.fastjson.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * @ClassName CouponDelegator
 * @Author wangzhenbin
 * @Date 2019/3/18 10:49 AM
 * @Version 1.0
 **/
@FeignClient(name = "coupon", path = "/coupon")
public interface CouponFeignClient {

    @GetMapping("/coupon/coupon/{couponId}")
    JSONObject getCoupon(@PathVariable("couponId") String couponId);

}
