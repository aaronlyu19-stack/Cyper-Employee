package cn.caijiajia.payment.domain.bo.common.task;

import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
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
public class MerchPayTaskInput {

    /**
     * 代付上下文参数
     */
    private MerchPayApplyContext merchPayApplyContext;

}
