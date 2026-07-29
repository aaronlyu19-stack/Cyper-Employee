package cn.caijiajia.paymentengine.domain.bo.pay;

import lombok.Data;

/**
 * @author wuxiaoxing
 * @create 2019-03-04 18:45
 */
@Data
public class AppPayParams {
    private String subject;
    private Integer totalAmount;
    private String outTradeNo;
    private String passbackParams;
    private String thirdPayType;
    private String body;
    private String bizCode;
    private String clientIp;
    private String transDetail;
    private String bizSerial;
}
