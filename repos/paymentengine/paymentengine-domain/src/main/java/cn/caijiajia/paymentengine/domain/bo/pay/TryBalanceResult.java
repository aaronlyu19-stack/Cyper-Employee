package cn.caijiajia.paymentengine.domain.bo.pay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @create 2019-03-01 16:53
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TryBalanceResult {
    private String msg;
    private boolean success;
}
