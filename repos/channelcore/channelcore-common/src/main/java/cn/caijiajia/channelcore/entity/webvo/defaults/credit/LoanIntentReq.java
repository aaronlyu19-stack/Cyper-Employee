package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("借款意愿")
public class LoanIntentReq {

    @ApiModelProperty("产品类型 WAGE(\"工薪\"),SELF_EMPLOYED(\"自雇\")")
    private String productType;

    @ApiModelProperty("产品专案 INCOME(\"收入专案\"),HOUSE(\"房产专案\"),INDUSTRY(\"行职业专案\"),YOUTH(\"优质年轻户专案\")")
    private String productCase;

    @ApiModelProperty("期望金额")
    private Integer expectedAmount;

    @ApiModelProperty("期望期数")
    private Integer expectedStage;

    @ApiModelProperty("还款方式")
    private String repayMethod;

    @ApiModelProperty("借款用途 RENT(\"租房\"),EDUCATION(\"教育\"),TRAVEL(\"旅游\"),WEDDING(\"婚庆\"),ORNAMENT(\"装修\"),MEDIC(\"医疗\"),CAR(\"汽车周边\"),ELECTRONIC(\"电子数码\")")
    private String loanIntention;

}
