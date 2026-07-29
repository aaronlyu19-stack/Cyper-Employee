package cn.caijiajia.paymentengine.common.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/07 17:39
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BanlanceWithDrawResp {

    @ApiModelProperty("请求流水号")
    private String bizSerial;
    @ApiModelProperty("处理状态")
    private String handleStatus;
    @ApiModelProperty("状态描述")
    private String handleDesc;
}
