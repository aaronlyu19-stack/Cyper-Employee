package cn.caijiajia.hbloandeal.lend.v2.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * Created by Terry on 2019/9/27.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageInfo {

    @ApiModelProperty("分期key")
    private String stageKey;

    @ApiModelProperty("分期提示")
    private String stageNotice;

    @ApiModelProperty("分期列表")
    private List<StageDetail> stageList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageDetail {

        @ApiModelProperty("分期")
        private Integer key;

        @ApiModelProperty("分期str")
        private String text;

        @ApiModelProperty("标签")
        private String tagText;

        @ApiModelProperty("分期描述")
        private String stageDesc;

        @ApiModelProperty("是否当前选中的")
        private boolean defaultFlag;

        @ApiModelProperty("是否可用")
        private boolean enable;
    }

}
