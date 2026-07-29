package cn.sunline.cls.base.facility.util;

import cn.sunline.cls.base.service.api.comm.loan.proto.LoanBnpNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanSubBnpNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.param.enums.BnpTypeEnum;
import cn.sunline.cls.param.enums.SubBnpTypeEnum;
import cn.sunline.cls.param.enums.TermStatus;
import org.apache.commons.collections.CollectionUtils;

import java.math.BigDecimal;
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
    public static BigDecimal getLoanAmt(LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(LoanInfoMapping::getTermAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    /**
     * 获取订单应还总余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanSchdTotalAmt(LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(LoanInfoMapping::getTermSchdTotalAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单应还余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanSchdTotalAmt(BnpTypeEnum bnpType, LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(term -> LoanInfoMapping.getBnpSchdTotalAmt(bnpType, term)).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单已还总余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanPaidAmt(LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(LoanInfoMapping::getTermPaidAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    /**
     * 获取订单已还余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanPaidAmt(BnpTypeEnum bnpType, LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(term -> LoanInfoMapping.getBnpPaidAmt(bnpType, term)).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单剩余余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanLeftAmt(LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(LoanInfoMapping::getTermLeftAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单剩余余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanLeftAmt(BnpTypeEnum bnpType, LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(term -> LoanInfoMapping.getBnpLeftAmt(bnpType, term)).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单调整余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanAdjAmt(LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(LoanInfoMapping::getTermAdjAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单调整余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanAdjAmt(BnpTypeEnum bnpType, LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(term -> LoanInfoMapping.getBnpAdjAmt(bnpType, term)).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单退货余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanRefundAmt(LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(LoanInfoMapping::getTermRefundAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单退货余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanRefundAmt(BnpTypeEnum bnpType, LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(term -> LoanInfoMapping.getBnpRefundAmt(bnpType, term)).reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    /**
     * 获取订单应返现余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanSchdTotRebateAmt(LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(LoanInfoMapping::getTermSchdTotRebateAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单已结清分期应返现余额
     *
     * @return Integer
     */
    public static BigDecimal getSettleLoanSchdTotRebateAmt(LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        termList = termList.stream().filter(it-> TermStatus.S.equals(it.getTermStatus())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(termList)){
            return BigDecimal.ZERO;
        }
        return termList.stream().map(LoanInfoMapping::getTermSchdTotRebateAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单应返现余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanSchdTotRebateAmt(BnpTypeEnum bnpType, LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(term -> LoanInfoMapping.getBnpSchdTotRebateAmt(bnpType, term)).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单已返现余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanRebatedAmt(LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(LoanInfoMapping::getTermRebatedAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单已返现余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanRebatedAmt(BnpTypeEnum bnpType, LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(term -> LoanInfoMapping.getBnpRebatedAmt(bnpType, term)).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单剩余返现余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanLeftRebateAmt(LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(LoanInfoMapping::getTermLeftRebateAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单原始返现余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanOrigRebateAmt(LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(LoanInfoMapping::getTermOrigRebateAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取订单剩余返现余额
     *
     * @return Integer
     */
    public static BigDecimal getLoanLeftRebateAmt(BnpTypeEnum bnpType, LoanInfoNewItem loanInfo) {
        if (loanInfo == null || CollectionUtils.isEmpty(loanInfo.getTermList())) {
            return BigDecimal.ZERO;
        }
        List<LoanTermNewItem> termList = loanInfo.getTermList();
        return termList.stream().map(term -> LoanInfoMapping.getBnpLeftRebateAmt(bnpType, term)).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取分期总余额
     * 应还总金额兼容老系统
     * 接口应还=  已还 + 未还
     *
     * @return Integer
     */
    public static BigDecimal getTermAmt(LoanTermNewItem term) {
        List<BigDecimal> termAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpSchdAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return termAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取分期应还总余额
     *
     * @return Integer
     */
    public static BigDecimal getTermSchdTotalAmt(LoanTermNewItem term) {
        List<BigDecimal> termAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpSchdTotalAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return termAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取分期已还总余额
     *
     * @return Integer
     */
    public static BigDecimal getTermPaidAmt(LoanTermNewItem term) {
        List<BigDecimal> paidAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpPaidAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return paidAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取分期剩余余额
     *
     * @return Integer
     */
    public static BigDecimal getTermLeftAmt(LoanTermNewItem term) {
        List<BigDecimal> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpLeftAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return leftAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取分期调整余额
     *
     * @return Integer
     */
    public static BigDecimal getTermAdjAmt(LoanTermNewItem term) {
        List<BigDecimal> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpAdjAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return leftAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取分期调整余额
     *
     * @return Integer
     */
    public static BigDecimal getTermCoupAmt(LoanTermNewItem term) {
        List<BigDecimal> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpCoupAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return leftAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取分期退货余额
     *
     * @return Integer
     */
    public static BigDecimal getTermRefundAmt(LoanTermNewItem term) {
        List<BigDecimal> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpRefundAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return leftAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取分期应返现余额
     *
     * @return Integer
     */
    public static BigDecimal getTermSchdTotRebateAmt(LoanTermNewItem term) {
        List<BigDecimal> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpSchdTotRebateAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return leftAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    /**
     * 获取分期已返现余额
     *
     * @return Integer
     */
    public static BigDecimal getTermRebatedAmt(LoanTermNewItem term) {
        List<BigDecimal> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpRebatedAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return leftAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取分期剩余返现余额
     *
     * @return Integer
     */
    public static BigDecimal getTermLeftRebateAmt(LoanTermNewItem term) {
        List<BigDecimal> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpLeftRebateAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return leftAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取分期原始应还余额
     *
     * @return Integer
     */
    public static BigDecimal getTermOrigSchdAmt(LoanTermNewItem term) {
        List<BigDecimal> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpOrigSchdAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return leftAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取分期原始返现余额
     *
     * @return Integer
     */
    public static BigDecimal getTermOrigRebateAmt(LoanTermNewItem term) {
        List<BigDecimal> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpOrigRebateAmt(bnpTypeEnum, term)).collect(Collectors.toList());
        return leftAmt.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取余额成分应还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpSchdAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return getBnpPaidAmt(bnpType, term).add(getBnpLeftAmt(bnpType, term));
    }

    /**
     * 获取余额成分应还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpSchdTotalAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItem::getSchdTotAmt)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * 获取余额成分已还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpPaidAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItem::getPaidAmt)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * 获取余额成分剩余待还余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpLeftAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItem::getUnpaidAmt)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * 获取余额成分调整余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpAdjAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItem::getAdjAmt)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * 获取余额成分优惠余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpCoupAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItem::getCouponAmt)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * 获取余额成分退货余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpRefundAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItem::getRefundAmt)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * 获取余额成分应返现余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpSchdTotRebateAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItem::getSchdTotRebateAmt)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * 获取余额成分已返现余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpRebatedAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItem::getRebatedAmt)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * 获取余额成分剩余返现余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpLeftRebateAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItem::getLeftRebateAmt)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * 获取余额成分原始应还余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpOrigSchdAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItem::getOrigSchdAmt)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * 获取余额成分原始返现余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static BigDecimal getBnpOrigRebateAmt(BnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItem::getOrigRebateAmt)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * 根据余额成分类型获取成分对象
     *
     * @param bnpType 余额成分类型
     * @param term    期供
     * @return Bnp
     */
    private static LoanBnpNewItem getBnp(String bnpType, LoanTermNewItem term) {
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
    public static Integer getSubBnpSchdTotalAmt(SubBnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getSubBnp(bnpType.toString(), term))
                .map(LoanSubBnpNewItem::getSchdTotAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分已还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getSubBnpPaidAmt(SubBnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getSubBnp(bnpType.toString(), term))
                .map(LoanSubBnpNewItem::getPaidAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分剩余待还余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getSubBnpLeftAmt(SubBnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getSubBnp(bnpType.toString(), term))
                .map(LoanSubBnpNewItem::getUnpaidAmt)
                .orElse(0);
    }

    /**
     * 获取余额成分调整余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    public static Integer getSubBnpAdjAmt(SubBnpTypeEnum bnpType, LoanTermNewItem term) {
        return Optional.ofNullable(getSubBnp(bnpType.toString(), term))
                .map(LoanSubBnpNewItem::getAdjAmt)
                .orElse(0);
    }

    /**
     * 根据余额成分类型获取成分对象
     *
     * @param bnpType 余额成分类型
     * @param term    期供
     * @return Bnp
     */
    private static LoanSubBnpNewItem getSubBnp(String bnpType, LoanTermNewItem term) {
        if (term == null || CollectionUtils.isEmpty(term.getSubBnpList())) {
            return null;
        }
        return term.getSubBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);

    }
}
