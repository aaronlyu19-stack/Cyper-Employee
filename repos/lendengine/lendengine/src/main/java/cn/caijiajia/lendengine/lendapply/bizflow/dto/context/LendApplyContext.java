package cn.caijiajia.lendengine.lendapply.bizflow.dto.context;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 业务上下文不可存储用户敏感信息
 *
 * @author liMingLiang
 */
@Getter
@Setter
public class LendApplyContext {

    /**
     * 拦截场景错误信息输出，向上游返回时包装成异常抛出
     */
    @NotNull(message = "blockSceneOutput 不能为空")
    private BlockSceneOutput blockSceneOutput;

    /**
     * bizFlow启动时间，该字段仅用于监控，不应该用于业务处理
     */
    private Date bfLaunchTime;
}
