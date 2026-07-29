package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountSignUpResp {
    /**
     * 结果码
     */
    private String respCode;
    /**
     * 备注
     */
    private String memo;
    /**
     * 平安付会员号
     */
    private String customerId;
}
