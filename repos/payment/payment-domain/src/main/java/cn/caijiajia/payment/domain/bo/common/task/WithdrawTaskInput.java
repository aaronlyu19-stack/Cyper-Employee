package cn.caijiajia.payment.domain.bo.common.task;

import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawApplyContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WithdrawTaskInput {

    /**
     * 上下文参数
     */
    private WithdrawApplyContext withdrawApplyContext;

}
