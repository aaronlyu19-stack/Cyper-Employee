package cn.caijiajia.customercenter.customer.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 使用场景枚举定义
 *
 * @author 黄士民
 * @date 2024/5/8 17:09
 */
@Getter
@AllArgsConstructor
public enum UseSceneEnum {

    /**
     * 贷后委外
     */
    CREDIT_OUTSOURCE("贷后委外"),
    /**
     * 贷后法催
     */
    CREDIT_LAWSUIT("贷后法诉"),
    /**
     * 贷后预测外呼
     */
    CREDIT_FORECAST("贷后预测外呼"),
    /**
     * 人工催收
     */
    MANUAL_CALL("人工催收"),
    /**
     * AI催收
     */
    AI_CALL("AI催收"),
    /**
     * 人工审核
     */
    MANUAL_AUDIT("人工审核"),
    /**
     * 人工服务
     */
    MANUAL_SERVICE("人工客服"),
    /**
     * 人工营销
     */
    MANUAL_MARKETING("人工营销"),
    /**
     * AI营销
     */
    AI_MARKETING("AI电话营销"),
    /**
     * AI短信营销
     */
    AI_SMS_MARKETING("AI短信营销"),
    /**
     * 其他
     */
    OTHER("其他"),

    ;

    /**
     * 使用场景枚举
     */
    private static final Map<String, UseSceneEnum> USE_SCENE_MAP = new HashMap<>();

    static {
        for (UseSceneEnum scene : UseSceneEnum.values()) {
            USE_SCENE_MAP.put(scene.name(), scene);
        }
    }

    private final String desc;

    /**
     * 转换使用场景
     *
     * @param useScene
     * @return
     */
    public static UseSceneEnum covertUseScene(String useScene) {
        return USE_SCENE_MAP.get(useScene);
    }

    /**
     * 校验场景是否存在
     *
     * @param useScene
     * @return
     */
    public static boolean checkIsExist(String useScene) {
        return USE_SCENE_MAP.containsKey(useScene);
    }
}
