package cn.caijiajia.hbloandeal.lend.v2.confirmlend;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotBlank;

@Slf4j
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanRiskResultsReq {
    @ApiModelProperty("订单号")
    private String orderNo;

    @NotBlank(message = "借款生命周期不能为空")
    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("用户uid")
    private String uid;

}
