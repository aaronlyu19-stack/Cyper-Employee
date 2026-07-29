package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款状态
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbRepayState {
    PROCESSING("处理中"),
    SUCCESS("成功"),
    FAIL("失败"),

    ;

    private String desc;

}
