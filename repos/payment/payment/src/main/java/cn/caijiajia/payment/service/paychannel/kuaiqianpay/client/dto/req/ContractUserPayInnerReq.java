package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req;

import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.base.KqXmlContent;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.KqBizType;
import lombok.*;

import javax.xml.bind.annotation.*;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-05-17
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "TxnMsgContent")
@XmlAccessorType(XmlAccessType.FIELD)
public class ContractUserPayInnerReq extends KqXmlContent {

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

    @XmlElement(name = "spFlag", required = true)
    private String spFlag = "QPay02";

    @XmlElement(name = "externalRefNumber", required = true)
    private String bizSerial;

    /**
     * 用于使用非足额代收服务的商户上送的非足额支付标识，非足额代扣：1，协议支付非足额：2。如未上送或值不合法，则按标准的交易请求处理，不进行非足额支付。
     */
    @XmlElement(name = "underAmountId")
    private String underAmountId;

    /**
     * 扣款最低金额
     */
    @XmlElement(name = "minAmount")
    private String minAmount;

    /**
     * 商户发送交易请求时的系统时间，20190111151320
     */
    @XmlElement(name = "entryTime", required = true)
    private String submitTime;

    /**
     * 消费金额，最多保留小数后 2 位
     */
    @XmlElement(name = "amount", required = true)
    private String amount;

    /**
     * 支付标记，绑卡完成后，快钱会返回改值，商户系统需保存该值，再次消费时与 customerId 作为匹配条件，获取相应卡号进行消费
     */
    @XmlElement(name = "payToken", required = true)
    private String payToken;

    @XmlElementWrapper(name = "extMap")
    @XmlElement(name = "extDate")
    private List<ExtMapForContractUserPay> extMap;

    @Override
    public KqBizType obtainKqBizType() {
        return KqBizType.CONTRACT_USER_PAY;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @XmlType
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class ExtMapForContractUserPay {

        @XmlElement(name = "key", required = true)
        private String key;

        @XmlElement(name = "value", nillable = true)
        private String value;
    }
}
