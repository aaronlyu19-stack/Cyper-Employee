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
@ApiModel("借款用途信息")
public class LendUseTypeBo {
    @ApiModelProperty("借款用途列资方key")
    private Map<String, String> key;

    @ApiModelProperty("借款用途列表")
    private String label;

    @ApiModelProperty("是否默认选中")
    private boolean selected = false;
}
