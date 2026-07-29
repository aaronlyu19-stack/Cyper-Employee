package cn.caijiajia.payment.service.paychannel.yqb.bo.base;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
public class YqbSignBaseResp {
    /**
     * 应答码
     */
    private String respCode;
    /**
     * 应答描述
     */
    private String respMsg;
    /**
     * 商户流水号
     */
    private String merchantSeqNo;
}
