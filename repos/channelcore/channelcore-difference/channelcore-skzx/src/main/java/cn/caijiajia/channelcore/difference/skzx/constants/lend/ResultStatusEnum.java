package cn.caijiajia.channelcore.difference.skzx.constants.lend;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 18:23
 */
@Getter
@AllArgsConstructor
public enum ResultStatusEnum {
    SUCCESS("S", "成功"),
    FAIL("F", "失败"),
    PROCESSING("P", "处理中"),
    LOSS("U", "该申请号不存在(掉单)");

    private String code;
    private String desc;
}
