package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req;

import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.base.KqXmlContent;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.KqBizType;
import lombok.*;

import javax.xml.bind.annotation.*;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-05-20
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "TxnMsgContent")
@XmlAccessorType(XmlAccessType.FIELD)
public class UserPayInnerReq extends KqXmlContent {

    @XmlElement(name = "txnType", required = true)
    private String txnType = "PUR";

    @XmlElement(name = "interactiveStatus", required = true)
    private String interactiveStatus = "TR1";

    @XmlElement(name = "merchantId", required = true)
    private String merchantId;

    @XmlElement(name = "terminalId", required = true)
    private String terminalId;

    /**
     * 压缩uid到32位
     */
    @XmlElement(name = "customerId", required = true)
    private String customerId;

    /**
     * 是否进行非足额代收标识，
     * 由快钱返回给商户的非足额代收标识，表示其是否有为商户提供非足额代收服务。当 UnderAmount 的值为 1 时，返回该字段。该字段固定值 0，1，2。
     */
    @XmlElement(name = "underAmountId")
    private String underAmountId;

    /**
     * 扣款最低金额
     */
    @XmlElement(name = "minAmount")
    private String minAmount;

    @XmlElement(name = "externalRefNumber", required = true)
    private String bizSerial;

    /**
     * 商户交易时间，格式为yyyyMMddHHmmss
     */
    @XmlElement(name = "entryTime", required = true)
    private String entryTime;

    @XmlElement(name = "amount", required = true)
    private String amount;

    @XmlElement(name = "idType", required = true)
    private String idType = "0";

    @XmlElement(name = "cardHolderName", required = true)
    private String userName;

    @XmlElement(name = "cardHolderId", required = true)
    private String idNo;

    @XmlElement(name = "cardNo", required = true)
    private String cardNo;

    @XmlElementWrapper(name = "extMap")
    @XmlElement(name = "extDate")
    private List<ExtMapForUserPay> extMap;

    @Override
    public KqBizType obtainKqBizType() {
        return KqBizType.USER_PAY;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @XmlType
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class ExtMapForUserPay {

        @XmlElement(name = "key", required = true)
        private String key;

        @XmlElement(name = "value", nillable = true)
        private String value;
    }
}
