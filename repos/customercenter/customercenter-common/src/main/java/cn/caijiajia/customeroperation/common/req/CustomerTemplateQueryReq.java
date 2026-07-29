package cn.caijiajia.customeroperation.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 功能描述：客户模版信息查询Req
 *
 * @author 刘豪
 * @date 2024/4/30 16:40
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerTemplateQueryReq {

    /**
     * 信息字段编码,用户查询详情，传入参数ID
     */

    @ApiModelProperty("id")
    private Long id;

    /**
     * 租户ID
     */
    @ApiModelProperty("tenantId")
    private String tenantId;

    /**
     * 信息字段编码
     */
    @NotBlank(message = "信息字段编码不能为空")
    @ApiModelProperty("code")
    private String code;

    /**
     * 信息字段名称
     */
    @NotBlank(message = "信息字段名称不能为空")
    @ApiModelProperty("name")
    private String name;

    /**
     * 信息分类
     */
    @NotBlank(message = "信息分类不能为空")
    @ApiModelProperty("templateType")
    private String templateType;

    /**
     * 信息分级
     */
    @NotNull(message = "信息分级不能为空")
    @ApiModelProperty("level")
    private String level;

    /**
     * 是否区分渠道
     */
    @NotNull(message = "是否区分渠道信息不能为空")
    @ApiModelProperty("channelDiff")
    private Boolean channelDiff;

    /**
     * 实名后必填
     */
    @NotNull(message = "实名后必填不能为空")
    @ApiModelProperty("requiredAfterRealNamed")
    private Boolean requiredAfterRealNamed;

    /**
     * 客户编号唯一
     */
    @NotNull(message = "客户编号唯一必填不能为空")
    @ApiModelProperty("requiredAfterRealNamed")
    private Boolean customerNoUnique;

    /**
     * 来源部门
     */
    @ApiModelProperty("maintenanceDepartment")
    private String maintenanceDepartment;

    /**
     * 枚举值要求
     */
    @NotNull(message = "枚举值要求必填不能为空")
    @ApiModelProperty("enumDataRequired")
    private Boolean enumDataRequired;


    /**
     * 字段上报类型
     */
    @ApiModelProperty("字段上报类型")
    private String reportType;


    /**
     * 是否敏感数据
     */
    @NotNull(message = "是否敏感数据必填不能为空")
    @ApiModelProperty("sensitiveData")
    private Boolean sensitiveData;

    /**
     * 敏感数据等级
     */
    @NotBlank(message = "敏感数据等级必填不能为空")
    @ApiModelProperty("敏感数据等级")
    private String sensitiveDataLevel;

    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    private String createdBy;

    /**
     * 查询开始时间
     */
    @ApiModelProperty("查询开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    /**
     * 查询结束时间
     */
    @ApiModelProperty("查询结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /**
     * 当前第几页，从1开始
     */
    @ApiModelProperty("当前第几页，从1开始")
    private Integer currentPage = 1;

    /**
     * 当前每页条数
     */
    @ApiModelProperty("当前每页条数")
    private Integer pageSize = 10;


}
