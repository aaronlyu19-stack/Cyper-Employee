package cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-05-21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KqRespErrorMsg {

    private String errorCode;

    private String errorMessage;
}
