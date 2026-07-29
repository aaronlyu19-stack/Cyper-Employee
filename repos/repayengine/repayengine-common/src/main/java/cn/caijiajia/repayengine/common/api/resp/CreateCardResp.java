package cn.caijiajia.repayengine.common.api.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 创建卡响应
 * @description: 创建卡响应
 * @author: wuqingwu
 * @create: 2024/09/14 11:26
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "创建卡响应")
public class CreateCardResp {

    /**
     * 错误码
     */
    @ApiModelProperty("错误码")
    private Integer code;
    /**
     * 错误描述
     */
    @ApiModelProperty("错误描述")
    private String message;
    /**
     * 卡ID
     */
    @ApiModelProperty("卡ID")
    private String cardId;
}
