package cn.caijiajia.payment.bo.allinpay;

import lombok.Data;
import lombok.ToString;

import javax.xml.bind.annotation.*;

/**
 * 用户代扣查询BO
 *
 * Created by Panyuanyuan on 17/9/11.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "QTRANSREQ")
@Data
@ToString
public class AllinPayUserPayQueryBo {

    /** 商户代码 */
    @XmlElement(name = "MERCHANT_ID", required = true)
    private String merchantId;

    /** 交易流水号 */
    @XmlElement(name = "QUERY_SN", required = true)
    private String querySn;

    /** 交易状态条件, 0成功,1失败, 2全部,3退票,4代付失败退款,5代付退票退款,6委托扣款7提现 */
    @XmlElement(name = "STATUS", required = true)
    private String status = "2";

    /** 查询类型:0.按完成日期1.按提交日期，默认为1 */
    @XmlElement(name = "TYPE", required = true)
    private String type = "1";
}
