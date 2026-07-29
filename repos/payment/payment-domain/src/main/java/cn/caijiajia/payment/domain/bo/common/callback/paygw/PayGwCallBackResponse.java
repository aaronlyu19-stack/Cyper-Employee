package cn.caijiajia.payment.domain.bo.common.callback.paygw;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.*;

/**
 * paygw 回调响应
 *
 * @date 2021-09-28 14:58
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PayGwCallBackResponse {

    /**
     * 回调响应code
     */
    private int reponseCode;

    /**
     * 回调响应code描述
     */
    private String reponseDesc;

    /**
     * 回调结果
     */
    private TransResultStatus transResultStatus;
    
}
