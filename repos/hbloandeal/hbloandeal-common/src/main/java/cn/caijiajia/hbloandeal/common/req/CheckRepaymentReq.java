package cn.caijiajia.hbloandeal.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/3/4
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "H5还款校验请求参数")
public class CheckRepaymentReq {
    @ApiModelProperty("分期计划号集合")
    List<String> stagePlanNoList;
}
