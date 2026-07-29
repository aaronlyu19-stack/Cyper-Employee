package cn.caijiajia.accountingoperation.common.req.offlinerepay;

import cn.caijiajia.accountingoperation.common.bo.ChargeUpInfoBo;
import cn.caijiajia.accountingoperation.common.bo.OfflineRepayOrderInfoTotalBo;
import cn.caijiajia.accountingoperation.common.dto.CustomerDto;
import cn.caijiajia.accountingoperation.common.dto.StagePlanDto;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;

/**
 * Date:2019/1/9
 * Time:上午10:43
 *
 * @author:lilongsheng
 */
@ApiModel("提交工单请求")
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor

public class ReceiptHandleReq {
    @ApiModelProperty("挂账信息")
    private List<ChargeUpInfoBo> transferList;

    @ApiModelProperty("目标分期")
    private List<StagePlanDto> targetPlanBo;

    @ApiModelProperty("源分期")
    private List<StagePlanDto> sourcePlanBo;

    @ApiModelProperty("分期汇总")
    private List<StagePlanDto> summaryPlanBo;

    @ApiModelProperty("转账总金额")
    private Integer sumTransAmount;

    @ApiModelProperty("客户信息")
    private CustomerDto customerBo;

    @ApiModelProperty("应还金额")
    private Integer repayPlanAmount;

    @ApiModelProperty("证明")
    private List<String> certificateList;

    @ApiModelProperty("是否调账")
    private Boolean accountAdjust;

    @ApiModelProperty("操作人员")
    private String operator;

    @ApiModelProperty("工单号")
    private String workOrderNo;

    @ApiModelProperty("线下收款账户")
    private String collectionAccount;

    @ApiModelProperty("踢退原因")
    private String rejectReason;

    @ApiModelProperty("手机号")
    private String phoneNumber;

    @ApiModelProperty("工单任务ID")
    private String taskId;

    @ApiModelProperty("是否部分还款")
    private Boolean partialRepay;

    @ApiModelProperty("是否部分还款stirng")
    private String repaymentStyle;

    @ApiModelProperty("缴款类型")
    private String paymentType;

    @ApiModelProperty("还款说明")
    private String repayExplain;

    private List<OfflineRepayOrderInfoTotalBo> offlineRepayOrderInfoTotalBos;

    public void checkParameter(){
        StringBuilder sb = new StringBuilder();
        if(Objects.isNull(sumTransAmount) || sumTransAmount<=0){
            sb.append("转账总金额不能小于等于0；");
        }
        if(Objects.isNull(repayPlanAmount) || repayPlanAmount<=0){
            sb.append("应还金额不能小于等于0；");
        }
        if(sb.length()>0){
            throw new CjjClientException(12001, sb.toString());
        }
    }

}
