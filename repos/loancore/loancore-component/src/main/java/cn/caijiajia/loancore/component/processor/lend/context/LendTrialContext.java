package cn.caijiajia.loancore.component.processor.lend.context;

import cn.caijiajia.loancore.common.resp.LendTrialResp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 放款试算上下文对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class LendTrialContext extends LendContext {

    /**
     * 结果对象
     */
    private LendTrialResp result;
}
