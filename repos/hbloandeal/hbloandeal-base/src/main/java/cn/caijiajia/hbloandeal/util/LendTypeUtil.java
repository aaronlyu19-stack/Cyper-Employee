package cn.caijiajia.hbloandeal.util;

import static cn.caijiajia.hbloandeal.common.enums.LendTypeEnum.LIGHT_PRELOAN;
import static cn.caijiajia.hbloandeal.common.enums.LendTypeEnum.PRELOAN;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-07-30 18:50
 * @Description: 接口类型工具
 */
public class LendTypeUtil {

    /**
     * 是否为重资产预借款
     */
    public static boolean isHeavyPreLoan(String lendType) {
        return PRELOAN.name().equals(lendType);
    }

    /**
     * 是否为轻资产预借款
     */
    public static boolean isLightPreLoan(String lendType) {
        return LIGHT_PRELOAN.name().equals(lendType);
    }

    /**
     * 是否为预借款
     */
    public static boolean isPreLoan(String lendType) {
        return PRELOAN.name().equals(lendType) || LIGHT_PRELOAN.name().equals(lendType);
    }

    /**
     * 是否为预借款
     */
    public static boolean isRealPreLoan(String lendType) {
        return PRELOAN.name().equals(lendType);
    }

}
