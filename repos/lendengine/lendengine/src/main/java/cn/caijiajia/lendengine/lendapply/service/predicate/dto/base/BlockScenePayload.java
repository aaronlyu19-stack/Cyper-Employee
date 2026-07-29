package cn.caijiajia.lendengine.lendapply.service.predicate.dto.base;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 拦截场景错误信息响应
 *
 * @author liMingLiang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockScenePayload {

    /**
     * 错误码
     */
    private Integer errorCode;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 拦截场景序号，可以泛化为描述信息
     */
    private String blockedSceneSeqNo;

    /**
     * 类名
     */
    private String className;

    /**
     * 方法名
     */
    private String method;

    /**
     * 行号
     */
    private int lineNumber;
}
