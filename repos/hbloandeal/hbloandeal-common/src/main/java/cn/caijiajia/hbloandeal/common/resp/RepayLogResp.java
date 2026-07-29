package cn.caijiajia.hbloandeal.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * @author shehong
 * @date 2019/8/12
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "查询还款日志返回参数")
public class RepayLogResp {

    @ApiModelProperty("ID")
    private Integer id;

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("还款提交流水")
    private String repayLogId;

    @ApiModelProperty("还款提交父流水")
    private String parentLogId;

    @ApiModelProperty("还款金额")
    private Integer repayAmount;

    @ApiModelProperty("还款成功金额")
    private Integer successAmount;

    @ApiModelProperty("还款卡ID")
    private String repayCardId;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("还款状态")
    private String status;

    @ApiModelProperty("还款失败原因")
    private String failCause;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    private Date updatedAt;

    @ApiModelProperty("还款订单号")
    private String orderNo;

    @ApiModelProperty("还款分期号")
    private String planNo;

    @ApiModelProperty("是否打包还款")
    private Boolean isPack;

    @ApiModelProperty("提交tradeorder流水")
    private String submitNo;

    @ApiModelProperty("还款渠道")
    private String repayChannel;

    @ApiModelProperty("扩展信息")
    private String extend;
}
