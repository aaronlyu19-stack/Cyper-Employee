package cn.caijiajia.repayfront.client;

import cn.caijiajia.coupon.commonv2.domain.vo.CouponVo;
import cn.caijiajia.coupon.feignclientv2.CouponFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/09/22 18:14
 */
@Service
public class CouponClient {

    @Autowired
    private CouponFeignClient couponFeignClient;

    /**
     * 获取券信息
     * @param couponId
     * @return
     */
    public CouponVo getCouponDetail(String couponId){
        return couponFeignClient.getCouponDetails(couponId);
    }

}
