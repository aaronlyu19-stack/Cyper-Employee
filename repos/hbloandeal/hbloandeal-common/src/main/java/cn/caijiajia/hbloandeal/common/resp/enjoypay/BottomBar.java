package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import cn.caijiajia.tradecommon.tradebase.bo.ButtonInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 还享花  底部按钮信息
 * @author wangtingting
 * */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BottomBar {

    /**
     * 还款金额描述
     */
    String repayAmountDesc;

    /**
     * 按钮信息
     */
    ButtonInfo buttonInfo;

    /**
     * 还款中提示
     */
    String repayingTip;
}

