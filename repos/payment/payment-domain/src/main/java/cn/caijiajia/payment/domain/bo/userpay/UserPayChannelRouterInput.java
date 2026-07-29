package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.domain.bo.common.context.UserPayContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 代扣渠道路由入参
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserPayChannelRouterInput {

    /**
     * 代收上下文参数
     */
    private UserPayContext userPayContext;

}
