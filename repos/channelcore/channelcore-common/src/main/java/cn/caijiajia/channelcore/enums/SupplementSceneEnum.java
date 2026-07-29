package cn.caijiajia.channelcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：补件场景
 *
 * @author 刘豪
 * @date 2024/8/26 10:28
 */
@AllArgsConstructor
@Getter
public enum SupplementSceneEnum {
    APPLY("申请"),
    CHANNEL_APPLY("渠道进件"),
    LEND_SUPPLEMENT("贷中补件"),
    COMMON_SUPPLEMENT("通用补件"),
    CUSTOMER_FIX("客服修改资料"),
    OTHER("其他未知场景");

    // 描述
    private final String desc;
}
