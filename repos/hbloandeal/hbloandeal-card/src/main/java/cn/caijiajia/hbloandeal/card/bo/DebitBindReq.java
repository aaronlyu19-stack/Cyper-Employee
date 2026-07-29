package cn.caijiajia.hbloandeal.card.bo;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 功能描述：储蓄卡绑卡设置
 *
 * @author liuhao
 * @date 2021/10/29 4:35 下午
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitBindReq extends BankInfoReq {

    @ApiModelProperty("验证码发送场景, 包括新绑卡、切换卡、借款、还款、补签协议支付等场景")
    private String scene;

    @ApiModelProperty("验证码发送子场景,在scene下继续细分，用以给产品用做数据分析，统计策略等，由服务端分配，前端固定传入")
    private String subScene;

    @ApiModelProperty("储蓄卡号")
    private String cardNo;

    @ApiModelProperty("卡号ID")
    private String cardId;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("银行")
    private String bank;

    @ApiModelProperty("资产包")
    private String assetId;

    @ApiModelProperty("是否设置为默认卡")
    private boolean defaultCard;

    @FlowNodeBizData(type = ContextBizDataType.NO)
    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("借/还款环节操作金额")
    private Integer amount;

    @ApiModelProperty("是否勾选权益")
    private Boolean hasSelectedEquity;

    @ApiModelProperty("扩展信息")
    private Map<String, Object> vCodeExtraData;


}
