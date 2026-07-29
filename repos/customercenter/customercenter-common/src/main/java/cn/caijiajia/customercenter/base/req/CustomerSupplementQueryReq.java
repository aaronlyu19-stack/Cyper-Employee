package cn.caijiajia.customercenter.base.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客户补件信息查询请求模型
 *
 * @author 付晓飞
 * @date 2024/6/28 上午11:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("客户补件信息查询请求模型")
public class CustomerSupplementQueryReq {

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
     * 类型
     */
    @ApiModelProperty("类型")
    private String type;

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
}
