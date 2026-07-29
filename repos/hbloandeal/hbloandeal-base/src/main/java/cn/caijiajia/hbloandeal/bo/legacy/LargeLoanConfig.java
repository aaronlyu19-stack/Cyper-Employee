package cn.caijiajia.hbloandeal.bo.legacy;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanBank;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.loanproduct.common.constant.LendTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2018/7/25
 * @description
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LargeLoanConfig {
    /**
     * 是否开启大额贷「1：开启，0：关闭」
     */
    Integer isOpen;

    /**
     * 原主页有借现金和打白条等两张副卡片，需移除一张以添加大额贷卡片，设置需移除的卡片
     * 该值需设为：BALANCE_TRANSFER、CREDIT_TRANSACTION或CASH
     */
    String removedBusinessType;
    /**
     * 大额贷产品信息列表
     */
    List<LargeLoanBank> banks;

    /**
     * 判断该配置的有效性
     * 返回true则表明已配置并生效了大额贷产品
     *
     * @param config
     * @return
     */
    public static boolean isValid(Configs config) {
        LargeLoanConfig largeLoanConfig = config.getLargeLoanConfig();
        boolean isLargeLoanConfigValid = largeLoanConfig != null && largeLoanConfig.getIsOpen() != null && largeLoanConfig.getIsOpen() == 1 && !CollectionUtils.isEmpty(largeLoanConfig.getBanks());

        HomeAccountConf homeAccountConf = config.getHomeAccountConf();
        String largeLoanYellow = getStrLargeLoanYellow();
        String largeLoanBlue = getStrLargeLoanBlue();
        boolean isSupportLargeLoanYellow = homeAccountConf.getAccountCard().containsKey(largeLoanYellow) && homeAccountConf.getTagInfo().containsKey(largeLoanYellow);
        boolean isSupportLargeLoanBlue = homeAccountConf.getAccountCard().containsKey(largeLoanBlue) && homeAccountConf.getTagInfo().containsKey(largeLoanBlue);
        boolean isSupportLargeLoan = homeAccountConf.getAccountCard().containsKey(LendTypeEnum.LARGE_LOAN.name()) && homeAccountConf.getTagInfo().containsKey(LendTypeEnum.LARGE_LOAN.name());

        if (!isLargeLoanConfigValid) {
            return false;
        }
        return isSupportLargeLoan || (isSupportLargeLoanYellow && isSupportLargeLoanBlue);
    }

    private static String getStrLargeLoanYellow() {
        return LendTypeEnum.LARGE_LOAN.name() + "_" + HomeAccountConf.CardBgKey.YELLOW.name();
    }

    private static String getStrLargeLoanBlue() {
        return LendTypeEnum.LARGE_LOAN.name() + "_" + HomeAccountConf.CardBgKey.BLUE.name();
    }

    /**
     * 返回需移除的卡片的BusinessType的枚举值
     *
     * @return BusinessType的枚举值
     */
    public BizTypeCode getBizType() {
        try {
            return BizTypeCode.valueOf(removedBusinessType);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
