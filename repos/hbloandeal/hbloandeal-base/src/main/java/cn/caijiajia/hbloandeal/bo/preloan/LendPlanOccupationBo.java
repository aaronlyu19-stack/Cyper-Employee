package cn.caijiajia.hbloandeal.bo.preloan;

import cn.caijiajia.hbloandeal.bo.configs.UserOccupationBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 预借款职业信息信息
 *
 * @author gyk
 * @date 2022/8/29 4:09 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanOccupationBo {

    @ApiModelProperty("上海银行职业列表")
    private List<UserOccupationBo> userProfessionList;

    @ApiModelProperty("公告")
    private String userProfessionNotice;

    @ApiModelProperty("标题")
    private String userProfessionKey;
}
