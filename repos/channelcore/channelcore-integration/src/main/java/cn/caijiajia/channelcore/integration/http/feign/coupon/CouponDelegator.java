package cn.caijiajia.channelcore.integration.http.feign.coupon;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.BaseDelegator;
import cn.caijiajia.coupon.commonv2.domain.vo.CouponVo;
import cn.caijiajia.coupon.commonv2.req.CouponVoQueryReq;
import cn.caijiajia.coupon.feignclientv2.CouponFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 调用Coupon应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
@Slf4j
@Component("channelCouponDelegator")
public class CouponDelegator extends BaseDelegator {

    @Autowired
    private CouponFeignClient couponFeignClient;

    /**
     * 根据券ID查询券明细
     *
     * @param couponId
     * @return
     */
    public CouponVo getCouponDetails(String couponId) {
        try {
            return couponFeignClient.getCouponDetails(couponId);
        } catch (Exception e) {
            log.warn("获取券信息异常", e);
            throw new ServiceException(ChannelBusinessErrorEnum.COUPON_QUERY_ERROR);
        }
    }

    /**
     * 查询uid所有可用券列表
     *
     * @param uid
     * @return
     */
    public List<CouponVo> queryCouponVO(String uid) {
        try {
            CouponVoQueryReq couponVoQueryReq = new CouponVoQueryReq();
            couponVoQueryReq.setUid(uid);
            couponVoQueryReq.setFilterApplyToApp(true);
            couponVoQueryReq.setFilterDisabled(true);
            return couponFeignClient.queryCouponVO(couponVoQueryReq);
        } catch (Exception e) {
            log.warn("获取券信息异常", e);
            throw new ServiceException(ChannelBusinessErrorEnum.COUPON_QUERY_ERROR);
        }
    }
}
