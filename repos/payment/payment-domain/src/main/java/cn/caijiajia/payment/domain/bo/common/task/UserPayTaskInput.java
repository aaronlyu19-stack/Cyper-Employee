package cn.caijiajia.payment.domain.bo.common.task;

import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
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
public class UserPayTaskInput {

    /**
     * 代收上下文参数
     */
    private UserPayApplyContext userPayApplyContext;

}
