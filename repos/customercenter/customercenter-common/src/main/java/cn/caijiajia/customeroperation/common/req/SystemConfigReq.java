package cn.caijiajia.customeroperation.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：系统配置表Req
 *
 * @author 刘豪
 * @date 2024/4/30 17:19
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemConfigReq {

    /**
     * 信息编码，存储枚举Key
     */

    @ApiModelProperty("key")
    private String key;
    /**
     * 信息名称, 存储枚举Name
     */

    @ApiModelProperty("name")
    private String name;
    /**
     * 配置分类,枚举的属性，如职业，收入，性别
     */

    @ApiModelProperty("templateType")
    private String templateType;

    /**
     * 配置信息字段
     */

    @ApiModelProperty("templateCode")
    private String templateCode;
    /**
     * 启用状态， 1-启用，0-禁用
     */

    @ApiModelProperty("enable")
    private Boolean enable;

    /**
     * 创建人
     */
    @ApiModelProperty("createdBy")
    private String createdBy;
    /**
     * 更新人
     */
    @ApiModelProperty("updatedBy")
    private String updatedBy;
}
