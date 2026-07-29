package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.paymentengine.common.enums.PayBizTypeCode;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;


/**
 * @author wuxiaoxing
 * @create 2019-01-30 15:32
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("支付接口请求参数")
public class PayReq {

    @ApiModelProperty("uid")
    @NotNull(message = "uid 不能为空")
    private String uid;

    @ApiModelProperty("一次提交流水号，要求唯一")
    @NotNull(message = "bizSerial 不能为空")
    private String bizSerial;

    @ApiModelProperty("前置交易流水号")
    @NotNull(message = "frontBizNo 不能为空")
    private String frontBizNo;

    @ApiModelProperty("支付类型")
    @NotNull(message = "payBizType 不能为空")
    private PayBizTypeCode payBizType;

    @ApiModelProperty("请求来源")
    @NotNull(message = "requestSource 不能为空")
    private String requestSource;

    /**
     * @deprecated 可用largeAmount代替
     */
    @ApiModelProperty("交易金额，单位分")
    @Deprecated
    private Integer amount;

    @ApiModelProperty("较大规模交易金额，单位分")
    private Long largeAmount;

    /**
     * 交易信息,json结构，不同的业 务类型结构体会不一样
     * merch_pay cn.caijiajia.payment.common.req.MerchPayReq
     * user_pay cn.caijiajia.payment.common.req.UserPayReq
     * BALANCE_WITHDRAW cn.caijiajia.paymentcore.common.bo.BalanceWithdrawPayInfo
     */
    @ApiModelProperty("交易信息,json结构")
    @NotNull(message = "payInfo 不能为空")
    private JSONObject payInfo;

    @ApiModelProperty("交易扩展信息")
    private JSONObject extend;
}
