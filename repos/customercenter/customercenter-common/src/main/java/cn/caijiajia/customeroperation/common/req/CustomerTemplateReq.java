package cn.caijiajia.customeroperation.common.req;

import cn.caijiajia.customeroperation.common.enums.TemplateTypeEnum;
import cn.caijiajia.customeroperation.common.validator.Enum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 功能描述：客户模版信息Req
 *
 * @author 刘豪
 * @date 2024/4/30 16:40
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerTemplateReq {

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
    @Enum(clazz = TemplateTypeEnum.class, method = "name", allowNull = false, message = "只允许传入TemplateTypeEnum枚举值")
    @ApiModelProperty("templateType")
    private String templateType;

    /**
     * 信息分级
     */
    @NotNull(message = "信息分级不能为空")
    @ApiModelProperty("level")
    private String level;

    /**
     * 信息含义
     */
    @ApiModelProperty("description")
    private String description;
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
     * 枚举值要求
     */
    @ApiModelProperty("enumDataRequired")
    private List<SystemConfigReq> enumDatas;

    /**
     * 最大更新频率（每天）
     */
    @ApiModelProperty("updateLimit")
    private Integer updateLimit;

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
    @ApiModelProperty("sensitiveDataLevel")
    private String sensitiveDataLevel;

    /**
     * 关联取值输入项Key
     */
    @ApiModelProperty("featureKey")
    private String featureKey;

    /**
     * 输入项说明
     */
    @ApiModelProperty("featureKeyDescription")
    private String featureKeyDescription;

}
