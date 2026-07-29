package cn.caijiajia.customeroperation.common.vo;

import cn.caijiajia.customeroperation.common.req.SystemConfigReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 功能描述：客户中心使用客户模板VO
 *
 * @author 刘豪
 * @date 2024/5/1 13:48
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerCenterTemplateVo {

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
    @NotNull(message = "每天最大更新频率必填不能为空")
    @ApiModelProperty("updateLimit")
    private Integer updateLimit;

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


}
