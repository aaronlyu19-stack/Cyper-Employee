package cn.caijiajia.channelcore.difference.fql.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 短信发送状态
 * @author: xiajiyun
 * @createDate: 2023-03-29 6:30 下午
 */
@Getter
@AllArgsConstructor
public enum FqlSendStateEnum {

    SUCCESS(1, "发送成功"),
    FAIL(0, "发送失败"),
    ;

    private Integer value;
    private String desc;

}
