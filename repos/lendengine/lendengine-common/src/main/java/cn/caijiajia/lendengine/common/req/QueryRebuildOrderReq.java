package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author handian
 * @Date 2021/11/16 17:03
 * @Description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ApiModel(description = "重建订单查询请求")
public class QueryRebuildOrderReq {
    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty(value = "uid")
    private String uid;
}
