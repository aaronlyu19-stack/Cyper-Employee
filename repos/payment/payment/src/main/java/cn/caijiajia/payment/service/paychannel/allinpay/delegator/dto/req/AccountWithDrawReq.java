package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountWithDrawReq {

    private String merchantId;

    private String bizCode;

    private BizTypeEnum bizType;

    private String bizSerial;

    private String accountNo;

    private String bankAccountNo;

    private Long amount;
}
