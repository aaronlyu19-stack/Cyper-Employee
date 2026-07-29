package cn.caijiajia.accountingoperation.common.resp.point;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-10-10 10:17 上午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountQueryDetailResp {

    @ApiModelProperty("积分池")
    private String pointPoolName;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("当前剩余积分")
    private Integer point;

    @ApiModelProperty("当前可用积分")
    private Integer currentPoint;

    @ApiModelProperty("当前锁定积分")
    private Integer lockedPoint;

    @ApiModelProperty("失效日期")
    private Date expiredTime;

}
