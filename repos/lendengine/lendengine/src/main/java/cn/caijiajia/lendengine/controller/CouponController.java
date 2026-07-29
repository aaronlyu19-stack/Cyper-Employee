package cn.caijiajia.lendengine.controller;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.req.CouponAvailableReq;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.common.req.LendGetCouponListReq;
import cn.caijiajia.lendengine.common.resp.LendGetCouponListResp;
import cn.caijiajia.lendengine.service.coupon.AvailableCouponFilterService;
import cn.caijiajia.lendengine.service.coupon.LendCouponService;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

import static cn.caijiajia.lendengine.controller.util.LERespUtil.respSuccess;

/**
 * 优惠券相关接口
 *
 * @author liMingLiang
 * @date 2018/8/13
 * @description
 */
@RestController
@RequestMapping("/coupon")
@Slf4j
public class CouponController {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private AvailableCouponFilterService availableCouponFilterService;

    @Autowired
    private LendCouponService lendCouponService;

    /**
     * 获取已整理的优惠券列表
     *
     * @param req
     * @return
     */
    @Deprecated
    @RequestMapping(value = "/coupon_list", method = RequestMethod.GET)
    public LendGetCouponListResp getCouponList(@Valid LendGetCouponListReq req) {
        return respSuccess(LendGetCouponListResp.builder()
                .build());
    }


    /**
     * 校验优惠券是否可用(包掉获取优惠券&校验逻辑，根据调用方的要求对获取到的可用优惠券进行过滤)
     *
     * @param couponFilterReq 用户借款参数
     * @return 返回借款可用优惠券列表
     */
    @PostMapping(value = "/available")
    public List<CouponInfoBo> availableCouponFilter(@Valid @RequestBody CouponFilterReq couponFilterReq) {
        long start = System.currentTimeMillis();

        List<CouponInfoBo> couponInfoBos = availableCouponFilterService.filterAvailableCoupon(couponFilterReq);

        //优惠券耗时监控
        logMonitorService.availableCouponFilterMonitoring(start, couponFilterReq);
        return couponInfoBos;
    }

    /**
     * 获取借款营销优惠券总抵扣金额
     *
     * @param couponAvailableReq 优惠券是否可用请求
     */
    @PostMapping(value = "/lend/market/coupon")
    public List<CouponInfoBo> getMarketCouponInfo(@Valid @RequestBody CouponAvailableReq couponAvailableReq) {
        long start = System.currentTimeMillis();

        List<CouponInfoBo> marketCouponInfo = lendCouponService.getMarketCouponInfo(couponAvailableReq);

        //营销优惠券耗时监控
        logMonitorService.marketCouponInfoMonitoring(start, couponAvailableReq);
        return marketCouponInfo;
    }
}
