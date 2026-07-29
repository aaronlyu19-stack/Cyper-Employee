package cn.caijiajia.paymentengine.domain.bo.pay;

import cn.caijiajia.payment.common.constant.PayStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/05/13 16:51
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CorporatePayResultBo {

    private String bizSerial;

    private PayStatus payStatus;

    private String payDesc;

    private String thirdPartySerial;
}
