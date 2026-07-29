package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import lombok.Data;

/**
 * @author : wangzhicheng
 * @create 2023/3/29 2:08 PM
 */
@Data
public class EventSendConfigBo {

    /**
     * 线下还款事件接入开关
     */
    private boolean offlineSendOpen = false;

    /**
     * 线下还款灰度策略
     */
    private FunSwitchSmartGrayConfig offlineGrayConfig;

    /**
     * 人工扣款事件接入开关
     */
    private boolean manualDeductSendOpen = false;

    /**
     * 人工扣款灰度策略
     */
    private FunSwitchSmartGrayConfig deductGrayConfig;
}
