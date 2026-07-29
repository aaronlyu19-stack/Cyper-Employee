package cn.caijiajia.hbloandeal.lend.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class H5StageInfo {

    @ApiModelProperty("分期项key,例：借多久")
    private String stageKey;

    @ApiModelProperty("利率描述,例：年华综合息费率XXX （字段值不为空则展示）")
    private String rateDesc;

    @ApiModelProperty("借款相关信息")
    private List<StageDetail> stageList;

    @ApiModelProperty("免责声明")
    private String disclaimers;

    @ApiModelProperty("公告")
    private String stageNotice;

    @ApiModelProperty("竞品对齐计划-新样式标识")
    private Boolean dropDownBoxTag;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageDetail {

        @ApiModelProperty("期数key")
        private Integer key;

        @ApiModelProperty("期数str")
        private String text;

        @ApiModelProperty("标签")
        private String tagText;

        @ApiModelProperty("期数描述")
        private String stageDesc;

        @ApiModelProperty("是否当前选中的")
        private boolean defaultFlag;

        @ApiModelProperty("是否可用")
        private boolean enable;
    }

}
