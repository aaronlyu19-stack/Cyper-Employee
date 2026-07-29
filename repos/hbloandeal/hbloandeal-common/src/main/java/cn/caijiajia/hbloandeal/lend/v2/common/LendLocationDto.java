package cn.caijiajia.hbloandeal.lend.v2.common;

import cn.caijiajia.hbloandeal.common.bo.LendLocationBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 借款所在地对象
 * @author: zhouling
 * @date: 2021/8/26
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendLocationDto {

    @ApiModelProperty("标题")
    private String lendLocationKey;

    @ApiModelProperty("公告")
    private String lendLocationNotice;

    @ApiModelProperty("所在地方列表")
    private List<LendLocationBo> lendLocationBoList;

    @ApiModelProperty("借款所在地描述")
    private String lendLocationDesc;

    @ApiModelProperty("描述位置")
    private String descPosition;

    @ApiModelProperty("借款所在地默认话术文本")
    private String defaultLocationContent;

    @ApiModelProperty("是否展示，策略用")
    private boolean isShow;
}
