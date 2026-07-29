package cn.caijiajia.payment.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 多方分账
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MulShareInfo {

    /**
     * 分账业务类型，资方、保险
     * 参考: {@link cn.caijiajia.payment.common.constant.ShareCodeEnum}
     */
    private String shareCode;

    /**
     * 分账商户号
     */
    private String merchantId;

    /**
     * 分账金额
     */
    private Integer shareAmount;
}
