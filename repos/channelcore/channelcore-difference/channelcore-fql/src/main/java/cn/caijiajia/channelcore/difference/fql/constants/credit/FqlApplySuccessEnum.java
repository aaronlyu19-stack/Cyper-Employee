package cn.caijiajia.channelcore.difference.fql.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 发起授信是否成功
 * @author: xiajiyun
 * @createDate: 2023-03-29 4:25 下午
 */
@Getter
@AllArgsConstructor
public enum FqlApplySuccessEnum {

    /**
     * 1-成功
     * <p>
     * 0-失败
     * <p>
     * 默认是1，授信进件的资料字段缺少、或者不满足授信条件、或者当前时间不允许授信进件等，可以返回0
     */
    SUCCESS(1, "成功"),
    FAIL(0, "失败"),
    ;

    private Integer value;
    private String desc;
}
