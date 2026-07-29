package cn.caijiajia.hbloandeal.lend.layout;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 借款组件数据 - 父组件
 *
 * @author gyk
 * @date 2022/8/2 2:39 PM
 */
@Data
public class LendComponentParent {

    private String ComponentBizKey;

    @ApiModelProperty("父组件key")
    private String parentComponentBizKey;

    @ApiModelProperty("父组件顺序")
    private Integer parentComponentOrder;

    @ApiModelProperty("父组件类型")
    private String parentComponentType;
}
