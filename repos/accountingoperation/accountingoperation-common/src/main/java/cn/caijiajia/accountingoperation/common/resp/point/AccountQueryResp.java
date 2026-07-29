package cn.caijiajia.accountingoperation.common.resp.point;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-10-10 10:12 上午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountQueryResp {

    @ApiModelProperty("账户余额")
    private Integer accountPoint;

    @ApiModelProperty("账户可用余额")
    private Integer accountCurrentPoint;

    @ApiModelProperty("账户锁定积分")
    private Integer accountLockedPoint;

    @ApiModelProperty("账户积分池")
    private List<AccountQueryDetailResp> list;

}
