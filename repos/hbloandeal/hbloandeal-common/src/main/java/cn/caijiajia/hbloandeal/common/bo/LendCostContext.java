package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("借款流程耗时上下文")
public class LendCostContext {

    @ApiModelProperty("业务主键")
    private String bizId;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("轻重类型")
    private String accountType;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("借款场景")
    private String lendScene;

}
