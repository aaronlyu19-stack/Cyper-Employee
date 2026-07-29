package cn.caijiajia.hbloandeal.service.lendv2.component.transfer;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.couponfront.common.vo.UseConditionsVo;
import cn.caijiajia.hbloandeal.common.bo.CouponBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v4.CouponLendConfigBo;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author shijiahui
 */
@Slf4j
@Service
public class CouponFrontListResp2CouponListTransfer {

    /**
     * 占位符
     */
    private static final String PLACEHOLDER = "{";
    private static final String PLACEHOLDER_SUFFIX = "}";
    /**
     * 占位符最多个数
     */
    private static final int PLACEHOLDER_MAX_NUM = 100;

    @Autowired
    private Configs configs;

    public List<CouponBo> transfer(List<CouponInfoVo> couponInfoVos, Integer stage, Integer lendAmount, Integer maxAmount) {
        Map<String, Object> paramMap = getLendParamMap(stage, lendAmount, maxAmount);
        return Optional.ofNullable(couponInfoVos)
                .orElse(Lists.newArrayList())
                .stream()
                .map(input -> CouponBo.builder()
                        .effectiveTimeslot(input.getEffectiveTimeslot())
                        .couponId(input.getCouponId())
                        .subTitle(input.getSubTitle())
                        .type(input.getType())
                        .desp(input.getDesp())
                        .effective(input.getEffective())
                        .name(name(input.getMainTitle(), input.getName()))
                        .valueStr(input.getValueStr())
                        .status(input.getStatus().name())
                        .selected(false)
                        .lendPageTitle(input.getUseConditionInfo() == null ? null : input.getUseConditionInfo().get(0).getLendPageTitle())
                        .cornerMarkUrl(input.getCornerMarkUrl())
                        .campaignCode(input.getCampaignCode())
                        .reqId(input.getReqId())
                        .discountAmount(input.getDiscountAmount())
                        .actualAnnualFeeRate(input.getActualAnnualFeeRate())
                        .dueToday(DateUtil.isNow(input.getEffectiveTo()))// 今日到期标识
                        .effectiveTo(input.getEffectiveTo())
                        .effectiveFrom(input.getEffectiveFrom())
                        .topLefCornerMark(cornerMark(input.getUseConditionInfo(), input.getCampaignCode(), input.getReqId()))
                        .extraDesc(disableMsg(input, paramMap))
                        .useCondDetail(buildUseCondDetail(input))// 优惠券三期
                        .minLoan(CollectionUtils.isNotEmpty(input.getUseConditionInfo())
                                ? input.getUseConditionInfo().get(0).getMinLoan() : null)
                        .value(input.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    private String name(String mainTitle, String name) {
        try {
            if (0 == configs.getCouponUpgradeGrayConfig()) {
                return name;
            }
            if (StringUtil.isNullOrEmpty(mainTitle)) {
                return name;
            }
            JSONObject jsonObject = JSON.parseObject(mainTitle);
            return jsonObject.get("content") + name;
        } catch (Exception e) {
            log.warn("转化优惠券名称异常");
        }
        return name;
    }


    /**
     * 根据活动类型和请求ID生成角标
     *
     * @param useConditionInfo 优惠券使用条件信息列表
     * @param campaignCode     活动代码
     * @param reqId            请求ID
     * @return 返回相应的角标字符串，如果不符合任何条件则返回null
     */
    private String cornerMark(List<UseConditionsVo> useConditionInfo, String campaignCode, String reqId) {
        // 获取优惠券借贷配置信息
        CouponLendConfigBo couponLendConfigBo = configs.getCouponLendConfigBo();

        // 判断是否是VIP系统发放的券
        if (isVipShipCampaign(campaignCode)) {
            // 检查请求ID是否有效
            if (StringUtil.isNotEmptyAndString(reqId)) {
                // 如果请求ID有效，根据VIP和请求ID获取角标
                return getCornerMarkForVipShip(reqId, couponLendConfigBo);
            }
            // 如果请求ID无效，返回会员券默认角标
            return couponLendConfigBo.getVipCornerMark();
        }

        if (CollectionUtils.isNotEmpty(useConditionInfo) && BooleanUtils.isTrue(useConditionInfo.get(0).getFirstLoan())) {
            return couponLendConfigBo.getFirstLoanCornerMark();
        }
        return null;
    }


    /**
     * 检查活动代码是否为特定的VIPSHIP活动
     *
     * @param campaignCode 活动代码，用于识别特定的促销活动
     * @return 如果活动代码是"VIPSHIP"，则返回true；否则返回false
     */
    private boolean isVipShipCampaign(String campaignCode) {
        return Objects.equals(StringUtil.isNotEmptyToString(campaignCode), "VIPSHIP");
    }


    /**
     * 根据请求ID和配置信息获取会员船舶的角标
     *
     * @param reqId  请求ID，用于判断角标的类型
     * @param config 优惠借贷配置对象，包含不同的角标信息
     * @return 返回对应的角标字符串
     */
    private String getCornerMarkForVipShip(String reqId, CouponLendConfigBo config) {
        // 返回权益角标
        if (reqId.startsWith("insure_bdlj$")) {
            return config.getEquityCornerMark();
        }
        // 返回VIP角标
        else if (reqId.startsWith("bdlj_")) {
            return config.getVipCornerMark();
        }
        // 如果请求ID不满足上述条件，默认返回VIP角标
        return config.getVipCornerMark();
    }

    private String disableMsg(CouponInfoVo input, Map<String, Object> params) {
        if (Boolean.TRUE.equals(input.getEffective()) || StringUtils.isBlank(input.getDisableCode())) {
            return null;
        }
        String disableCode = input.getDisableCode();
        Map<String, String> couponDisableMessage = configs.getCouponDisableMessage();
        String message = null;
        try {
            if (StringUtil.isNotEmpty(disableCode) && couponDisableMessage.containsKey(disableCode)) {
                message = couponDisableMessage.get(disableCode);
                message = parseNotPassMsg(message, params, input.getUseConditionInfo() != null ? input.getUseConditionInfo().get(0) : null);
            }
        } catch (Exception e) {
            String s = JSON.toJSONString(input);
            log.warn("解析未通过校验的提示信息异常, 优惠券信息:{}", s, e);
            message = null;
        }
        if (StringUtil.isNullOrEmpty(message)) {
            message = couponDisableMessage.get("default");
        }
        return message;
    }


    /**
     * 解析未通过校验的提示信息（占位符为:{}）
     *
     * @param originalMsg     原始提示信息
     * @param params          优惠券过滤请求
     * @param useConditionsVo 优惠券使用条件
     * @return 解析后的提示信息
     */
    private String parseNotPassMsg(String originalMsg, Map<String, Object> params, UseConditionsVo useConditionsVo) {
        if (!originalMsg.contains(PLACEHOLDER)) {
            return originalMsg;
        }
        putParamMap(params, useConditionsVo);
        StringBuilder result = new StringBuilder();
        int startIndex = 0;
        int endIndex = originalMsg.indexOf(PLACEHOLDER);
        int i = 0;
        while (endIndex != -1) {
            if (i >= PLACEHOLDER_MAX_NUM) {
                log.error("优惠券不可用原因配置异常，配置字段占位符过多。配置：{}", originalMsg);
                return null;
            }
            result.append(originalMsg, startIndex, endIndex);
            String placeholderKey = originalMsg.substring(endIndex + 1, originalMsg.indexOf(PLACEHOLDER_SUFFIX, endIndex + 1));
            Object placeholderValue = params.get(placeholderKey);
            if (placeholderValue == null) {
                log.error("优惠券不可用原因配置异常，没有找到对应的配置字段。配置：{}", originalMsg);
                return null;
            }
            result.append(placeholderValue);
            startIndex = originalMsg.indexOf(PLACEHOLDER_SUFFIX, endIndex + 1) + 1;
            endIndex = originalMsg.indexOf(PLACEHOLDER, endIndex + 1);
            i++;
        }
        result.append(originalMsg.substring(startIndex));
        return result.toString();
    }

    /**
     * 获取参数map，
     * 目前支持参数：
     * lendStage 借款分期，
     * lendAmount 借款金额，
     * maxAmountLimit 满额最大借款金额，
     * minTradeLimit 最小交易金额，
     * maxTradeLimit 最大交易金额，
     * minTradeStageLimit 最小交易期数，
     * maxTradeStageLimit 最大交易期数
     *
     * @return 参数map
     */
    private Map<String, Object> getLendParamMap(Integer stage, Integer lendAmount, Integer maxAmount) {
        Map<String, Object> params = new HashMap<>(7);
        params.put("lendStage", stage);
        params.put("lendAmount", lendAmount / 100);
        params.put("maxAmountLimit", maxAmount / 100);
        return params;
    }

    private void putParamMap(Map<String, Object> params, UseConditionsVo useConditionsVo) {
        if (params == null) {
            return;
        }
        if (useConditionsVo != null) {
            params.put("minTradeLimit", useConditionsVo.getMinLoan());
            params.put("maxTradeLimit", useConditionsVo.getMaxLoan());
            params.put("minTradeStageLimit", useConditionsVo.getMinStages());
            params.put("maxTradeStageLimit", useConditionsVo.getMaxStages());
        } else {
            params.remove("minTradeLimit");
            params.remove("maxTradeLimit");
            params.remove("minTradeStageLimit");
            params.remove("maxTradeStageLimit");
        }
    }


    /**
     * 根据优惠券信息构建使用条件详情。
     * 该方法旨在提取并返回优惠券的使用条件详情，如果相关字段为空，则不返回任何内容。
     *
     * @param couponInfoVo 优惠券信息的视图对象，包含优惠券的详细信息。
     * @return 如果使用条件详情和描述都不为空，则返回使用条件详情；否则返回null。
     */
    private String buildUseCondDetail(CouponInfoVo couponInfoVo) {
        // 检查使用条件详情和描述是否为空，如果为空则不构建详情
        if (StringUtil.isNullOrEmpty(couponInfoVo.getUseCondDetail())) {
            return null;
        }
        return couponInfoVo.getUseCondDetail();
    }
}
