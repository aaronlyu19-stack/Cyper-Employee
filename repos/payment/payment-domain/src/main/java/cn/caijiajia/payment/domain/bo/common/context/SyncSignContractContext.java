package cn.caijiajia.payment.domain.bo.common.context;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 同步签约记录请求参数
 *
 * @date 2021-09-01 15:25
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SyncSignContractContext {

    /**
     * 用户id
     */
    private String uid;
}
