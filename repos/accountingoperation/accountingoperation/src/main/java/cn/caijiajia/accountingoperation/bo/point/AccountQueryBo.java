package cn.caijiajia.accountingoperation.bo.point;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-10-09 5:56 下午
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountQueryBo {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("客户号")
    private String customerNo;

}
