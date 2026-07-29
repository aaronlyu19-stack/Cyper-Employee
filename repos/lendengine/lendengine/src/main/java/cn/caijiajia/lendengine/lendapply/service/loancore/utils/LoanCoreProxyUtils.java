package cn.caijiajia.lendengine.lendapply.service.loancore.utils;

import cn.caijiajia.loan.feignclient.constant.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * @author limingliang
 */
public class LoanCoreProxyUtils {

    private LoanCoreProxyUtils() {
    }

    /**
     * 获取分期总余额
     * 应还总金额兼容老系统
     * 接口应还=  已还 + 未还
     *
     * @return Integer
     */
    public static Integer getTermAmt(LoanTermNewItemFeign term) {
        List<Integer> termAmt = Lists.newArrayList();
        Arrays.stream(BnpTypeEnum.values())
                .forEach(bnpTypeEnum -> {
                    termAmt.add(getBnpSchdAmt(bnpTypeEnum, term));
                });
        return CollectionUtils.isEmpty(termAmt) ? 0 : termAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期应还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private static Integer getBnpSchdAmt(BnpTypeEnum bnpType, LoanTermNewItemFeign term) {
        return getBnpPaidAmt(bnpType, term) + getBnpLeftAmt(bnpType, term);
    }

    /**
     * 获取分期已还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private static Integer getBnpPaidAmt(BnpTypeEnum bnpType, LoanTermNewItemFeign term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeign::getPaidAmt)
                .map(BigDecimal::intValue)
                .orElse(0);
    }

    /**
     * 获取分期剩余待还余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private static Integer getBnpLeftAmt(BnpTypeEnum bnpType, LoanTermNewItemFeign term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeign::getUnpaidAmt)
                .map(BigDecimal::intValue)
                .orElse(0);
    }

    /**
     * 根据余额成分类型获取成分对象
     *
     * @param bnpType 余额成分类型
     * @param term    期供
     * @return Bnp
     */
    private static LoanBnpNewItemFeign getBnp(String bnpType, LoanTermNewItemFeign term) {
        List<LoanBnpNewItemFeign> bnpList = Optional.ofNullable(term)
                .map(LoanTermNewItemFeign::getBnpList)
                .orElse(null);
        return CollectionUtils.isEmpty(bnpList) ? null : bnpList.stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);
    }
}
