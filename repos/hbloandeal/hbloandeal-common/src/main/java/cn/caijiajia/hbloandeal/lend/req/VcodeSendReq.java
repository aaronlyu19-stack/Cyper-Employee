package cn.caijiajia.hbloandeal.lend.req;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 动码
 *
 * @author wangtingting
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VcodeSendReq {

    @ApiModelProperty("验证码发送场景, 包括新绑卡、切换卡、借款、还款、补签协议支付等场景")
    private String scene;

    @ApiModelProperty("子场景用于做埋点数据分析")
    private String subScene;

    @ApiModelProperty("借款卡Id")
    private String lendCardId;

    @ApiModelProperty("还款卡Id")
    private String repayCardId;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("资方token")
    private String bankInfoToken;

    @ApiModelProperty("资方")
    private String banks;

    @ApiModelProperty("放款产品")
    private String assetIds;

    @FlowNodeBizData(type = ContextBizDataType.NO)
    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("全部借出标志")
    private boolean allLoanFlag = false;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("反欺诈交易安全唯一标志，基于借款提交生成")
    private String tradeSafeToken;

    @ApiModelProperty("借款提交金额")
    private Integer lendAmt;
}
