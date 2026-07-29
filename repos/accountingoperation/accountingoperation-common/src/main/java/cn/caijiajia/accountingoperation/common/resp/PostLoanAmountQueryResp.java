package cn.caijiajia.accountingoperation.common.resp;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostLoanAmountQueryResp {

    @ApiModelProperty("转账时间")
    private Date transDateTime;
    @ApiModelProperty("转账总金额")
    private Integer transTotalAmount;
    @ApiModelProperty("入账中金额")
    private Integer inAccountAmount;

    Map<String, Integer> apiAssetAmountMap;

    Map<String, Integer> otherAmountMap;

}
