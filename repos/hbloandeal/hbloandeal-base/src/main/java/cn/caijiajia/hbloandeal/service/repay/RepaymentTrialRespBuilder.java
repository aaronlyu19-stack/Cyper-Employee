package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.couponfront.common.constant.enums.CouponStatusEnum;
import cn.caijiajia.couponfront.common.resp.CouponVerifyResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.CouponFeignClient;
import cn.caijiajia.hbloandeal.lend.resp.RepaymentTrialResp;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.Streams;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-09-09 15:07
 * @Description:
 */
@Service
public class RepaymentTrialRespBuilder {

    @Autowired
    private CouponFeignClient couponFeignClient;
    @Autowired
    private Configs configs;


    public RepaymentTrialResp buildRepaymentTrialResp(RepayTrialResp repayTrialResp) {
        RepaymentTrialResp repaymentTrialResp = RepaymentTrialResp.builder().build();
        if (repayTrialResp == null) {
            return repaymentTrialResp;
        }

        // 全部优惠券列表
        List<CouponVerifyResp.CouponVerify> couponVerifyList = repayTrialResp.getCouponVerifyList();
        if (CollectionUtils.isEmpty(couponVerifyList)) {
            return repaymentTrialResp;
        }

        repaymentTrialResp.setCouponBoList(this.buildRepayCouponList(repayTrialResp));

        return repaymentTrialResp;
    }

    /**
     * @param repayTrialResp 中台返回优惠券列表信息
     * @return 创建返回给客户端的还款优惠券列表信息
     */
    public List<RepaymentTrialResp.RepayCoupon> buildRepayCouponList(RepayTrialResp repayTrialResp) {
        List<CouponVerifyResp.CouponVerify> couponVerifyList = repayTrialResp.getCouponVerifyList();

        // 不可用的优惠券列表
        List<CouponVerifyResp.CouponVerify> notAvailCoupons = couponVerifyList.stream()
                .filter(couponVerify -> CouponStatusEnum.NOT_AVAILABLE.equals(couponVerify.getCouponStatus()))
                .collect(Collectors.toList());

        // 可用的优惠券列表
        List<CouponVerifyResp.CouponVerify> availCoupons = Lists.newArrayList(Sets.difference(Sets.newHashSet(couponVerifyList), Sets.newHashSet(notAvailCoupons)));

        // 全部优惠券金额映射
        Map<String, Integer> paymentAmountMaps = Maps.newHashMap();
        repayTrialResp.getPaymentTypeList().forEach(paymentTypes -> Optional.ofNullable(paymentTypes).orElseGet(Lists::newArrayList).forEach(paymentType -> {
            if (PayType.COUPON_PAY.equals(paymentType.getPayType())) {
                paymentAmountMaps.put(paymentType.getPaymentId(), paymentType.getPayemntAmount());
            }
        }));

        // 按照优惠券金额倒序
        availCoupons.sort((coupon1, coupon2) -> {
            Integer paymentAmount1 = paymentAmountMaps.getOrDefault(coupon1.getCoupon().getCouponId(), 0);
            Integer paymentAmount2 = paymentAmountMaps.getOrDefault(coupon2.getCoupon().getCouponId(), 0);
            return paymentAmount2.compareTo(paymentAmount1);
        });

        List<CouponVerifyResp.CouponVerify> totalCoupons = Lists.newArrayList();
        CollectionUtils.addAll(totalCoupons, availCoupons);
        CollectionUtils.addAll(totalCoupons, notAvailCoupons);
        if (CollectionUtils.isEmpty(totalCoupons)) {
            return null;
        }
        return Streams.mapWithIndex(totalCoupons.stream(), (couponVerify, index) -> buildRepayCoupon(couponVerify, paymentAmountMaps, index)).collect(Collectors.toList());
    }


    private RepaymentTrialResp.RepayCoupon buildRepayCoupon(CouponVerifyResp.CouponVerify couponVerify, Map<String, Integer> paymentAmountMaps, long index) {
        String couponId = couponVerify.getCoupon().getCouponId();

        JSONObject jsonObj = couponFeignClient.getCoupon(couponId);
        if (jsonObj == null) {
            throw new CjjClientException(ErrorResponseConstants.COUPON_ID_ERROR_CODE, ErrorResponseConstants.COUPON_ID_ERROR_MSG);
        }
        boolean effective = CouponStatusEnum.AVAILABLE.equals(couponVerify.getCouponStatus());

        String valueStr;
        if(AppVersionConfig.supported(AppVersionEnum.COUPONS_SHOW_LIST, configs)){
            valueStr = JSON.parseObject(jsonObj.getString("mainTitle")).getString("content");
        }else {
            valueStr = jsonObj.getString("valueStr");
        }

        return RepaymentTrialResp.RepayCoupon.builder()
                .effectiveTimeslot(jsonObj.getString("effectiveTimeslot"))
                .couponId(couponId)
                .type(jsonObj.getString("type"))
                .desp(jsonObj.getString("desp"))
                .effective(effective)
                .name(jsonObj.getString("name"))
                .value(paymentAmountMaps.getOrDefault(couponId, 0))
                .valueStr(valueStr)
                .subTitle(jsonObj.getString("subTitle"))
                .status(couponVerify.getCouponStatus().name())
                .selected(effective ? index == 0 : effective)
                .couponItem("-" + LoandealUtils.decimalFormatFromFen(paymentAmountMaps.getOrDefault(couponId, 0)))
                .build();
    }

}
