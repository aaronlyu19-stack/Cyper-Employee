package cn.caijiajia.hbloandeal.service.lendv3.coupon.impl;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.hbloandeal.lend.v3.CouponMarket;
import cn.caijiajia.hbloandeal.lend.v3.CouponThresholdInfo;
import cn.caijiajia.hbloandeal.lend.v3.LendCouponMarketStrategy;
import cn.caijiajia.hbloandeal.lend.v3.LendCouponSceneSparklingResponse;
import cn.caijiajia.hbloandeal.service.lendv3.coupon.ILendCouponMarketManage;
import cn.caijiajia.hbloandeal.service.lendv3.coupon.LendCouponMarketManage;
import cn.caijiajia.hbloandeal.service.lendv3.coupon.LendCouponMarketService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * @author: gyk
 * @describle: 1前提条件： 最高可借> 借款金额 >= 最低门槛 （任意一张满足即可）
 * 2 筛选逻辑：优惠券的最高门槛>=最高可借金额  >= 最低门槛（每张券）
 * 3. 此时的优惠券张数> 配置值
 * 上述条件，依次满足执行下一项
 **/
@Slf4j
@Service("lendCouponMaxReduction")
public class LendCouponMaxReductionService implements ILendCouponMarketManage {

    @Autowired
    private LendCouponMarketService lendCouponMarketService;

    @Override
    public CouponMarket executionStrategy(LendCouponMarketStrategy req) {
        List<CouponInfoVo> couponInfoVos = req.getCouponInfoVos();
        LendCouponSceneSparklingResponse couponSceneResponse = req.getCouponSceneResponse();
        //获取策略筛选后的优惠券id
        List<CouponInfoVo> resultCouponList = lendCouponMarketService.queryFeeCalculationNeedsCoupons(couponSceneResponse.getCouponSparklingRespInfoList(), couponInfoVos);
        if (CollectionUtils.isEmpty(resultCouponList)) {
            return null;
        }
        CouponThresholdInfo couponThresholdInfo = lendCouponMarketService.getCouponThresholdInfo(resultCouponList);
        List<CouponThresholdInfo.MaxThresholdInfo> maxThresholdInfoList = couponThresholdInfo.getMaxThresholdInfoList();
        CouponInfoVo resultMaxThresholdInfo = maxThresholdInfoList.stream().map(CouponThresholdInfo.MaxThresholdInfo::getCouponInfoVo).sorted(Comparator.comparing(CouponInfoVo::getEffectiveTo)).collect(Collectors.toList()).get(0);
        //获取优惠券实际减免金额
        List<CouponInfoVo> reductionCouponList = lendCouponMarketService.queryReductionCouponList(req.getBusinessType(), req.getMaxAmount(), Lists.newArrayList(resultMaxThresholdInfo), req);
        log.info("获取优惠券实际减免金额:{}", JSON.toJSONString(reductionCouponList));
        //过滤不可用的
        reductionCouponList = Optional.ofNullable(reductionCouponList).orElse(Collections.emptyList()).stream().filter(x -> BooleanUtils.isTrue(x.getEffective())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(reductionCouponList)) {
            return null;
        }
        //所有实际减免金额都是0
        if (reductionCouponList.stream().allMatch(x -> "0".equals(x.getDiscountAmount()))) {
            return CouponMarket.builder().message(LendCouponMarketManage.DEFAULT_SCENE_MESSAGE).build();
        }
        //调用策略
        return lendCouponMarketService.querySparklingResult(req, req.getMaxAmount(),true, req.getRepayPlanInfoList(), reductionCouponList);
    }
}
