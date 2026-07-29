package cn.caijiajia.repayengine.common.api.vo;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 还款记录
 *
 * @author: wuqingwu
 * @create: 2025/07/08 10:10
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayRecordVo {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("提交流⽔号「还款申请传入」")
    private String bizSerial;

    @ApiModelProperty("还款申请流水号「repayengine生成」")
    private String repayApplyNo;

    @ApiModelProperty("应还金额")
    private Integer repayAmount;

    @ApiModelProperty("订单号列表")
    private List<String> stageOrderNos;

    /**
     * @see RepayStatus
     */
    @ApiModelProperty("当前还款状态")
    private String repayStatus;

    @ApiModelProperty("还款状态描述")
    private String statusDesc;

    @ApiModelProperty("请求来源")
    private String requestSource;

    /**
     * @see RepayWay
     */
    @ApiModelProperty("还款方式")
    private String repayWay;

    @ApiModelProperty("还款成功金额")
    private Integer repaySuccessAmount;

    @ApiModelProperty("还款失败金额")
    private Integer repayFailureAmount;

    @ApiModelProperty("还款申请时间")
    private Date createAt;

    @ApiModelProperty("还款申请更新时间")
    private Date updateAt;

    @ApiModelProperty("外部流⽔号,扩展参数中取")
    private String channelRepaySerial;

    @ApiModelProperty("入账时间,扩展参数中取")
    private String writeoffDt;

}
