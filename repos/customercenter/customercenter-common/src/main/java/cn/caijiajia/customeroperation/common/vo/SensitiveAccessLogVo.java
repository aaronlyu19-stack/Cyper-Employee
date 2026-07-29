package cn.caijiajia.customeroperation.common.vo;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 功能描述：敏感信息访问日志表
 *
 * @author 刘豪
 * @date 2024/4/30 16:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SensitiveAccessLogVo {

    /**
     * 客户UID
     */
    @ApiModelProperty("uid")
    private String uid;
    /**
     * 内部访问用户UID
     */
    @ApiModelProperty("accessUid")
    private String accessUid;
    /**
     * 访问BPM工单
     */
    @ApiModelProperty("accessBpm")
    private String accessBpm;
    /**
     * 访问说明
     */
    @ApiModelProperty("description")
    private String description;
    /**
     * 创建日期
     */
    @ApiModelProperty("createdAt")
    private String createdAt;
    /**
     * 更新时间
     */
    @ApiModelProperty("updatedAt")
    private String updatedAt;
}
