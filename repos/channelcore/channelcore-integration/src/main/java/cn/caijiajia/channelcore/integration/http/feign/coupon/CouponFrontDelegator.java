package cn.caijiajia.channelcore.integration.http.feign.coupon;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.BaseDelegator;
import cn.caijiajia.couponfront.common.req.CouponFilterReq;
import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.couponfront.feignclient.CouponFrontFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 调用CouponFront应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
@Slf4j
@Component("channelCouponFrontDelegator")
public class CouponFrontDelegator extends BaseDelegator {

    @Autowired
    private CouponFrontFeignClient couponFrontFeignClient;

    /**
     * 获取借款可用券
     *
     * @param couponFilterReq
     * @return
     */
    public List<CouponInfoVo> availableCoupons(CouponFilterReq couponFilterReq) {
        try {
            return couponFrontFeignClient.availableCouponFilter(couponFilterReq);
        } catch (Exception e) {
            log.warn("获取借款可用券信息异常", e);
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_COUPON_QUERY_ERROR);
        }
    }

}
