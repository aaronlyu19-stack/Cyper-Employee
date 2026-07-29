package cn.caijiajia.hbloandeal.bo.preloan;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 预借款借款用途信息
 *
 * @author gyk
 * @date 2022/8/29 4:09 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanPurposeBo {

    @ApiModelProperty("公告")
    private String lendUseTypeNotice;

    @ApiModelProperty("标题")
    private String lendUseTypeKey;

}
