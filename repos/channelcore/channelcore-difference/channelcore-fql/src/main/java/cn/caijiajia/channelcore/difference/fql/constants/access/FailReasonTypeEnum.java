package cn.caijiajia.channelcore.difference.fql.constants.access;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2023-03-28 4:52 下午
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum FailReasonTypeEnum {

    REGISTERED(1, "已注册"),
    CREDIT_GRANTED(2, "已授信"),
    BLACKLIST_OR_FROZEN(3, "黑名单或已冻结"),
    ;

    private Integer value;

    private String desc;

}
