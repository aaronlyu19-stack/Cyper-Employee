package cn.caijiajia.accountingoperation.common.req.accountadjust;

import cn.caijiajia.guardplus.common.page.PageQueryReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 调账规则操作日志查询实体模型
 * create by fuxiaofei
 * at 2021/9/9 11:05 上午
 */
@ApiModel
@Data
@ToString
public class AccountAdjustConfigLogReq extends PageQueryReq {

    /**
     * 操作时间范围-开始时间
     */
    @ApiModelProperty(value = "操作时间范围-开始时间")
    private Date operateTimeStart;

    /**
     * 操作时间范围-结束时间
     */
    @ApiModelProperty(value = "操作时间范围-结束时间")
    private Date operateTimeEnd;

    /**
     * 模块
     */
    @ApiModelProperty(value = "模块")
    private String operateModule;

    /**
     * 操作类型
     */
    @ApiModelProperty(value = "操作类型")
    private String operateType;

    /**
     * 操作人部门
     */
    @ApiModelProperty(value = "操作人部门")
    private String operationDepartment;

    /**
     * 操作人uid
     */
    @ApiModelProperty(value = "操作人uid")
    private String operateUid;

    /**
     * 操作人姓名
     */
    @ApiModelProperty(value = "操作人姓名")
    private String operateUsername;

    /**
     * 操作明细
     */
    @ApiModelProperty(value = "操作明细")
    private String operateDetail;
}
