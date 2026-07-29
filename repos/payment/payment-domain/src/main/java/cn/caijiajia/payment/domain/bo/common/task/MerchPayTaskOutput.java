package cn.caijiajia.payment.domain.bo.common.task;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MerchPayTaskOutput {
    private TransResultStatus transResultStatus;
}
