package cn.caijiajia.hbloandeal.common.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * 单个问卷场景配置（survey_config 的 value）
 * <p>
 * 开关、Hengine 决策 key、超时阈值收敛到此单一配置对象；新增场景在 survey_config 追加一项即可。
 *
 * @author 黄昊
 * @since 2026-06-18
 */
@Getter
@Setter
public class SurveySceneConfig {

    /**
     * 该场景问卷总开关，灰度/应急关闭（关闭时 fetch 直接返回 showSurvey=false）
     */
    private Boolean enable;

    /**
     * 该场景对应的 Hengine 决策 key（研发维护 scene→key 映射，需在 hengine_strategy_config 中登记）
     */
    private String decisionKey;

    /**
     * 该场景 Hengine 调用硬超时（ms），缺省 500
     */
    private Integer hengineTimeoutMs;

    /**
     * 获取超时阈值，缺省 500ms
     */
    public int resolveTimeoutMs() {
        return hengineTimeoutMs == null || hengineTimeoutMs <= 0 ? 500 : hengineTimeoutMs;
    }

    /**
     * 是否开启
     */
    public boolean isEnabled() {
        return Boolean.TRUE.equals(enable);
    }
}
