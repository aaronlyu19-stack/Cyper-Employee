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
public class BaoFooCardVerifyInnerReqContent {

    /**
     * 商户号
     */
    @JSONField(name = "member_id")
    private String merchantId;

    /**
     * 终端号
     */
    @JSONField(name = "terminal_id")
    private String terminalId;

    /**
     * 商户订单号（自定义订单号）
     * String(50)
     */
    @JSONField(name = "trans_id")
    private String bizSerial;

    /**
     *
     */
    @JSONField(name = "trade_date", format = "yyyyMMddHHmmss")
    private Date launchTime;

    /**
     * 卡号
     */
    @JSONField(name = "acc_no")
    private String cardNo;

    /**
     * 身份证号
     */
    @JSONField(name = "id_card")
    private String idNo;

    /**
     * 证件类型
     */
    @Builder.Default
    @JSONField(name = "id_type")
    private String idType = "0";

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
     * 卡类型
     * 101:借记卡，102:信用卡
     */
    @JSONField(name = "card_type")
    private String cardType;

    /**
     * 验证类型
     * 12：两要素（银行卡号 + 姓名） 123：三要素（银行卡号 + 姓 名 + 身份证号） 1234：四要素（银行卡号 + 姓 名 + 身份证号 + 银行卡预留 手机号）
     */
    @Builder.Default
    @JSONField(name = "verify_element")
    private String verifyElement = "1234";

    /**
     * 行业类型
     */
    @Builder.Default
    @JSONField(name = "industry_type")
    private String industryype = "A1";
}
