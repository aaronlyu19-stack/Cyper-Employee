package cn.caijiajia.payment.domain.bo.manage.mgr;


import cn.caijiajia.payment.common.req.paging.BasePagingReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Map;
import java.util.TreeMap;

@Data
@ApiModel(value = "日志列表返回结构体")
public class MgrLogBo extends BasePageBo {

    @ApiModelProperty(value = "操作,返回中文")
    private String operation;

    @ApiModelProperty(value = "维度前值")
    private TreeMap<String,Object> before;

    @ApiModelProperty(value = "维度后值")
    private TreeMap<String,Object> after;

    @ApiModelProperty(value = "工单号")
    private String orderNo;

    @ApiModelProperty(value = "经办人")
    private String manager;

    @ApiModelProperty(value = "审核人")
    private String reviewer;

    @ApiModelProperty(value = "审核完成时间")
    private String finshAt;

    @NotBlank(message = "bizNo不能为空")
    private String bizNo;
    @NotBlank(message = "bizType不能为空")
    private String bizType;
}
