package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

/**
 * @ClassName LendUseTypeBo
 * @Author wangzhenbin
 * @Date 2019/3/15 2:52 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款所在地信息")
public class LendLocationBo {
    @ApiModelProperty("借款所在地列资方key")
    private Map<String, String> key;

    @ApiModelProperty("借款所在地列表")
    private String label;

    @ApiModelProperty("是否默认选中")
    private boolean selected = false;

    @ApiModelProperty("选中展示文案")
    private String selectedContentDesc;
}
