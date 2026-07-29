package cn.caijiajia.accountingoperation.bo.tag;

import cn.caijiajia.accountingoperation.common.constants.tag.InterfaceTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagRequestTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TagBatchExtendBo {

    //资方批次号
    private String bankBatchNo;
    //资方回购总金额
    private int bankBuybackAmount;

    @ApiModelProperty("请求类型")
    private TagRequestTypeEnum tagRequestTypeEnum;
}
