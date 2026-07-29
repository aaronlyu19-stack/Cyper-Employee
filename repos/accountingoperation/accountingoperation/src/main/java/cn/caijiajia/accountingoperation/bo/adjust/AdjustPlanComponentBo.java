package cn.caijiajia.accountingoperation.bo.adjust;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

/**
 * @description: 能调账的分期
 * @author: xiajiyun
 * @createDate: 2023-01-11 5:29 下午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdjustPlanComponentBo implements Serializable {

    private static final long serialVersionUID = 2757729836973195845L;

    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("成分")
    private ComponentsEnum component;

    @ApiModelProperty("百分比")
    private Integer percent;


}
