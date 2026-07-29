package cn.caijiajia.hbloandeal.lend.layout;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * 借款组件数据
 *
 * @author gyk
 * @date 2022/8/2 2:39 PM
 */
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class LendLayoutComponentData {

    @ApiModelProperty("按钮是否吸底")
    private Boolean bottomSuction;

    @ApiModelProperty("组件对客标题")
    private String title;

    @ApiModelProperty("组件对客栏位输入框默认话术")
    private String placeholder;

    @ApiModelProperty("组件埋点信息")
    private String trackName;

    @ApiModelProperty("子组件信息")
    private List<ChildrenComponent> children;

    @ApiModelProperty("业务对客数据")
    private Map data;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChildrenComponent{

        @ApiModelProperty("组件唯一编码")
        private String bizKey;

        @ApiModelProperty("组件类型")
        private String type;

        @ApiModelProperty("组件顺序")
        private Integer order;

        @ApiModelProperty("组件名称")
        private String name;

        @ApiModelProperty("组件埋点信息")
        private String trackName;

        @ApiModelProperty("业务对客数据")
        private Map data;

        @ApiModelProperty("竞品对齐计划 - 目前只真对整合区默认展示用")
        private boolean defaultItem;
    }
}
