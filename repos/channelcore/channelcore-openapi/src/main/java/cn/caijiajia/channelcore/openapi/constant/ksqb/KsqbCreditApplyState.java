package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 授信申请状态
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbCreditApplyState {
    PROCESSING("处理中"),
    SUCCESS("成功"),
    FAIL("失败"),
    ;

    private String desc;

}
