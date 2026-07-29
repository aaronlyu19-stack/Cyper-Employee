package cn.caijiajia.customercenter.base.resp.customer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：客户注销执行结果
 *
 * @author 刘豪
 * @date 2024/12/10 14:28
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCloseActionResult {
    /**
     * 执行结果
     */
    private boolean result;

}
