package cn.caijiajia.hbloandeal.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款提交请求参数")
public class RepaySubmitReq {
    @ApiModelProperty("seqNo")
    String seqNo;
    @ApiModelProperty("动码")
    String vcode;
    @ApiModelProperty("资方")
    String bank;
    @ApiModelProperty("资方ID")
    String assetId;
    @ApiModelProperty("分期号集合")
    List<String> stagePlanNoList;
    @ApiModelProperty("储蓄卡ID")
    String debitCardId;
}
