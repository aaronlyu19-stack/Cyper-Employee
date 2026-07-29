package cn.caijiajia.hbloandeal.common.req;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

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
@ApiModel(description = "动码发送请求参数")
public class SendVCodeReq {

    @ApiModelProperty("验证码发送场景, 包括新绑卡、切换卡、借款、还款、补签协议支付等场景")
    private String scene;

    @ApiModelProperty("验证码发送子场景,在scene下继续细分，用以给产品用做数据分析，统计策略等，由服务端分配，前端固定传入")
    private String subScene;

    @ApiModelProperty("储蓄卡ID")
    private String cardId;

    @ApiModelProperty("储蓄卡号")
    private String cardNo;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("放款方")
    private String assetBank;

    @ApiModelProperty("放款方产品")
    private String assetProductId;

    @ApiModelProperty("是否设置为默认卡")
    private boolean defaultCard;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("身份证号, 未认证用户绑卡时，客户端会传该字段")
    private String idNo;

    @ApiModelProperty("用户真实姓名, 未认证用户绑卡时，客户端会传该字段")
    private String userName;

    @ApiModelProperty("产品类型")
    private String productType;

    @ApiModelProperty("扩展信息")
    private Map<String, Object> vCodeExtraData;

    @ApiModelProperty("绑卡场景")
    private String process;

    private String loanLifeToken;

    @ApiModelProperty("业务流水号")
    @FlowNodeBizData(type = ContextBizDataType.NO)
    private String bizSerialId;

    @ApiModelProperty("借/还款环节操作金额")
    private Integer amount;

}
