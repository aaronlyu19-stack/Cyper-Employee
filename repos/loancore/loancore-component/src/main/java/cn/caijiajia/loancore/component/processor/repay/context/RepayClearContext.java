package cn.caijiajia.loancore.component.processor.repay.context;

import cn.caijiajia.loancore.common.resp.RepayClearResp;
import cn.caijiajia.loancore.common.resp.RepayIncomeResp;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 还款解锁上下文对象基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Setter
@Getter
@ToString
@Accessors(chain = true)
public class RepayClearContext extends RepayContext {


    /**
     * 还款解锁响应
     */
    private RepayClearResp result;

}
