package cn.caijiajia.hbloandeal.service.lendv2.component.transfer;

import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import cn.caijiajia.lendengine.common.resp.LendGetCouponListResp;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * LendGetCouponListResp2CouponListTransfer - LendGetCouponListResp->List<Coupon>
 *
 * @author: huang_jiangling
 * @date: 2019/11/13
 **/
public class LendGetCouponListResp2CouponListTransfer implements Transfer<LendGetCouponListResp, List<CouponBo>> {

    @Override
    public List<CouponBo> transfer(LendGetCouponListResp lendGetCouponListResp) {

        return Optional.ofNullable(lendGetCouponListResp)
                .map(LendGetCouponListResp::getCouponBoList)
                .orElse(Lists.newArrayList())
                .stream()
                .map(input -> CouponBo.builder()
                        .effectiveTimeslot(input.getEffectiveTimeslot())
                        .couponId(input.getCouponId())
                        .subTitle(input.getSubTitle())
                        .type(input.getType())
                        .desp(input.getDesp())
                        .effective(input.isEffective())
                        .name(input.getName())
                        .valueStr(input.getValueStr())
                        .status(input.getStatus())
                        .selected(false)
                        .lendPageTitle(input.getLendPageTitle())
                        .build())
                .collect(Collectors.toList());
    }
}
