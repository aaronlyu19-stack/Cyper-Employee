package cn.caijiajia.lendengine.service.coupon;

import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.coupon.feignclient.CouponFeignClient;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.MainTitleInfo;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponConstants;
import cn.caijiajia.lendengine.common.constant.CouponUseLimitEnum;
import cn.caijiajia.lendengine.common.constant.UseCouponBusinessTypeEnum;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.lendcommonservice.util.SpringContextHelper;
import cn.caijiajia.lendengine.service.coupon.check.CouponUseLimitCheck;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 获取用户可用优惠券 - 包了获取优惠券和过滤的逻辑，根据调用方的要求返回对应的券
 *
 * @author 黄昊
 * @date 2024/6/11 10:59 AM
 */
@Service
@Slf4j
public class AvailableCouponFilterService {

    @Autowired
    private CouponFeignClient couponFeignClient;

    @Resource
    private LogMonitorService logMonitorService;

    /**
     * @param couponFilterReq
     * @return
     */
    @FlowNode(nodeId = CouponConstants.COUPONFRONT_COUPON_FILTER, contextSourceType =
            ContextSourceType.METHOD_PARAM)
    public List<CouponInfoBo> filterAvailableCoupon(@FlowNodeBizData(type = ContextBizDataType.PROXY) CouponFilterReq couponFilterReq) {

        if (StringUtils.isBlank(couponFilterReq.getBizSerial())) {
            couponFilterReq.setBizSerial(UUID.randomUUID().toString());
        }
        // 获取用户的可用优惠券
        Map<String, Object> couponMap = couponFeignClient.getRpcUserAvailableCoupons(couponFilterReq.getUid(), couponFilterReq.getType(), null, null);
        if (couponMap == null || couponMap.isEmpty()) {
            return new ArrayList<>();
        }

        // 根据业务类型获取对应的处理类
        AvailableCouponFilterFactory couponFilterFactory = SpringContextHelper.getBean(UseCouponBusinessTypeEnum.valueOf(couponFilterReq.getBizType()).getBeanName());

        // 过滤处理
        return couponFilterFactory.availableCoupons(couponMap, couponFilterReq);
    }


