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
@AllArgsConstructor
@NoArgsConstructor
public class BaoFooUserPayInnerReq {

    /**
     * 交易子类
     * 分账取值25
     */
    @JSONField(name = "txn_sub_type")
    private String txnSubType;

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
     * 银行编码
     */
    @JSONField(name = "pay_code")
    private String payCode;

    /**
     * 安全标识
     * <p>
     * 默认为：2
     * 1:不进行信息严格验证
     * 2:对四要素（身份证号、持卡人姓名、银行卡绑定手机、卡号）进行严格校验
     */
    @Builder.Default
    @JSONField(name = "pay_cm")
    private String payCm = "2";

    /**
     * 卡号
     */
    @JSONField(name = "acc_no")
    private String cardNo;

    /**
     * 身份证类型
     * <p>
     * 固定值：01
     * 01认为身份证号
     */
    @Builder.Default
    @JSONField(name = "id_card_type")
    private String idCardType = "01";

    /**
     * 身份证号
     */
    @JSONField(name = "id_card")
    private String idNo;

    /**
     * 用户姓名
     */
    @JSONField(name = "id_holder")
    private String name;

    /**
     * 手机号
     */
    @JSONField(name = "mobile")
    private String mobile;

    /**
     * 商户订单号
     * <p>
     * 唯一订单号，8-50 位字母和数字，
     * 注：支付请求中trans_id作为主键，如果有重复的交易请求存在，以第一个成功交易为准，后续重复交易不被受理。
     * 不支持商户提交重复订单号，对重复订单号将直接提示订单已经提交。
     */
    @JSONField(name = "trans_id")
    private String bizSerial;

    /**
     * 交易金额
     * <p>
     * 单位：分
     * 例：1元则提交100
     */
    @JSONField(name = "txn_amt")
    private Long amount;

    /**
     * 订单日期
     * <p>
     * 14 位定长
     * 格式：年年年年月月日日时时分分秒秒
     */
    @JSONField(name = "trade_date", format = "yyyyMMddHHmmss")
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


    /**
     * 商户流水号
     * <p>
     * 8-20 位字母和数字，每次请求都不可重复
     */
    @JSONField(name = "trans_serial_no")
    private String transSerialNo;


    /**
     * 分账信息
     */
    @JSONField(name = "share_info")
    private String shareInfo;

    /**
     * 通知地址
     */
    @JSONField(name = "notify_url")
    private String notifyUrl;
}
