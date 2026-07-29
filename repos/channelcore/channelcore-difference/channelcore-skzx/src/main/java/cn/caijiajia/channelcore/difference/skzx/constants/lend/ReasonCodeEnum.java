package cn.caijiajia.channelcore.difference.skzx.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/12/14 11:16
 */
@Getter
@AllArgsConstructor
public enum ReasonCodeEnum {
    REJECT("ICE3699", "审核不通过"),
    FAIL("ICE3698", "通道失败"),
    ;
    private String code;

    private String desc;
}
