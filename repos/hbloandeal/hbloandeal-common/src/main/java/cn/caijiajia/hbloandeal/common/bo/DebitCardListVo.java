package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "卡列表")
public class DebitCardListVo {

    @ApiModelProperty("储蓄卡集合")
    private List<HbDebitCard> debitCardList;

    @ApiModelProperty("合约提示")
    private String contractHint;

    @ApiModelProperty("合约名称")
    private String contractName;

    @ApiModelProperty("机构名称")
    private String institutionName;

    @ApiModelProperty("添加储蓄卡提示")
    private String addDebitCardTip;

    @ApiModelProperty("资金方ID")
    private String assetId;

    @ApiModelProperty("资金方")
    private String bank;

}
