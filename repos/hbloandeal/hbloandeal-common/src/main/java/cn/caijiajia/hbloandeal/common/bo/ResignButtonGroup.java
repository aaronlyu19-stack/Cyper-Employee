package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 重新签约按钮
 *
 * @author 林选伟
 * @date 2020/12/24 5:51 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "按钮信息")
public class ResignButtonGroup {
    @ApiModelProperty("返回上一步按钮信息")
    private ButtonBo negativeInfo;

    @ApiModelProperty("立即认证按钮信息")
    private ButtonBo positiveInfo;
}
