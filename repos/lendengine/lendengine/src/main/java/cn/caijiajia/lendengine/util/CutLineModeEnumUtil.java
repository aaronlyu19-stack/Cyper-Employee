package cn.caijiajia.lendengine.util;

import cn.caijiajia.applycenter.common.constant.cutline.CutLineModeEnum;

/**
 * 断直连模式枚举
 *
 * @author 付晓飞
 * @date 2022/11/15 11:39 上午
 */
public class CutLineModeEnumUtil {

    public static boolean isCutLineMode(String mode) {
        return CutLineModeEnum.CUT_LINE_FOCUS_LOAN_MIX_MODE.name().equals(mode) || CutLineModeEnum.CUT_LINE_ZHX_MIX_MODE.name().equals(mode);
    }

    public static boolean isCutLineMode(CutLineModeEnum mode) {
        return CutLineModeEnum.CUT_LINE_FOCUS_LOAN_MIX_MODE.equals(mode) || CutLineModeEnum.CUT_LINE_ZHX_MIX_MODE.equals(mode);
    }

}
