package cn.caijiajia.hbloandeal.service.lendv3.coupon.impl;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.hbloandeal.lend.v3.CouponMarket;
import cn.caijiajia.hbloandeal.lend.v3.CouponThresholdInfo;
import cn.caijiajia.hbloandeal.lend.v3.LendCouponMarketStrategy;
import cn.caijiajia.hbloandeal.service.lendv3.coupon.ILendCouponMarketManage;
import cn.caijiajia.hbloandeal.service.lendv3.coupon.LendCouponMarketManage;
import cn.caijiajia.hbloandeal.service.lendv3.coupon.LendCouponMarketService;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 *
 * @author: gyk
 * @describle: 可用金额 > 优惠券最低门槛 > 借款金额
 *
 **/
@Slf4j
@Service("lendCouponMinThreshold")
public class LendCouponMinThresholdService implements ILendCouponMarketManage {

    @Autowired
    private LendCouponMarketService lendCouponMarketService;

    @Override
    public CouponMarket executionStrategy(LendCouponMarketStrategy req) {
        //对优惠券列表改刀
        CouponThresholdInfo couponThresholdInfo = lendCouponMarketService.getCouponThresholdInfo(req.getCouponInfoVos());

        //优惠券列表里最小门槛优惠券信息
        List<CouponThresholdInfo.MinThresholdInfo> minThresholdInfoList = couponThresholdInfo.getMinThresholdInfoList();
        Integer transAmount = couponThresholdInfo.getMinThresholdInfoList().get(0).getMinLoan();
        List<CouponInfoVo> ableCouponDomList = minThresholdInfoList.stream().map(CouponThresholdInfo.MinThresholdInfo::getCouponInfoVo).collect(Collectors.toList());

        //调用couponFront获取实际减免金额
        transAmount = MoneyUtil.yuan2Fen(transAmount);
        List<CouponInfoVo> reductionCouponList = lendCouponMarketService.queryReductionCouponList(req.getBusinessType(),transAmount,ableCouponDomList,req);
        log.info("获取优惠券实际减免金额:{}",JSON.toJSONString(reductionCouponList));

        //过滤不可用的
        reductionCouponList = Optional.ofNullable(reductionCouponList).orElse(Collections.emptyList()).stream().filter(x->BooleanUtils.isTrue(x.getEffective())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(reductionCouponList)){
            return null;
        }
        //所有实际减免金额都是0
        if (reductionCouponList.stream().allMatch(x->"0".equals(x.getDiscountAmount()))){
            return CouponMarket.builder().message(LendCouponMarketManage.DEFAULT_SCENE_MESSAGE).build();
        }
        //调用策略
        return lendCouponMarketService.querySparklingResult(req,transAmount,false,req.getRepayPlanInfoList(),reductionCouponList);
    }
}
