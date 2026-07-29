package cn.caijiajia.hbloandeal.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/7/10
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款校验请求参数")
public class RepayCheckReq {

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("分期计划号集合")
    private List<String> stagePlanNoList;

}
