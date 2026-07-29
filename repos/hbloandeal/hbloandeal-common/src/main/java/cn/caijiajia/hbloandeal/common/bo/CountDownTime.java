package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2021/12/9 2:54 PM
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CountDownTime {
    @ApiModelProperty("倒计时（秒）")
    private int downTime;

    @ApiModelProperty("倒计时描述")
    private String downTimeDesc;
}
