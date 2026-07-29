package cn.caijiajia.customercenter.base.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Date;

/**
 * 补件信息 DTO
 * 使用于：创建补件信息请求；查询补件信息返回
 *
 * @author 付晓飞
 * @date 2024/6/27 下午7:45
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("补件信息")
public class CustomerSupplementDto {

    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    private Long id;

    /**
     * 用户uid
     */
    @ApiModelProperty("用户uid")
    @NotBlank(message = "用户uid不能为空")
    private String uid;

    /**
     * 渠道
     */
    @ApiModelProperty("渠道")
    @NotBlank(message = "渠道不能为空")
    private String channel;

    /**
     * 业务流水号
     */
    @ApiModelProperty("业务流水号")
    @NotBlank(message = "业务流水号不能为空")
    private String bizSerial;

    /**
     * 补充信息
     */
    @ApiModelProperty("补充信息")
    @NotBlank(message = "补充信息不能为空")
    private String supplementInfo;

    /**
     * 类型
     */
    @ApiModelProperty("类型")
    @NotBlank(message = "type不能为空")
    private String type;

    /**
     * tag
     */
    @ApiModelProperty("tag")
    private String tag;

    /**
     * 场景
     */
    @ApiModelProperty("场景")
    private String scene;

    /**
     * 子场景
     */
    @ApiModelProperty("子场景")
    private String secScene;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

}
