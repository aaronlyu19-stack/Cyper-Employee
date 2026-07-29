package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 借款
 * @author wangtingting
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StageBo {

    @ApiModelProperty("期数")
    private String text;

    @ApiModelProperty("期数key值")
    private Integer key;

    @ApiModelProperty("期数描述")
    private String stageDesc;

    @ApiModelProperty("是否默认选中")
    private Boolean defaultFlag;

    @ApiModelProperty("是否可选，不可选时有特定话术")
    private Boolean enable;

    @ApiModelProperty("角标url")
    private String tagUrl;

    @ApiModelProperty("角标标签文字")
    private String tagText;


    @ApiModelProperty("是否强制不能二次路由")
    private boolean forceToDisableForReRoute;
}
