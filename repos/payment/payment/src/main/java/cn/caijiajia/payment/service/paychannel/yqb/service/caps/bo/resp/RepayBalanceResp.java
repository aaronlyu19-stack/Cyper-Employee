package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 垫资户余额查询
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayBalanceResp {
    /**
     * 响应编码
     */
    private String respCode;
    /**
     * 响应备注
     */
    private String respMsg;
    /**
     * 余额
     */
    private BigDecimal balance;
}
