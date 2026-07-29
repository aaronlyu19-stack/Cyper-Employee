package cn.caijiajia.payment.common.resp;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "代付申请响应")
public class MerchPayResultResp {

    /**
     * 交易结果 枚举值：{@link cn.caijiajia.payment.common.constant.inner.TransResultStatus}
     * 对外只会返回三种状态
     *  终态：SUCCESS, FAILED
     *  处理中：UNKNOWN
     */
    @ApiModelProperty(value = "交易结果", required = true, example = "SUCCESS:成功，FAILED:失败，UNKNOWN:处理中，需要调用交易结果查询接口来同步交易状态")
    private String transResultStatus;

    /**
     * 审批流信息
     */
    @ApiModelProperty(value = "代付审批流信息")
    private BpmInfoResp bpmInfoResp;

    /**
     * 渠道方返回的code
     */
    @ApiModelProperty(value = "业务code，渠道方返回的业务 code 码", hidden = true)
    private Integer code;

    /**
     * 渠道方放回的 code ，上 code 非 int 类型会为 null ，建议使用下面 code 字段
     */
    @ApiModelProperty(hidden = true)
    private String payChannelRespCode;

    /**
     * 返回上游的code
     */
    @ApiModelProperty(hidden = true)
    private Integer hbCode;
    @ApiModelProperty(hidden = true)
    private String message;
    @ApiModelProperty(hidden = true)
    private Integer amount;

    /**
     * 支付系统内部流水号
     */
    @ApiModelProperty(hidden = true)
    private String transSerial;

    /**
     * payment支付流水号
     */
    @ApiModelProperty(hidden = true)
    private String merchSerial;

    /**
     * 商户号
     */
    @ApiModelProperty(hidden = true)
    private String merchId;

    /**
     * 商户号明细
     */
    @ApiModelProperty(hidden = true)
    private MerchInfoResp merchInfoResp;

    /**
     * 第三方支付流水号
     */
    @ApiModelProperty(hidden = true)
    private String thirdPartySerial;

    /**
     * 支付渠道列表
     */
    @ApiModelProperty(hidden = true)
    private List<String> channels;

    @ApiModelProperty(hidden = true)
    private String transResultCode;

    /**
     * 恒丰专用借据号
     */
    @ApiModelProperty(hidden = true)
    private String thirdInfo;

    @ApiModelProperty(hidden = true)
    private AppPayTransResp appPayInfo;

    /**
     * 三方流水号
     */
    @ApiModelProperty(hidden = true)
    private String merchTransSerial;

    /**
     * 特殊原因枚举，cn.caijiajia.payment.common.constant.TransLogSpecialStatus<br />
     * 注：该枚举随时会新增新的枚举值，需要注意代码处理
     */
    @ApiModelProperty(hidden = true)
    private String specialStatus;

    /**
     * 上游调支付接口时传递的交易流水号
     * 使用场景：上游对账时会使用该字段，不能为空
     * 需求：http://jira.caijj.net/browse/JYLC-2155
     */
    @ApiModelProperty(hidden = true)
    private String bizSerial;

    /**
     * 支付渠道
     */
    @ApiModelProperty(hidden = true)
    private String thirdPartyChannel;

    /**
     * 扩展属性
     */
    @ApiModelProperty(hidden = true)
    private JSONObject extend;

    /**
     * 实际退款卡号
     */
    @ApiModelProperty(hidden = true)
    private String refundCardNo;

    @Deprecated
    public MerchPayResultResp(String transResultStatus, BpmInfoResp bpmInfoResp,
                              Integer code, String payChannelRespCode, Integer hbCode,
                              String message, Integer amount, String transSerial,
                              String merchSerial, String merchId, MerchInfoResp merchInfoResp,
                              String thirdPartySerial, List channels, String transResultCode,
                              String thirdInfo, AppPayTransResp appPayInfo, String merchTransSerial,
                              String specialStatus, String bizSerial, String thirdPartyChannel,
                              JSONObject extend) {
        this(transResultStatus, bpmInfoResp, code, payChannelRespCode, hbCode,
                message, amount, transSerial, merchSerial, merchId, merchInfoResp,
                thirdPartySerial, channels, transResultCode, thirdInfo, appPayInfo,
                merchTransSerial, specialStatus, bizSerial, thirdPartyChannel, extend,
                null);
    }

}
