package cn.caijiajia.customercenter.base.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author 黄士民
 * @date 2024/7/3 14:11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplementInfoVo {

    /**
     * 主键id
     */
    @ApiModelProperty("主键id")
    private Long id;

    /**
     * 用户uid
     */
    @ApiModelProperty("用户uid")
    private String uid;

    /**
     * 业务流水号
     */
    @ApiModelProperty("业务流水号")
    private String bizSerial;

    /**
     * 补件信息
     */
    @ApiModelProperty("补件信息")
    private String supplementInfo;

    /**
     * 补件类型
     */
    @ApiModelProperty("补件类型")
    private String type;

    /**
     * 标签
     */
    @ApiModelProperty("标签")
    private String tag;

    /**
     * 场景一级
     */
    @ApiModelProperty("场景一级")
    private String scene;

    /**
     * 二级场景
     */
    @ApiModelProperty("二级场景")
    private String secScene;

    /**
     * 渠道
     */
    @ApiModelProperty("渠道")
    private String channel;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private Date updatedAt;
}
