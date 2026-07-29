package cn.caijiajia.payment.service.paychannel.yqb.bo.base;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
public class YqbSignBaseReq {
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 银行预留手机
     */
    private String mobile;
    /**
     * 银行卡号
     */
    private String cardNo;
    /**
     * 身份证号
     */
    private String idNo;
    /**
     * 真实姓名
     */
    private String name;
}
