package cn.caijiajia.payment.domain.bo.common.context;

import cn.caijiajia.payment.domain.bo.common.TransResultBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 转账业务流上下文
 *
 * @date 2021-09-01 10:13
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WithdrawApplyContext extends WithdrawContext {

    /**
     * 渠道交易结果
     */
    private TransResultBo transResultBoFullParam;

}
