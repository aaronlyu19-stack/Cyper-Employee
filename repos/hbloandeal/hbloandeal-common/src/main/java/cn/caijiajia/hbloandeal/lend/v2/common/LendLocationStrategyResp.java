package cn.caijiajia.hbloandeal.lend.v2.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 借款所在地策略返回
 * @author: gyk
 * @date: 2022/06/30
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendLocationStrategyResp {

    @ApiModelProperty("是否展示")
    private boolean isShow;

    @ApiModelProperty("居住地列表")
    private List<String> lendLocationBoList;

    @ApiModelProperty("默认居住地")
    private String selectedLabel;

    @ApiModelProperty("居住地对客外层展示key")
    private String lendLocationKey;

}
