package cn.sunline.feignclient.utils;

import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanSubBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import org.apache.commons.collections.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 客户账订单\分期相关转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
public class LoanInfoMapping {

    /**
     * 获取订单总余额
     * 应还总金额兼容老系统
     * 接口应还=  已还 + 未还
     *
     * @return Integer
     */
    public static Integer getLoanAmt(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermAmt)
                .sum();
    }

    /**
     * 获取订单原始应还总余额
     *
     * @param loanInfo 包含贷款信息的对象，不应为null且至少包含一个贷款期限项。
     * @return Integer 返回订单原始应还总余额，如果输入对象或其期限列表为空，则返回0。
     */
    public static Integer getLoanOrigSchdAmt(LoanInfoNewItemFeignV2 loanInfo) {
        // 检查输入的loanInfo对象是否为空或其期限列表是否为空，若为空则直接返回0
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        // 使用流遍历贷款条款列表，计算每个条款的原始应还余额，并求和
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermOrigSchdAmt)
                .sum();
    }

    /**
     * 获取订单原始 * @param bnpType 订单应还余额
     *
     * @param bnpType 订单应还余额类型，决定如何计算原始应还余额
     * @param loanInfo 贷款信息对象，包含贷款的详细条款和其他相关信息
     * @return Integer 返回订单原始应还余额，如果贷款信息为空或贷款条款列表为空，则返回0
     */
    public static Integer getLoanOrigSchdAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        // 检查loanInfo对象及其termList是否为空，如果为空直接返回0
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        // 使用流遍历贷款条款列表，计算每个条款的原始应还余额，并求和
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> LoanInfoMapping.getBnpOrigSchdAmt(bnpType, term))
                .sum();
    }



    /**
     * 获取订单应还总余额
     *
     * @return Integer
     */
    public static Integer getLoanSchdTotalAmt(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermSchdTotalAmt)
                .sum();
    }

    /**
     * 获取订单应还余额
     *
     * @return Integer
     */
    public static Integer getLoanSchdTotalAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> LoanInfoMapping.getBnpSchdTotalAmt(bnpType, term))
                .sum();
    }

    /**
     * 获取订单已还总余额
     *
     * @return Integer
     */
    public static Integer getLoanPaidAmt(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermPaidAmt)
                .sum();
    }


    /**
     * 获取订单已还余额
     *
     * @return Integer
     */
    public static Integer getLoanPaidAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> LoanInfoMapping.getBnpPaidAmt(bnpType, term))
                .sum();
    }

    /**
     * 获取订单剩余余额
     *
     * @return Integer
     */
    public static Integer getLoanLeftAmt(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermLeftAmt)
                .sum();
    }

    /**
     * 获取订单剩余余额
     *
     * @return Integer
     */
    public static Integer getLoanLeftAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> LoanInfoMapping.getBnpLeftAmt(bnpType, term))
                .sum();
    }

    /**
     * 获取订单调整余额
     *
     * @return Integer
     */
    public static Integer getLoanAdjAmt(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermAdjAmt)
                .sum();
    }

    /**
     * 获取订单调整余额
     *
     * @return Integer
     */
    public static Integer getLoanAdjAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> LoanInfoMapping.getBnpAdjAmt(bnpType, term))
                .sum();
    }

    /**
     * 获取订单优惠余额
     *
     * @return Integer
     */
    public static Integer getLoanCoupAmt(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermCoupAmt)
                .sum();
    }

    /**
     * 获取订单优惠余额
     *
     * @return Integer
     */
    public static Integer getLoanCoupAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> LoanInfoMapping.getBnpCoupAmt(bnpType, term))
                .sum();
    }

    /**
     * 获取订单退货余额
     *
     * @return Integer
     */
    public static Integer getLoanRefundAmt(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermRefundAmt)
                .sum();
    }

    /**
     * 获取订单退货余额
     *
     * @return Integer
     */
    public static Integer getLoanRefundAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> LoanInfoMapping.getBnpRefundAmt(bnpType, term))
                .sum();
    }


    /**
     * 获取订单应返现余额
     *
     * @return Integer
     */
    public static Integer getLoanSchdTotRebateAmt(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermSchdTotRebateAmt)
                .sum();
    }

    /**
     * 获取订单应返现余额
     *
     * @return Integer
     */
    public static Integer getLoanSchdTotRebateAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> LoanInfoMapping.getBnpSchdTotRebateAmt(bnpType, term))
                .sum();
    }

    /**
     * 获取订单已返现余额
     *
     * @return Integer
     */
    public static Integer getLoanRebatedAmt(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermRebatedAmt)
                .sum();
    }

    /**
     * 获取订单已返现余额
     *
     * @return Integer
     */
    public static Integer getLoanRebatedAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> LoanInfoMapping.getBnpRebatedAmt(bnpType, term))
                .sum();
    }

    /**
     * 获取订单剩余返现余额
     *
     * @return Integer
     */
    public static Integer getLoanLeftRebateAmt(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermLeftRebateAmt)
                .sum();
    }

    /**
     * 获取订单原始返现余额
     *
     * @return Integer
     */
    public static Integer getLoanOrigRebateAmt(LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(LoanInfoMapping::getTermOrigRebateAmt)
                .sum();
    }

    /**
     * 获取订单剩余返现余额
     *
     * @return Integer
     */
    public static Integer getLoanLeftRebateAmt(BnpTypeEnum bnpType, LoanInfoNewItemFeignV2 loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return 0;
        }
        List<LoanTermNewItemFeignV2> termList = loanInfo.getTermList();
        return termList.stream()
                .mapToInt(term -> LoanInfoMapping.getBnpLeftRebateAmt(bnpType, term))
                .sum();
    }

    /**
     * 获取分期总余额
     * 应还总金额兼容老系统
     * 接口应还=  已还 + 未还
     *
     * @return Integer
     */
    public static Integer getTermAmt(LoanTermNewItemFeignV2 term) {
        List<Integer> termAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpSchdAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(termAmt) ? 0 : termAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期原始应还总余额
     * 该方法通过遍历BnpTypeEnum中的每个类型，调用getBnpOrigSchdAmt方法获取每种类型的原始应还金额，并将这些金额进行累加。
     * 如果没有获取到任何金额，则返回0。
     *
     * @param term LoanTermNewItemFeignV2对象，包含分期的相关信息
     * @return Integer 分期原始应还总金额
     */
    public static Integer getTermOrigSchdAmt(LoanTermNewItemFeignV2 term) {
        // 通过流处理BnpTypeEnum的每个值，获取每种类型的原始应还金额，并收集到List中
        List<Integer> termAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpOrigSchdAmt(bnpTypeEnum, term)).collect(Collectors.toList());

        // 如果termAmt为空，返回0；否则将List中的所有Integer值转换为int，对null值使用0替代，然后求和
        return CollectionUtils.isEmpty(termAmt) ? 0 : termAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期应还总余额
     *
     * @return Integer
     */
    public static Integer getTermSchdTotalAmt(LoanTermNewItemFeignV2 term) {
        List<Integer> termAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpSchdTotalAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(termAmt) ? 0 : termAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期已还总余额
     *
     * @return Integer
     */
    public static Integer getTermPaidAmt(LoanTermNewItemFeignV2 term) {
        List<Integer> paidAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpPaidAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(paidAmt) ? 0 : paidAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期剩余余额
     *
     * @return Integer
     */
    public static Integer getTermLeftAmt(LoanTermNewItemFeignV2 term) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpLeftAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0 : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期调整余额
     *
     * @return Integer
     */
    public static Integer getTermAdjAmt(LoanTermNewItemFeignV2 term) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpAdjAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0 : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期优惠余额
     *
     * @return Integer
     */
    public static Integer getTermCoupAmt(LoanTermNewItemFeignV2 term) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpCoupAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0 : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期退货余额
     *
     * @return Integer
     */
    public static Integer getTermRefundAmt(LoanTermNewItemFeignV2 term) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpRefundAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0 : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期应返现余额
     *
     * @return Integer
     */
    public static Integer getTermSchdTotRebateAmt(LoanTermNewItemFeignV2 term) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpSchdTotRebateAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0 : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }


    /**
     * 获取分期已返现余额
     *
     * @return Integer
     */
    public static Integer getTermRebatedAmt(LoanTermNewItemFeignV2 term) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpRebatedAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0 : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期剩余返现余额
     *
     * @return Integer
     */
    public static Integer getTermLeftRebateAmt(LoanTermNewItemFeignV2 term) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpLeftRebateAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0 : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期原始返现余额
     *
     * @return Integer
     */
    public static Integer getTermOrigRebateAmt(LoanTermNewItemFeignV2 term) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpOrigRebateAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0 : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取余额成分应还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getBnpSchdAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return getBnpPaidAmt(bnpType, term) + getBnpLeftAmt(bnpType, term);
    }

    /**
     * 获取余额成分原始应还金额
     * 根据指定的余额成分类型和贷款期限信息，获取该成分的原始应还金额。
     *
     * @param bnpType 余额成分类型，使用BnpTypeEnum枚举类型表示。
     * @param term    贷款期限信息对象，包含贷款的相关期限参数。
     * @return Integer 返回余额成分的原始应还金额，如果无法获取，则返回0。
     */
    public static Integer getBnpOrigSchdAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        // 通过余额成分类型和贷款期限信息获取相应的余额成分对象，然后提取原始应还金额，若不存在则返回0
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getOrigSchdAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分应还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getBnpSchdTotalAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getSchdTotAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分已还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getBnpPaidAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getPaidAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分剩余待还余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getBnpLeftAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getUnpaidAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分调整余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getBnpAdjAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getAdjAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分优惠余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getBnpCoupAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getCouponAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分退货余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getBnpRefundAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getRefundAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分应返现余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getBnpSchdTotRebateAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getSchdTotRebateAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分已返现余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getBnpRebatedAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getRebatedAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分剩余返现余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getBnpLeftRebateAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getLeftRebateAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分原始返现余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getBnpOrigRebateAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getOrigRebateAmt)
                .orElse(0);
    }

    /**
     * 根据余额成分类型获取成分对象
     *
     * @param bnpType 余额成分类型
     * @param term    期供
     * @return Bnp
     */
    private static LoanBnpNewItemFeignV2 getBnp(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getBnpList())) {
            return null;
        }
        return term.getBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);

    }

    /**
     * 获取余额成分应还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getSubBnpSchdTotalAmt(SubBnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getSubBnp(bnpType.toString(), term))
                .map(LoanSubBnpNewItemFeign::getSchdTotAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分已还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getSubBnpPaidAmt(SubBnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getSubBnp(bnpType.toString(), term))
                .map(LoanSubBnpNewItemFeign::getPaidAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分剩余待还余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getSubBnpLeftAmt(SubBnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getSubBnp(bnpType.toString(), term))
                .map(LoanSubBnpNewItemFeign::getUnpaidAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分调整余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getSubBnpAdjAmt(SubBnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getSubBnp(bnpType.toString(), term))
                .map(LoanSubBnpNewItemFeign::getAdjAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分调整余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getSubBnpCoupAmt(SubBnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getSubBnp(bnpType.toString(), term))
                .map(LoanSubBnpNewItemFeign::getCouponAmt)
                .orElse(0);
    }

    /**
     * 根据余额成分类型获取成分对象
     *
     * @param bnpType 余额成分类型
     * @param term    期供
     * @return Bnp
     */
    private static LoanSubBnpNewItemFeign getSubBnp(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getSubBnpList())) {
            return null;
        }
        return term.getSubBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);

    }
}
