package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponentData;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;


/**
 * 借款整合区配置信息 - 借款5.0
 *
 * @author gyk
 * @date 2024-07-09
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendV5OtherLendAreaConfig {

    @ApiModelProperty("整合区标题")
    private String title;

    @ApiModelProperty("整合区子配置列表")
    private List<LendLayoutComponentData.ChildrenComponent> childrenComponentList;

}
