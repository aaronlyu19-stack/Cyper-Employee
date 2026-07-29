package cn.caijiajia.payment.domain.bo.common;

import lombok.*;

/**
 * @description 渠道方银行信息
 * @autor GengZhuozhuo
 * @date 2021-11-11
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PayChannelBankInfo {

    /**
     * 银行编码
     */
    private String bankCode;

}
