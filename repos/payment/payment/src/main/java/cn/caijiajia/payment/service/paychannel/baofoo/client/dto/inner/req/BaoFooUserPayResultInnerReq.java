package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.req;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/9/30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaoFooUserPayResultInnerReq {

    /**
     * 交易子类
     * 取值：31
     */
    @Builder.Default
    @JSONField(name = "txn_sub_type")
    private String txnSubType = "31";

    /**
     * 接入类型
     */
    @Builder.Default
    @JSONField(name = "biz_type")
    private String bizType = "0000";

    /**
     * 终端号
     */
    @JSONField(name = "terminal_id")
    private String terminalId;

    /**
     * 商户号
     */
    @JSONField(name = "member_id")
    private String merchantId;

    /**
     * 商户流水号
     * <p>
     * 8-20 位字母和数字，每次请求都不可重复
     */
    @JSONField(name = "trans_serial_no")
    private String transSerialNo;


    /**
     * 原始商户订单号
     * <p>
     * 商户提交的标识支付的唯一原订单号
     */
    @JSONField(name = "orig_trans_id")
    private String originTransId;

    /**
     * 订单日期
     * <p>
     * 原交易订单时间，14 位定长。
     * 格式：年年年年月月日日时时分分秒秒
     */
    @JSONField(name = "orig_trade_date", format = "yyyyMMddHHmmss")
    private Date launchTime;

    /**
     * 附加字段，长度不超过 128 位
     */
    @Builder.Default
    @JSONField(name = "additional_info")
    private String additionalInfo = "";

    /**
     * 请求方保留域
     */
    @JSONField(name = "req_reserved")
    private String reqReserved;

}
