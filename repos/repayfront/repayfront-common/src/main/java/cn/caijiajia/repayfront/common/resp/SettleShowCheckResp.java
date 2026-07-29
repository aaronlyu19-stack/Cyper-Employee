package cn.caijiajia.repayfront.common.resp;

import cn.caijiajia.repayfront.common.enums.EarlySettlePageType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/09/19 11:50
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "结清展示校验响应")
public class SettleShowCheckResp {

    @ApiModelProperty("是否展示提前结清违约金")
    private Boolean showEarlySettleFee;

    @ApiModelProperty("提前结清挽留页展示类型")
    private EarlySettlePageType earlySettlePageType;


}
