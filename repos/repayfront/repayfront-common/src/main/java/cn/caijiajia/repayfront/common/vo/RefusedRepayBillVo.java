package cn.caijiajia.repayfront.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 拒绝还款账期描述
 * @author: wuqingwu
 * @create: 2023/09/05 10:48
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "拒绝还款账期描述")
public class RefusedRepayBillVo {

    @ApiModelProperty(name = "账期号")
    private String billNo;

    @ApiModelProperty(name = "资金方")
    private String assetId;

    @ApiModelProperty(name = "所属资方")
    private String bank;

    @ApiModelProperty(name = "置灰code")
    private int code;

    @ApiModelProperty(name = "置灰信息")
    private String msg;

}
