package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.bo.TemplateFileBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("挂帐详情返回值")
public class ChargeUpWorkOrderDetailResp {
    @ApiModelProperty("还款渠道")
    private String repayChannel;
    @ApiModelProperty("转账开始时间")
    private Date transStartDate;
    @ApiModelProperty("转账结束时间")
    private Date transEndDate;
    @ApiModelProperty("挂帐的总数量")
    private Integer totalCount;
    @ApiModelProperty("挂帐的总金额")
    private Long totalAmount;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("拒绝原因")
    private String rejectReason;
    @ApiModelProperty("相同的总数")
    private Integer sameCount;
    @ApiModelProperty("差异的总数")
    private Integer differentCount;
    @ApiModelProperty("差异详情")
    private Map<String, String> differentMap;
    @ApiModelProperty("附件列表")
    private List<TemplateFileBo> fileList;
}
