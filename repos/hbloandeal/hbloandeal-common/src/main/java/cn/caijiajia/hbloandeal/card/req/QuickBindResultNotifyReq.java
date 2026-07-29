package cn.caijiajia.hbloandeal.card.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;

/**
 * 一键绑卡回调通知请求
 *
 * @author sjh
 * @date 2022/2/9 10:26 AM
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuickBindResultNotifyReq extends BankInfoReq {


    @ApiModelProperty("流水号")
    @NotNull(
            message = "流水号不能为空"
    )
    private String bizSerialNo;
}
