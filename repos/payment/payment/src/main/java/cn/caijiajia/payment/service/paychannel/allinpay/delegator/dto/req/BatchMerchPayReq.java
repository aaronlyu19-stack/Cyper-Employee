package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BatchMerchPayReq {

    private String merchantId;

    private BizTypeEnum bizType;

    private String bizSerial;

    /**
     * 交易执行时刻
     */
    private Date submitTime;

    /**
     * 公对公打款交易创建时间，记录备注用
     */
    private Date createdAt;

    /**
     * 银行卡或存折上的所有人姓名
     */
    private String userName;

    /**
     * 银行卡或存折号码
     */
    private String accountNo;

    /**
     * 银行代码
     */
    private String bankCode;

    private Long amount;

    /**
     * 支付行号
     */
    private String unionBank;

    /**
     * 交易附言，填入网银的交易备注,可以在网银明细中查询到该字段信息，但部分银行可能不支持
     */
    private String summary;
}
