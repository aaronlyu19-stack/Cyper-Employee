package cn.caijiajia.lendengine.feignclient;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.req.CouponAvailableReq;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.common.req.LendGetCouponListReq;
import cn.caijiajia.lendengine.common.resp.LendGetCouponListResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2018/8/13
 * @description
 */
@FeignClient(value = "lendengine", path = "/lendengine/coupon")
public interface LECouponFeignClient {


    /**
     * 获取已整理的优惠券列表
     * @param  params
     * request对象字段 {@link LendGetCouponListReq}
     * @return {@link LendGetCouponListResp}
     */
    @GetMapping("/coupon_list")
    LendGetCouponListResp getCouponList(@RequestParam Map<String,String> params);

    @PostMapping(value = "/lend/market/coupon")
    List<CouponInfoBo> getMarketCouponInfo(@Valid @RequestBody CouponAvailableReq couponAvailableReq);

    @PostMapping("/available")
    List<CouponInfoBo> availableCouponFilter(@RequestBody CouponFilterReq req);

}
