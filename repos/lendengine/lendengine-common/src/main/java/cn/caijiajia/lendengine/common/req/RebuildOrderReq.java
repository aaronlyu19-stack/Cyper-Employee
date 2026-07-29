package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import lombok.*;

import javax.validation.constraints.NotNull;

/**
 * Name: cn.caijiajia.lendengine.common.req<br>
 * Date: 2020-03-11<br>
 * Time: 18:23<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("重建订单")
public class RebuildOrderReq {

    @NotNull(message = "uid")
    private String uid;

    @NotNull(message = "newOrderNo不能为空")
    private String newOrderNo;

    @NotNull(message = "oldOrderNo不能为空")
    private String oldOrderNo;

    @NotNull(message = "cusOrderNo不能为空")
    private String cusOrderNo;
}
