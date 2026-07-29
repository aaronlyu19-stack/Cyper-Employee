package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(description = "代扣提交预申请")
public class GetUserPayToolInfoReq {

    // =================== 用户信息 ======================
    @NotNull(message = "uid 不能为空")
    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("用户姓名")
    private String userName;
    // =================== 用户信息 ======================

    // =================== 银行卡信息 ======================
    @ApiModelProperty(value = "银行卡类型", example = "CardTypeEnum.CREDIT-信用卡，CardTypeEnum.DEBIT-储蓄卡")
    private CardTypeEnum cardTypeEnum;

    @ApiModelProperty("卡号")
    private String cardNo;

    @ApiModelProperty("银行名称")
    private String bankName;
    // =================== 银行卡信息 ======================

    // =================== 交易信息 ======================
    @ApiModelProperty(value = "支付金额", required = true)
    private int amount;

    @ApiModelProperty("业务场景 code 码")
    private String bizCode;

    @ApiModelProperty("外部指定支付渠道，扣款渠道列表从列表中选择")
    private List<ThirdPartyChannel> supportPayChannelList;
    // =================== 交易信息 ======================

    // =================== 订单信息 ======================
    @ApiModelProperty("资金方id")
    private String bankId;

    @ApiModelProperty("资金包id")
    private String assetId;

    @ApiModelProperty("订单所属渠道，类似京东经融")
    private String orderChannel;

    @ApiModelProperty("客户账订单号")
    private String stageOrderNo;
    // =================== 订单信息 ======================
}
