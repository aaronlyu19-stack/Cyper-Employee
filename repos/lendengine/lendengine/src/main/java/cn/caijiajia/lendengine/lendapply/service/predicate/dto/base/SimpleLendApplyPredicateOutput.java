package cn.caijiajia.lendengine.lendapply.service.predicate.dto.base;

import lombok.Data;

/**
 * 借款申请校验
 *
 * @author liMingLiang
 */
@Data
public class SimpleLendApplyPredicateOutput {

    /**
     * 是否合法、有效
     */
    private boolean valid;

    /**
     * 拦截场景错误信息响应
     * 当 {@code valid} 字段为 {@code true} 时，该字段需传值
     */
    private BlockScenePayload blockScenePayload;
}
