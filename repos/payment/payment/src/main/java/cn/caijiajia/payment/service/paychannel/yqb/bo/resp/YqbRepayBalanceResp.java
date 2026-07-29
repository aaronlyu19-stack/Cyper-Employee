package cn.caijiajia.payment.service.paychannel.yqb.bo.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqbRepayBalanceResp {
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
    private Long balance;
}
