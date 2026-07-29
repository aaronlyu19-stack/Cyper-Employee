package cn.caijiajia.repayengine.domain.context;

import cn.caijiajia.repayengine.common.req.SoldRepaySubmitReq;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * 出让订单还款流程上下文
 * @author Claude Code
 * @date 2026-03-13
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class SoldRepayFlowContext extends RepayContext {

    /**
     * 还款提交请求
     */
    private SoldRepaySubmitReq req;
}