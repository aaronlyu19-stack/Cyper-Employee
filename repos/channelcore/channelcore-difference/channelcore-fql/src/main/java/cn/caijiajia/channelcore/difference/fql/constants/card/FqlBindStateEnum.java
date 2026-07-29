package cn.caijiajia.channelcore.difference.fql.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 银行卡绑定状态
 * @author: xiajiyun
 * @createDate: 2023-03-30 5:23 下午
 */
@Getter
@AllArgsConstructor
public enum FqlBindStateEnum {

    SUCCESS(1,"绑定成功"),
    FAIL(2,"绑定失败"),
            ;

    private Integer value;
    private String desc;
}
