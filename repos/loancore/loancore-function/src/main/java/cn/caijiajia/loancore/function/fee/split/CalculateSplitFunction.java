package cn.caijiajia.loancore.function.fee.split;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.function.bo.input.SplitData;
import cn.caijiajia.loancore.function.bo.input.SplitSubData;
import cn.caijiajia.loancore.function.util.DigitalUtils;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 成分拆分工具类
 *
 * @author zfl
 * @date 2025/6/12 14:11
 */
public class CalculateSplitFunction {

    private static final Logger logger = LoggerFactory.getLogger(CalculateSplitFunction.class);

    /**
     * 拆分借据金额
     *
     * @param splitData 拆分借据数据
     * @return 拆分借据结果
     */
    public static Map<AmountSplitType, Map<String, AmountBO>> splitLoanAmount(SplitData splitData) {
        Map<AmountSplitType, Map<String, AmountBO>> resultMap = Maps.newHashMap();
        // ~ 先拆应退金额
        Map<String, AmountBO> refundResult = split(AmountSplitType.REFUND, splitData);
        // ~ 拆分实退金额
        Map<String, AmountBO> refundedResult = split(AmountSplitType.REFUNDED, splitData);
        resultMap.put(AmountSplitType.REFUND, refundResult);
        resultMap.put(AmountSplitType.REFUNDED, refundedResult);
        // ~ 校验拆分结果非负
        checkNonNegative(resultMap);
        return resultMap;
    }

    /**
     * 拆分成分金额
     *
     * @param splitData 拆分数据
     * @return 拆分结果
     */
    public static Map<AmountSplitType, Map<String, AmountBO>> splitTermAmount(SplitData splitData) {
        Map<AmountSplitType, Map<String, AmountBO>> resultMap = Maps.newHashMap();
        // ~ 拆分所有源头成分
        Map<String, AmountBO> oriResult = split(AmountSplitType.ORIG, splitData);
        Map<String, AmountBO> couponResult = split(AmountSplitType.COUPON, splitData);
        Map<String, AmountBO> adjustResult = split(AmountSplitType.ADJUST, splitData);
        Map<String, AmountBO> paidResult = split(AmountSplitType.PAID, splitData);
        // ~ 后处理: 修正非兜底方源头成分, 确保所有子订单UNPAID >= 0
        fixNonLeadUnpaid(splitData);
        // ~ 拆分衍生成分(源头成分已修正, 公式自然平衡)
        Map<String, AmountBO> schdResult = split(AmountSplitType.SCHD, splitData);
        Map<String, AmountBO> unPaidResult = split(AmountSplitType.UNPAID, splitData);
        // ~ 拆分返现
        Map<String, AmountBO> schdRebateResult = split(AmountSplitType.SCHD_REBATE, splitData);
        Map<String, AmountBO> rebateResult = split(AmountSplitType.REBATE, splitData);
        resultMap.put(AmountSplitType.ORIG, oriResult);
        resultMap.put(AmountSplitType.COUPON, couponResult);
        resultMap.put(AmountSplitType.ADJUST, adjustResult);
        resultMap.put(AmountSplitType.SCHD, schdResult);
        resultMap.put(AmountSplitType.PAID, paidResult);
        resultMap.put(AmountSplitType.UNPAID, unPaidResult);
        resultMap.put(AmountSplitType.SCHD_REBATE, schdRebateResult);
        resultMap.put(AmountSplitType.REBATE, rebateResult);
        // ~ 统一校验: 除ADJUST外所有成分 >= 0
        checkNonNegative(resultMap);
        return resultMap;
    }

