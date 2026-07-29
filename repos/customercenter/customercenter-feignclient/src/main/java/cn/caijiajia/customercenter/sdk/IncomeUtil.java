package cn.caijiajia.customercenter.sdk;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * 收入转化工具类
 *
 * @author weiguangshuai
 * @date 2024/11/28
 */
@Slf4j
public class IncomeUtil {

    /**
     * 收入区间转换
     *
     * @param incomeLowerLimit 收入下限
     * @param incomeUpperLimit 收入上限
     * @return 收入区间字符串
     */
    public static String convertToIncome(Integer incomeLowerLimit, Integer incomeUpperLimit) {
        try {
            if (Objects.isNull(incomeLowerLimit) && Objects.isNull(incomeUpperLimit)) {
                return StringUtils.EMPTY;
            }
            if (Objects.nonNull(incomeLowerLimit) && incomeLowerLimit >= 20000) {
                return "2万及以上";
            }
            if (Objects.nonNull(incomeUpperLimit) && incomeUpperLimit <= 1000) {
                return "1千以下";
            }
            if (incomeLowerLimit >= 1000 && incomeUpperLimit <= 3000) {
                return "1-3千";
            }
            if (incomeLowerLimit >= 3000 && incomeUpperLimit <= 5000) {
                return "3-5千";
            }
            if (incomeLowerLimit >= 5000 && incomeUpperLimit <= 10000) {
                return "5千-1万";
            }
            if (incomeLowerLimit >= 10000 && incomeUpperLimit <= 20000) {
                return "1-2万";
            }
        } catch (Exception e) {
            log.warn("收入接口报错", e);
        }
        return StringUtils.EMPTY;
    }
}
