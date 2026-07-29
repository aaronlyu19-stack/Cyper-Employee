package cn.caijiajia.hbloandeal.lend.req;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author shehong
 * @date 2019/12/2
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VcodeSendV2Req {

    @ApiModelProperty("验证码发送场景, 包括新绑卡、切换卡、借款、还款、补签协议支付等场景")
    private String scene;

    @ApiModelProperty("验证码发送子场景,在scene下继续细分，用以给产品用做数据分析，统计策略等，由服务端分配，前端固定传入")
    private String subScene;

    @ApiModelProperty("借款卡Id")
    private String lendCardId;

    @ApiModelProperty("还款卡Id")
    private String repayCardId;

    @ApiModelProperty("手机号")
    private String mobile;

    @FlowNodeBizData(type = ContextBizDataType.NO)
    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("反欺诈交易安全唯一标志，基于借款提交生成")
    private String tradeSafeToken;

    @ApiModelProperty("借款提交金额")
    private Integer lendAmt;

    @ApiModelProperty("是否勾选权益")
    private Boolean hasSelectedEquity;
}
