package cn.caijiajia.loancore.component.processor.repay.context;

import cn.caijiajia.loancore.common.resp.RepayTrialResp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 还款试算上下文对象基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class RepayTrialContext extends RepayContext {

    /**
     * 还款试算响应
     */
    private RepayTrialResp result;

}
