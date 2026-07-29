package cn.sunline.cls.base.facility.datafix.constants;

import java.util.Arrays;

/**
 * <pre>
 * 分期修复类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/24
 */
public enum TermFixType {

    /**
     * 同步数据到termlog
     */
    REPAIR,
    /**
     * 修复逾期结转事件
     */
    REPAIR_EXCEED_STATUS,
    /**
     * 修复还款事件
     */
    REPAIR_REPAY,
    /**
     * 修复日切预处理标记
     */
    FIX_PRE_CUT_DAY_TAG

    ;

    public static TermFixType valueFrom(String type) {
        return Arrays.stream(TermFixType.values())
                .filter(termFixType -> termFixType.name().equals(type))
                .findFirst()
                .orElse(null);
    }
}
