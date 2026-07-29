package cn.caijiajia.lendengine.lendapply.bizflow.dto.context;

import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import lombok.Getter;
import lombok.Setter;

/**
 * 拦截场景错误信息输出
 *
 * @author liMingLiang
 */
@Getter
@Setter
public class BlockSceneOutput {

    /**
     * 交易流程是否合法、有效
     */
    private Boolean invalid;

    /**
     * 拦截场景错误信息负载
     * 当 {@code valid} 字段为 {@code true} 时，该字段需传值
     */
    private BlockScenePayload blockScenePayload;

}
