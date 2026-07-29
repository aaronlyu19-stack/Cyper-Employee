package cn.caijiajia.repayengine.common;

import cn.caijiajia.repayengine.common.constant.IFunSwitch;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Map;

/**
 * uid 统一灰度策略
 * <p>confplus的灰度需要基于前端请求才能做，
 * 对于后端发起的请求没有p_u没办法做灰度，
 * 因此需要考虑一个更友好的解决办法</p>
 *
 * @Auther: houjun
 * @Date: 2019/3/21 03:54
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FunSwitchWithUidGrayConfig {

    private Map<String, Condition> switchMap;

    /**
     * 如果入参funSwitch为空，则返回false
     * 如果入参funSwitchConfig为空，或者未在{@link #switchMap}中包含则返回funSwitch中默认的开关
     * 如果funSwitch中默认的开关值为空，则返回false
     * 灰度逻辑判断:
     *
     * <li>如果{@link Condition#uidFirstLetterIn} 和 {@link Condition#uidIn}都为空的时候，则认为不灰度<li/>
     * <li>如果{@link Condition#uidFirstLetterIn}不为空 则看uid的是字母是否匹配,匹配返回true<li/>
     * <li>如果{@link Condition#uidIn}不为空 则看uid是否匹配,匹配返回true<li/>
     * <li>{@link Condition#uidFirstLetterIn} 和 {@link Condition#uidIn} 则uid只要符合任一规则均返回true<li/>
     * <p/>
     *
     * @param funSwitch       功能
     * @param funSwitchConfig 功能开开配置
     * @return 是否打开，true-打开
     */
    public static boolean isSwitchOn(IFunSwitch funSwitch, FunSwitchWithUidGrayConfig funSwitchConfig, String uid) {
        if (funSwitch == null) {
            return false;
        }
        Condition condition = null;
        if (funSwitchConfig != null && funSwitchConfig.switchMap != null) {
            condition = funSwitchConfig.switchMap.get(funSwitch.getFunName());
        }
        if (condition == null) {
            Boolean signal = funSwitch.getSignal();
            return signal == null ? false : signal;
        }
        Boolean signal = condition.signal;
        if (signal != null && signal.booleanValue() == true) {
            return uidMatch(uid, condition);
        }
        return false;
    }

    private static boolean uidMatch(String uid, Condition condition) {
        if (StringUtils.isBlank(condition.uidFirstLetterIn) &&
                StringUtils.isBlank(condition.uidIn)) {
            return true;
        }
        if (StringUtils.isBlank(uid)) {
            return false;
        }
        if (StringUtils.isBlank(condition.uidFirstLetterIn)) {
            return match(uid, condition.uidIn);
        }
        if (StringUtils.isBlank(condition.uidIn)) {
            return match(uid.substring(0, 1), condition.uidFirstLetterIn);
        }
        return match(uid.substring(0, 1), condition.uidFirstLetterIn) || match(uid, condition.uidIn);
    }

    private static boolean match(String matchStr, String matchStrList) {
        return Arrays.asList(matchStrList.split(",")).contains(matchStr);
    }


    public boolean isSwitchOn(IFunSwitch funSwitch, String uid) {
        return isSwitchOn(funSwitch, this, uid);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    private static class Condition {
        private Boolean signal;
        /**
         * 为空则认为不限制,多个值以逗号分隔
         */
        private String uidFirstLetterIn;
        /**
         * 为空则认为不限制，多个值以逗号分隔
         */
        private String uidIn;

    }

}
