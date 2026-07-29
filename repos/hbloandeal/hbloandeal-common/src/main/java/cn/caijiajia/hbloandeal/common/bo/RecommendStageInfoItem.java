package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.common.bo
 * @date:2020/8/25
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("推荐分期条目")
public class RecommendStageInfoItem {
    @ApiModelProperty("推荐分期信息")
    private String recommendStageContent;

    @ApiModelProperty("推荐分期按钮描述")
    private String recommendStageButtonDesc;
}
