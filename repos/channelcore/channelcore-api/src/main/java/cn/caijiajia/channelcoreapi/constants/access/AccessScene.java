package cn.caijiajia.channelcoreapi.constants.access;

import cn.caijiajia.guaranteeriskbiz.common.constant.AccessSceneEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 撞库场景
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
@AllArgsConstructor
@Getter
public enum AccessScene {

    /**
     * 准入撞库
     */
    ACCESS("admit"),

    /**
     * 进件撞库
     */
    CREDIT_APPLY("apply"),

    /**
     * 放款撞库
     */
    LEND_SUBMIT("lend"),

    ;

    private final String inputStep;


}