    /**
     * build 校验项
     *
     * @param useConditionsInfo 优惠券自身使用限制
     * @param couponInfoBo
     * @return List<String>   限制条件处理工厂集合
     */
    public List<String> buildUseCheckList(UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {

        List<String> checkList = Lists.newArrayList();
        if (CouponType.TRADE_FULL_MINUS.name().equals(couponInfoBo.getType())) {
            checkList.add(CouponUseLimitEnum.TRADE_FULL_MINUS_TRANS_AMOUNT.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getMinTrade()) || Objects.nonNull(useConditionsInfo.getMaxTrade())) {
            checkList.add(CouponUseLimitEnum.TRADE_AMOUNT.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getMinTradeStage()) || Objects.nonNull(useConditionsInfo.getMaxTradeStage())) {
            checkList.add(CouponUseLimitEnum.TRADE_STAGE.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getTradeTypes())) {
            checkList.add(CouponUseLimitEnum.TRADE_TYPE.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getDcpAccountTypes())) {
            checkList.add(CouponUseLimitEnum.DCP_ACCOUNT_TYPES.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getDcpPayChannels())) {
            checkList.add(CouponUseLimitEnum.PAY_CHANNELS.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getDcpSupportMerchants())) {
            checkList.add(CouponUseLimitEnum.SUPPORT_CHANNELS.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getMallPayRange()) &&
                CouponConstants.MALL_PAY_RANGE_GOODS.equals(useConditionsInfo.getMallPayRange()) &&
                Objects.nonNull(useConditionsInfo.getGoodId())) {
            checkList.add(CouponUseLimitEnum.GOODS_IDS.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getMallPayRange()) &&
                CouponConstants.MALL_PAY_RANGE_PAGE.equals(useConditionsInfo.getMallPayRange()) &&
                Objects.nonNull(useConditionsInfo.getPageId())) {
            checkList.add(CouponUseLimitEnum.PAGE_IDS.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getDiscountRatioLimitValue())) {
            checkList.add(CouponUseLimitEnum.DISCOUNT_RATIO_LIMIT_VALUE.getFilterServiceBeanName());
        }
        if (CouponType.TRADE_FULL_MINUS.name().equals(couponInfoBo.getType())) {
            checkList.add(CouponUseLimitEnum.TRADE_FULL_MINUS_STAGE_AMOUNT.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getMinLoan()) || Objects.nonNull(useConditionsInfo.getMaxLoan())) {
            checkList.add(CouponUseLimitEnum.LEND_AMOUNT.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getMinStages()) || Objects.nonNull(useConditionsInfo.getMaxStages())) {
            checkList.add(CouponUseLimitEnum.LEND_STAGE.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getApplyToBizTypes())) {
            checkList.add(CouponUseLimitEnum.APPLY_TO_BIZ_TYPES.getFilterServiceBeanName());
        }
        if (Objects.nonNull(useConditionsInfo.getFixedFeerate()) || Objects.nonNull(useConditionsInfo.getFeerateDiscount())) {
            checkList.add(CouponUseLimitEnum.SPECIFIC_COUPON_TYPES.getFilterServiceBeanName());
        }
        return checkList;
    }

    /**
     * 过滤并检查优惠券列表，排除不满足使用条件的优惠券。
     *
     * @param couponMap       优惠券信息的映射，包含所有优惠券的详细信息。
     * @param couponFilterReq 优惠券过滤请求对象，包含用于过滤和检查优惠券的条件。
     * @return 经过过滤和检查后的可用优惠券列表。
     */
    public List<CouponInfoBo> passUseCheckLimitCouponList(Map<String, Object> couponMap, CouponFilterReq couponFilterReq) {
        // 将couponMap中的优惠券信息转换为CouponInfoBo对象的列表
        List<CouponInfoBo> couponInfoList = JSON.parseArray(JSON.toJSONString(couponMap.get(CouponConstants.COUPONS)), CouponInfoBo.class);
        // 如果优惠券列表为空，则直接返回null
        if (CollectionUtils.isEmpty(couponInfoList)) {
            return null;
        }
        // 使用流对优惠券列表进行过滤和检查
        return couponInfoList.stream().filter(couponInfoVo -> {
            // 解析并设置优惠券的使用条件和主标题信息
            couponInfoVo.setUseConditionInfo(JSON.parseArray(couponInfoVo.getUseConditions(), UseConditionsBo.class));
            couponInfoVo.setMainTitleInfo(JSON.parseObject(couponInfoVo.getMainTitle(), MainTitleInfo.class));

            // 获取优惠券的使用条件列表
            List<UseConditionsBo> useConditions = couponInfoVo.getUseConditionInfo();
            // 如果使用条件为空，表示该优惠券没有使用限制，直接通过过滤
            if (CollectionUtils.isEmpty(useConditions)) {
                return true;
            }

            UseConditionsBo useConditionsInfo = useConditions.get(0);
            // 根据使用条件构建需要进行的检查列表
            // 根据限制使用条件获取对应的限制项进行校验(后续要注意，这里用的是parallelStream，里面没有公共参数的，需要手动塞)
            List<String> useCheckList = buildUseCheckList(useConditionsInfo, couponInfoVo);
            // 如果检查列表为空，表示该优惠券无需进一步检查，直接通过过滤
            if (CollectionUtils.isEmpty(useCheckList)) {
                return true;
            }

            // 对每个检查项进行检查，如果任何一项检查失败，则该优惠券不可用
            // 只要有一项不满足就不可用
            for (String useCheckInfo : useCheckList) {
                // 通过useCheckInfo获取对应的优惠券使用检查器
                CouponUseLimitCheck couponUseLimitCheck = SpringContextHelper.getBean(useCheckInfo);
                boolean checkResult;
                try {
                    // 执行优惠券使用检查
                    checkResult = couponUseLimitCheck.couponUseCheck(couponFilterReq, useConditionsInfo, couponInfoVo);
                } catch (Exception e) {
                    // 记录优惠券使用检查异常
                    log.error("券信息校验异常,uid:{},r_i:{},券信息:{},校验项:{}", couponFilterReq.getUid(), ParameterThreadLocal.getRequestId(), couponInfoVo, useCheckInfo, e);
                    return false;
                }
                // 如果检查失败，则该优惠券不可用
                if (!checkResult) {
                    // 记录优惠券不可用的信息
                    logMonitorService.filterCouponNotAvailableLog(couponInfoVo, couponFilterReq.getUid(), LogMonitorService.FLASH_PAY, couponFilterReq);
                    log.info("闪付DCP券信息校验不通过,uid:{},券id:{},券信息:{},校验项:{}", couponFilterReq.getUid(), couponInfoVo.getCouponId(), couponInfoVo, useCheckInfo);
                    return false;
                }
            }
            // 如果所有检查都通过，则该优惠券可用
            return true;
        }).collect(Collectors.toList());
    }
}
