package cn.caijiajia.hbloandeal.lend.v4;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 借款确认异常标识
 *
 * @author: gyk
 * @date: 2023/02/20
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendConfirmErrorFlagBo {

    @ApiModelProperty("是否已经用过")
    private Boolean alreadyUse;
}
