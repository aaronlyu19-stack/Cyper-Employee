package cn.caijiajia.repayengine.common.api.resp;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 还款结果
 * @description: 还款结果
 * @author: wuqingwu
 * @create: 2024/09/09 16:17
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款提交结果返回")
public class RepayResultResp {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("提交流⽔号「还款申请传入」")
    private String bizSerial;

    @ApiModelProperty("流水号「repayEngine生成」")
    private String repayApplyNo;

    @ApiModelProperty("还款金额")
    private Integer repayAmount;

    @ApiModelProperty("成功扣款金额")
    private Integer successAmount;

    @ApiModelProperty("失败扣款金额")
    private Integer failureAmount;

    @ApiModelProperty("当前还款状态")
    private String repayStatus;

    @ApiModelProperty("还款申请时间")
    private Date createAt;

    @ApiModelProperty("还款申请更新时间")
    private Date updateAt;

    @ApiModelProperty("错误码")
    private Integer code;

    @ApiModelProperty("错误描述")
    private String message;

    @ApiModelProperty("扣款单明细")
    private List<DeductBillVo> deductBillList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeductBillVo {
        @ApiModelProperty("扣款流水号「repayengine生成」")
        private String deductBillNo;

        @ApiModelProperty("扣款金额")
        private Integer deductAmount;

        @ApiModelProperty("当前扣款状态")
        private DeductStatus deductStatus;

        @ApiModelProperty("扣款渠道")
        private String dedcutChannel;

        @ApiModelProperty("状态描述信息")
        private String message;

        @ApiModelProperty("支付渠道流水号")
        private String channelSerial;

    }
}
