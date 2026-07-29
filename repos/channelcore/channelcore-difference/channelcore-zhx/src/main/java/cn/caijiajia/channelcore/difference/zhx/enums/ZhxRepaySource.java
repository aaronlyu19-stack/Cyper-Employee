package cn.caijiajia.channelcore.difference.zhx.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum ZhxRepaySource {
    APP("还呗APP"),
    AUTO_DEDUCT("系统批扣"),
    AO("线下"),
    CHANNEL_MANUAL("渠道主动还款"),
    OTHER("其它")
    ;
    private String msg;

}
