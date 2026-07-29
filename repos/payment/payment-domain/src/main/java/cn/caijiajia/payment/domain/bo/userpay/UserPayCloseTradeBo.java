package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.TransType;
import lombok.*;

/**
 * 代扣关单
 *
 * @date 2021-09-29 15:24
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserPayCloseTradeBo {

    private String bizSerial;

    private TransType transType;
}
