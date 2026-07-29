package cn.caijiajia.hbloandeal.common.resp;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * @author gyk
 * @date 2021/05/25
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
@ApiModel(description = "还款校验返回参数")
public class PersonalCashLimitJumpUrlResp {

    @ApiModelProperty("跳转链接")
    private String jumpUrl;
}
