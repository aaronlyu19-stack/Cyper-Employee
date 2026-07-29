package cn.caijiajia.accountingoperation.common.req.accountadjust.customer;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.AdjustExceedEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @description: 客户维度调账-经办工单减免信息查询Req
 * @author: xiajiyun
 * @createDate: 2022-11-15 7:34 下午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryWorkOrderInfoReq implements Serializable {

    private static final long serialVersionUID = -7579936999478435895L;
    @ApiModelProperty("经办id")
    private List<Long> handledIdList;
    @ApiModelProperty("客户uid")
    private String uid;
    @ApiModelProperty("调整范围")
    private AdjustExceedEnum adjustExceed;

    @ApiModelProperty("直接传中文：普通减免|特殊减免")
    private String adjustType;
    @ApiModelProperty("BPM单号")
    private String taskNo;

    @ApiModelProperty("调整金额最小值")
    private Integer minAdjustAmount;
    @ApiModelProperty("调整金额最大值")
    private Integer maxAdjustAmount;
    @ApiModelProperty("状态")
    private WorkOrderStatusEnum status;

    @ApiModelProperty("工单发起时间-开始")
    private Date startDate;
    @ApiModelProperty("工单发起时间-结束")
    private Date endDate;

    @ApiModelProperty("当前页")
    private Integer pageNum;
    @ApiModelProperty("每页显示的条数")
    private Integer pageSize;

}
