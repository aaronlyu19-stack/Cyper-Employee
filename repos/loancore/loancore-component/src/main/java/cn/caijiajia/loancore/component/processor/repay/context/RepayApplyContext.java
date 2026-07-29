package cn.caijiajia.loancore.component.processor.repay.context;

import cn.caijiajia.loancore.common.resp.RepayApplyResp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 还款申请上下文对象基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class RepayApplyContext extends RepayContext {


    /**
     * 还款申请响应
     */
    private RepayApplyResp result;

}
