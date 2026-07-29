package cn.caijiajia.feecalculator.common.v2.resp.rtngoods;

import cn.caijiajia.feecalculator.common.v2.bo.StagePlanChangedAmountComp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2020/5/9 14:54
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("退货试算响应")
public class RtnGoodsTrailResp {

    @ApiModelProperty("变化的分期成分明细")
    @NotEmpty
    private List<StagePlanChangedAmountComp> changedAmountComps;

    /**
     * 借据是否全部退货
     * 举例借据分三次退货,第一次和第2次试算返回的为false,第三次试算为true
     * 只表示【借据是否全部退货】，由于满减券等场景存在，借据全部退货【不代表用户整笔交易已全部退货】
     */
    @NotNull
    @ApiModelProperty("是否已全部退货")
    private Boolean allReturn;

    @ApiModelProperty("借据退货总金额")
    private Integer loanRtnGoodsAmt;

    @ApiModelProperty("借据退货本金")
    private Integer loanRtnGoodsPrincipal;
    @ApiModelProperty("营销退货金额")
    private Integer marketRtnGoodsAmt;

    /**
     * 本次需要退款溢缴的金额
     * @return
     */
    public Integer totalRefundPrincipal(){
        if(changedAmountComps==null || changedAmountComps.isEmpty()){
            return 0;
        }

       return changedAmountComps.stream()
               .filter(changedAmountComp->changedAmountComp.getRefundAmount()!=null)
               .mapToInt(StagePlanChangedAmountComp::getRefundAmount)
               .sum();
    }
}