    /**
     * 拆分
     *
     * @param componentAmountType 金额类型
     * @param splitData           拆分数据
     * @return 拆分结果
     */
    private static Map<String, AmountBO> split(AmountSplitType componentAmountType, SplitData splitData) {
        ExceptionUtils.checkNotNull(splitData, "splitData is null");
        List<SplitSubData> subComponentAmounts = splitData.getSubComponentAmount();
        Map<AmountSplitType, AmountBO> componentAmount = splitData.getComponentAmount();
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(subComponentAmounts), "subComponentAmount is null");
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(componentAmount), "componentAmount is null");
        AmountBO amountBO = componentAmount.get(componentAmountType);
        // ~ 如果主成分没有发生变化，子成分也不需要变更
        if (amountBO.getPreVal() == amountBO.getPostVal()) {
            return splitData.getSubComponentAmount().stream()
                    .collect(Collectors.toMap(SplitSubData::getSplitKey, splitSubData -> noAmountChange(splitSubData, componentAmountType)));
        }
        Map<String, AmountBO> result = Maps.newHashMap();
        // ~ 拆分非兜底方金额
        subComponentAmounts.stream()
                .filter(subComponentAmount -> Indicator.N.name().equals(subComponentAmount.getLeadFlag()))
                .forEach(subComponentAmount -> {
                    AmountBO subAmount = split(componentAmountType, componentAmount, subComponentAmount);
                    result.put(subComponentAmount.getSplitKey(), subAmount);
                });
        // ~ 轧差计算兜底方金额
        List<SplitSubData> leadSubData = subComponentAmounts.stream()
                .filter(subComponentAmount -> Indicator.Y.name().equals(subComponentAmount.getLeadFlag()))
                .collect(Collectors.toList());
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(leadSubData) && leadSubData.size() == 1, "兜底行数量不为1");
        int leadValue = DigitalUtils.minus(amountBO.getPostVal(), result.values().stream().mapToInt(AmountBO::getPostVal).sum());
        AmountBO leadSubAmount = buildSubAmount(leadSubData.get(0), leadValue, componentAmountType);
        result.put(leadSubData.get(0).getSplitKey(), leadSubAmount);
        return result;
    }

    /**
     * 金额拆分
     *
     * @param componentAmountType 拆分类型
     * @param componentAmount     待拆分的集合
     * @param splitSubData        被拆分输入对象
     * @return 拆分结果
     */
    public static AmountBO split(AmountSplitType componentAmountType,
                                 Map<AmountSplitType, AmountBO> componentAmount,
                                 SplitSubData splitSubData) {
        ExceptionUtils.checkArgument(splitSubData != null
                && splitSubData.getSplitRatio() != null
                && componentAmountType != null, "leadLoanRatio or calculateComponent is null! ");
        Map<AmountSplitType, AmountBO> subComponentAmount = splitSubData.getSubComponentAmount();
        ExceptionUtils.checkArgument(subComponentAmount != null, "componentChange is null");
        IAmountSplit amountSplit = AmountSplitFactory.getAmountSplit(componentAmountType);
        // ~ 金额拆分
        Integer splitAmount = amountSplit.split(componentAmountType, componentAmount, splitSubData);
        return buildSubAmount(splitSubData, splitAmount, componentAmountType);
    }

    /**
     * 源头成分拆分后处理: 修正非兜底方的源头成分, 确保所有子订单UNPAID ∈ [0, mainUNPAID]
     * <p>
     * 原理: ratio拆分HALF_UP舍入可能导致非兜底方子成分偏大或偏小, 使UNPAID越界.
     * 修正策略: 在所有源头成分(ORIG/COUPON/ADJUST/PAID)拆分完毕后, 计算每个非兜底方的tentativeUNPAID,
     * 如果越界则调整已变更的源头成分(优先级PAID>ADJUST>COUPON), 再重新轧差计算兜底方.
     * <p>
     * 修正仅针对已变更(preVal != postVal)的源头成分, 确保"父成分未变更 -> 子成分不变更"约束.
     * 兜底方通过轧差 = main - sum(nonLead), sum(sub)==main 天然成立.
     *
     * @param splitData 拆分数据(源头成分已拆分完毕, subComponentAmount中已有ORIG/COUPON/ADJUST/PAID的postVal)
     */
    private static void fixNonLeadUnpaid(SplitData splitData) {
        Map<AmountSplitType, AmountBO> mainAmounts = splitData.getComponentAmount();
        int mainUnpaid = DigitalUtils.minus(getPostVal(mainAmounts, AmountSplitType.ORIG),
                getPostVal(mainAmounts, AmountSplitType.COUPON),
                getPostVal(mainAmounts, AmountSplitType.ADJUST),
                getPostVal(mainAmounts, AmountSplitType.PAID));

        List<SplitSubData> subList = splitData.getSubComponentAmount();
        // ~ 可修正的源头成分类型(UNPAID公式中被减的), 优先级: PAID > ADJUST > COUPON
        List<AmountSplitType> fixableTypes = Arrays.asList(
                AmountSplitType.PAID, AmountSplitType.ADJUST, AmountSplitType.COUPON);

        // ~ 找到兜底方
        SplitSubData leadSub = subList.stream()
                .filter(s -> Indicator.Y.name().equals(s.getLeadFlag()))
                .findFirst().orElse(null);
        if (leadSub == null) {
            return;
        }

        // ~ 遍历每个非兜底方, 检查并修正
        for (SplitSubData nonLeadSub : subList) {
            if (Indicator.Y.name().equals(nonLeadSub.getLeadFlag())) {
                continue;
            }
            Map<AmountSplitType, AmountBO> sub = nonLeadSub.getSubComponentAmount();
            int subOrig = getPostVal(sub, AmountSplitType.ORIG);
            int subCoupon = getPostVal(sub, AmountSplitType.COUPON);
            int subAdjust = getPostVal(sub, AmountSplitType.ADJUST);
            int subPaid = getPostVal(sub, AmountSplitType.PAID);
            int tentativeUnpaid = DigitalUtils.minus(subOrig, subCoupon, subAdjust, subPaid);

            if (tentativeUnpaid >= 0 && tentativeUnpaid <= mainUnpaid) {
                continue;
            }

            if (tentativeUnpaid < 0) {
                // ~ 非兜底方UNPAID < 0: 需减少被减成分 -> UNPAID增大到0
                int deficit = -tentativeUnpaid;
                for (AmountSplitType type : fixableTypes) {
                    if (deficit <= 0) {
                        break;
                    }
                    // ~ 只修正已变更的成分
                    AmountBO mainBo = mainAmounts.get(type);
                    if (mainBo == null || mainBo.getPreVal() == mainBo.getPostVal()) {
                        continue;
                    }
                    AmountBO subBo = sub.get(type);
                    if (subBo == null) {
                        continue;
                    }
                    // ~ 减少非兜底方的成分值(最多减到0, 除ADJUST外)
                    int maxReduce = type == AmountSplitType.ADJUST ? deficit : Math.min(deficit, subBo.getPostVal());
                    subBo.setPostVal(subBo.getPostVal() - maxReduce);
                    deficit -= maxReduce;
                }
            } else {
                // ~ 非兜底方UNPAID > mainUNPAID: 需增加被减成分 -> UNPAID减小到mainUNPAID
                int surplus = tentativeUnpaid - mainUnpaid;
                for (AmountSplitType type : fixableTypes) {
                    if (surplus <= 0) {
                        break;
                    }
                    AmountBO mainBo = mainAmounts.get(type);
                    if (mainBo == null || mainBo.getPreVal() == mainBo.getPostVal()) {
                        continue;
                    }
                    AmountBO subBo = sub.get(type);
                    if (subBo == null) {
                        continue;
                    }
                    // ~ 增加非兜底方的成分值(不超过main该成分值)
                    int maxIncrease = Math.min(surplus, mainBo.getPostVal() - subBo.getPostVal());
                    subBo.setPostVal(subBo.getPostVal() + maxIncrease);
                    surplus -= maxIncrease;
                }
            }

            // ~ 重新轧差计算兜底方: lead = main - sum(nonLead)
            for (AmountSplitType type : fixableTypes) {
                AmountBO mainBo = mainAmounts.get(type);
                if (mainBo == null || mainBo.getPreVal() == mainBo.getPostVal()) {
                    continue;
                }
                int nonLeadSum = subList.stream()
                        .filter(s -> Indicator.N.name().equals(s.getLeadFlag()))
                        .mapToInt(s -> getPostVal(s.getSubComponentAmount(), type))
                        .sum();
                AmountBO leadBo = leadSub.getSubComponentAmount().get(type);
                if (leadBo != null) {
                    leadBo.setPostVal(DigitalUtils.minus(mainBo.getPostVal(), nonLeadSum));
                }
            }
        }
    }

    /**
     * 构建子组件金额
     */
    private static AmountBO buildSubAmount(SplitSubData splitSubData, int postValue, AmountSplitType componentAmountType) {
        splitSubData.getSubComponentAmount().computeIfAbsent(componentAmountType, k -> new AmountBO(0, 0));
        AmountBO amountBO = splitSubData.getSubComponentAmount().get(componentAmountType);
        amountBO.setPostVal(postValue);
        return amountBO;
    }

    /**
     * 构建子组件金额(无变化)
     */
    private static AmountBO noAmountChange(SplitSubData splitSubData, AmountSplitType componentAmountType) {
        splitSubData.getSubComponentAmount().computeIfAbsent(componentAmountType, k -> new AmountBO(0, 0));
        return splitSubData.getSubComponentAmount().get(componentAmountType);
    }

    private static int getPostVal(Map<AmountSplitType, AmountBO> subComponentAmount, AmountSplitType type) {
        AmountBO bo = subComponentAmount.get(type);
        return bo != null ? bo.getPostVal() : 0;
    }

    /**
     * 统一校验拆分结果: 除ADJUST外所有成分 >= 0, 不满足时打印所有拆分明细
     *
     * @param resultMap 拆分结果
     */
    private static void checkNonNegative(Map<AmountSplitType, Map<String, AmountBO>> resultMap) {
        resultMap.forEach((type, subMap) -> {
            if (AmountSplitType.ADJUST != type) {
                subMap.forEach((key, value) ->
                        ExceptionUtils.checkArgument(value.getPostVal() >= 0,
                                "拆分结果<0,splitKey:" + key + ":" + JSONObject.toJSONString(resultMap)));
            }
        });
    }
}
