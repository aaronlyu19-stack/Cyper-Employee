package cn.caijiajia.channelcore.difference.zhx.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum ZhxRepayWay {
    AUTO_DEDUCT("[系统]自动批扣"),
    MANUAL_REPAY("[用户]主动还款"),
    MANUAL_DEDUCT("人工扣款"),
    AO_OFFLINE("[数禾对公]线下还款"),
    OUTER_OFFLINE("[第三方对公]线下还款")
    ;
    private String msg;

}
