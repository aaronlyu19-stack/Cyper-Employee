package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.couponfront.common.req.CouponVerifyReq;
import cn.caijiajia.couponfront.common.resp.CouponVerifyResp;
import cn.caijiajia.couponfront.feignclient.CouponFrontFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 优惠券校验 client
 */
@Service
public class CouponfrontClient {

    @Autowired
    private CouponFrontFeignClient couponFrontFeignClient;

    public CouponVerifyResp couponVerity (CouponVerifyReq req){
        return couponFrontFeignClient.couponVerity(req);
    }
}
