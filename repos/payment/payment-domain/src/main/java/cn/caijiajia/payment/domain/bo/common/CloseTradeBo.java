package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.constant.TransType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 代扣关单
 *
 * @date 2021-09-29 15:24
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloseTradeBo {

    private String bizSerial;

    private TransType transType;
}
