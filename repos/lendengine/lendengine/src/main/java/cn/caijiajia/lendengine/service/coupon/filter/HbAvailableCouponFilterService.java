package cn.caijiajia.lendengine.service.coupon.filter;

import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponConstants;
import cn.caijiajia.lendengine.common.constant.CouponUseLimitEnum;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.lendcommonservice.util.SpringContextHelper;
import cn.caijiajia.lendengine.service.coupon.check.CouponUseLimitCheck;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author 黄昊
 * @date 2024/6/18 2:21 PM
 */
@Service
@Slf4j
public class HbAvailableCouponFilterService {


    @Autowired
    private LogMonitorService logMonitorService;

    /**
     * build 校验项 解析coupon返回的校验条件
     * 校验顺序：业务类型>利率>银行/资方是否支持>是否首次使用>是否满额>金额>期数
     *
     * @param useConditionsInfo 优惠券自身使用限制
     * @param couponInfoBo      优惠券详情信息
     * @return List<String>   限制条件处理工厂集合
     */
    public List<String> hbBuildUseCheckList(UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        List<String> checkList = Lists.newArrayList();
        if (Objects.nonNull(useConditionsInfo.getApplyToBizTypes())) {
            checkList.add(CouponUseLimitEnum.APPLY_TO_BIZ_TYPES.getFilterServiceBeanName());
        }
        if (CouponType.FIXED_RATE_COUPON.name().equals(couponInfoBo.getType()) || CouponType.INTEREST_DISCOUNT_COUPON.name().equals(couponInfoBo.getType())
                || CouponType.INTEREST_RATE_DISCOUNT.name().equals(couponInfoBo.getType()) || CouponType.YHQ_FEERATE.name().equals(couponInfoBo.getType())) {
            checkList.add(CouponUseLimitEnum.SPECIFIC_COUPON_TYPES.getFilterServiceBeanName());
        }
        if (useConditionsInfo.isFullMinus() || useConditionsInfo.getFirstLoan() != null) {
            checkList.add(CouponUseLimitEnum.FULL_MINUS_OR_FIRST_LOAN.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getMinLoan()) || Objects.nonNull(useConditionsInfo.getMaxLoan())) {
            checkList.add(CouponUseLimitEnum.LEND_AMOUNT.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getMinStages()) || Objects.nonNull(useConditionsInfo.getMaxStages())) {
            checkList.add(CouponUseLimitEnum.LEND_STAGE.getFilterServiceBeanName());
        }
        return checkList;
    }

    public List<CouponInfoBo> checkLimitCouponList(Map<String, Object> couponMap, CouponFilterReq couponFilterReq) {
        List<CouponInfoBo> couponInfoList = JSON.parseArray(JSON.toJSONString(couponMap.get(CouponConstants.COUPONS)), CouponInfoBo.class);
        if (CollectionUtils.isEmpty(couponInfoList)) {
            return null;
        }

        couponInfoList.forEach(couponInfoVo -> {
            couponInfoVo.setUseConditionInfo(JSON.parseArray(couponInfoVo.getUseConditions(), UseConditionsBo.class));

            // 优惠券限制使用条件
            List<UseConditionsBo> useConditions = couponInfoVo.getUseConditionInfo();
            if (CollectionUtils.isEmpty(useConditions)) {
                return;
            }

            // 根据还呗借款限制使用条件，获取对应的限制项进行校验
            UseConditionsBo useConditionsInfo = useConditions.get(0);
            couponInfoVo.setMinLoan(useConditionsInfo.getMinLoan());
            List<String> useCheckList = hbBuildUseCheckList(useConditionsInfo, couponInfoVo);

            log.info("当前校验项:{},{}", JSON.toJSONString(couponFilterReq), JSON.toJSONString(useCheckList));
            if (CollectionUtils.isEmpty(useCheckList)) {
                return;
            }

            // 优惠券各项检查，只要有一项不满足就不可用
            useCheckList(useCheckList, couponFilterReq, useConditionsInfo, couponInfoVo);
        });
        return couponInfoList;
    }


    /**
     * 优惠券各项检查
     *
     * @param useCheckList      检验项
     * @param couponFilterReq   优惠券是否可用入参
     * @param useConditionsInfo 优惠券限制信息
     * @param couponInfoBo      优惠券详情信息
     */
    public void useCheckList(List<String> useCheckList, CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        // 只要有一项不满足就不可用
        for (String useCheckInfo : useCheckList) {
            CouponUseLimitCheck couponUseLimitCheck = SpringContextHelper.getBean(useCheckInfo);
            boolean checkResult;
            try {
                checkResult = couponUseLimitCheck.couponUseCheck(couponFilterReq, useConditionsInfo, couponInfoBo);
            } catch (Exception e) {
                log.error("券信息校验异常,uid:{},券信息:{},校验项:{}", couponFilterReq.getUid(), couponInfoBo, useCheckInfo, e);
                couponInfoBo.setEffective(false);
                break;
            }
            if (!checkResult) {
                couponInfoBo.setEffective(false);
                logMonitorService.filterCouponNotAvailableLog(couponInfoBo, couponFilterReq.getUid(), LogMonitorService.HB_PAY, couponFilterReq);
                log.info("券信息校验不通过,uid:{},券信息:{},校验项:{}", couponFilterReq.getUid(), couponInfoBo, useCheckInfo);
                break;
            }
        }
    }
}
