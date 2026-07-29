package cn.caijiajia.hbloandeal.lend.v2.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * CardListSwitch
 *
 * @author: 卡优化相关开关
 * @date: 2023/06/26
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardListSwitch {

    @ApiModelProperty("切换卡不触发试算")
    private Boolean switchCardNoTrial = false;

    @ApiModelProperty("新样式灰度开关")
    private Boolean newStyleSwitch = false;
}
