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
public enum CheckStateEnum {

    ACCESS_SUCCESS(1, "撞库通过"),
    ACCESS_FAIL(2, "撞库失败"),
    ;

    private int value;

    private String desc;

}
