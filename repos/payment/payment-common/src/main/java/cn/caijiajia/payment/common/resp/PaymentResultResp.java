package cn.caijiajia.payment.common.resp;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LiLinZhi
 * @date 2018-11-11 下午5:51
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResultResp {

    /**
     * 渠道方返回的code
     */
    private Integer code;

    /**
     * 返回上游的code
     */
    private Integer hbCode;

    private String message;

    private TransResultStatus result;

    private Integer amount;

    /**
     * 支付系统内部流水号
     */
    private String transSerial;

    /**
     * payment支付流水号
     */
    private String merchSerial;

    /**
     * 商户号
     */
    private String merchId;

    /**
     * 商户号明细
     */
    private MerchInfoResp merchInfoResp;

    /**
     * 第三方支付流水号
     */
    private String thirdPartySerial;

    /**
     * 支付渠道列表
     */
    private List<String> channels;

    private String transResultCode;

    /**
     * 恒丰专用借据号
     */
    private String thirdInfo;

    private AppPayTransResp appPayInfo;

    /**
     * 三方流水号
     */
    private String merchTransSerial;

    /**
     * 特殊原因枚举，cn.caijiajia.payment.common.constant.TransLogSpecialStatus<br />
     * 注：该枚举随时会新增新的枚举值，需要注意代码处理
     */
    private String specialStatus;

    /**
     * 上游调支付接口时传递的交易流水号
     * 使用场景：上游对账时会使用该字段，不能为空
     * 需求：http://jira.caijj.net/browse/JYLC-2155
     */
    private String bizSerial;

    /**
     * 支付渠道
     */
    private String thirdPartyChannel;

    /**
     * 扩展属性
     */
    private JSONObject extend;

    /**
     * 审批流信息
     */
    private BpmInfoResp bpmInfoResp;

    private String name;

    private String cardNo;

    private String bankName;
}
