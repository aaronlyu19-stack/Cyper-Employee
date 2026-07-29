package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019/10/12
 */
@Data
public class BaoFooCardVerifyInnerRespContent {

    /**
     * 认证结果码
     * <p>
     * 0：亲，认证成功（收费）
     * 1：亲，认证信息不一致（收费）
     * 3：亲，认证失败（不收费）
     * 9：亲，其他异常（不收费）
     */
    @JSONField(name = "code")
    private String code;

    /**
     * 认证结果描述
     */
    @JSONField(name = "desc")
    private String desc;

    /**
     * 商户订单号
     */
    @JSONField(name = "trans_id")
    private String transId;

    /**
     * 交易流水号
     */
    @JSONField(name = "trade_no")
    private String tradeNo;

    /**
     * 收费标示
     * <p>
     * Y：收费
     * N：不收费
     */
    @JSONField(name = "fee")
    private String fee;

    /**
     * 机构响应码
     */
    @JSONField(name = "org_code")
    private String orgCode;

    /**
     * 机构响应描述
     */
    @JSONField(name = "org_desc")
    private String orgDesc;

    /**
     * 银行编码
     */
    @JSONField(name = "bank_id")
    private String bankId;

    /**
     * 银行简称
     */
    @JSONField(name = "bank_description")
    private String bankDescription;
}
