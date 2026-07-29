package cn.caijiajia.accountingoperation.common.constants;

import cn.sunline.common.annotation.enums.EnumInfo;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/5 20:49
 */
@EnumInfo({
        "I|初始化",
        "S|成功",
        "F|失败",
        "C|取消",
        "R|撤销"
})
public enum NegotiateStatus {

    /**
     * 初始化
     */
    I(false),
    /**
     * 成功
     */
    S(false),
    /**
     * 失败
     */
    F(true),
    /**
     * 取消
     */
    C(true),
    /**
     * 撤销
     */
    R(true);

    final private boolean isTerminal;

    NegotiateStatus(boolean isTerminal) {
        this.isTerminal = isTerminal;
    }

    /**
     * 协商还款非终态状态
     *
     * @return
     */
    public static List<NegotiateStatus> negotiateNotTerminalStatus() {
        return Lists.newArrayList(I, S);
    }
}
