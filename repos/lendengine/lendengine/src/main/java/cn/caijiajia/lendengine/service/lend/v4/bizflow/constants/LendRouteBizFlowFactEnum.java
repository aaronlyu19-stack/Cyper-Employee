package cn.caijiajia.lendengine.service.lend.v4.bizflow.constants;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import lombok.Getter;

/**
 * @author liMingLiang
 */
public enum LendRouteBizFlowFactEnum implements IElementProvided {

    /**
     * LendRouteBizFlowFactEnum
     */
    USE_CACHED_ROUTE_RESULT("useCachedRouteResult", "使用缓存的借款路由结果"),

    /**
     * 通过率模型缓存key
     */
    USE_CACHED_PASS_MODEL_RESULT_FLAG("passModelResultUseCachedFlag", "使用缓存的通过率模型结果"),
    PASS_MODEL_VERSION("passModelVersion", "通过率模型版本"),
    PASS_MODEL_RESULT("ai_heavy_route_loan_pass_model_v4_result", "通过率模型结果"),

    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    LendRouteBizFlowFactEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
