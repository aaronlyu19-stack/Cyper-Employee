package cn.caijiajia.payment.common.resp;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(value = "查询交易结果响应")
public class TransLogResp {

    @ApiModelProperty(value = "交易结果", required = true, example = "SUCCESS:成功，FAILED:失败，UNKNOWN:处理中，需要调用交易结果查询接口来同步交易状态")
    private String result;

    /**
     * 商户号
     */
    @ApiModelProperty(value = "支付渠道商户号")
    private String merchId;

    /**
     * 支付渠道交易流水号
     */
    @ApiModelProperty(value = "支付渠道交易流水号")
    private String merchSerial;

    /**
     * 渠道方返回的code
     */
    @ApiModelProperty(value = "渠道方返回的code")
    private Integer code;

    @ApiModelProperty(value = "渠道方返回的交易结果描述")
    private String message;

    /**
     * 支付渠道
     */
    @ApiModelProperty(value = "交易使用支付渠道")
    private String thirdPartyChannel;

    @ApiModelProperty(value = "交易金额单位：分")
    private Long amount;

    /**
     * bpm审批信息
     */
    @ApiModelProperty(value = "代付审批流信息")
    private BpmInfoResp bpmInfoResp;

    /**
     * 扩展属性
     */
    @ApiModelProperty(hidden = true)
    private JSONObject extend;

    /**
     * 支付渠道列表
     */
    @ApiModelProperty(hidden = true)
    private List<String> channels;

    /**
     * 支付系统内部流水号
     */
    @ApiModelProperty(hidden = true)
    private String transSerial;

    /**
     * 三方流水号
     */
    @ApiModelProperty(hidden = true)
    private String merchTransSerial;

    /**
     * 分账商户号明细
     */
    @ApiModelProperty(hidden = true)
    private MerchInfoResp merchInfoResp;

    /**
     * 支付渠道响应 code
     */
    @ApiModelProperty(hidden = true)
    private String payChannelRespCode;

    /**
     * 返回上游的code
     */
    @ApiModelProperty(hidden = true)
    private Integer hbCode;

    /**
     * 第三方支付流水号
     */
    @ApiModelProperty(hidden = true)
    private String thirdPartySerial;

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

    @ApiModelProperty(hidden = true)
    private String name;

    @ApiModelProperty(hidden = true)
    private String cardNo;

    @ApiModelProperty(hidden = true)
    private String bankName;

}
