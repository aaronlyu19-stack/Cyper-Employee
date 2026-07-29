package cn.caijiajia.feecalculator.service.rtngoodstrial;

import cn.caijiajia.feecalculator.common.v2.bo.StagePlanChangedAmountComp;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2020/5/10 10:50
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RtnGoodsTrialOutput {
    /**
     * 借据是否全部退货
     * 举例借据分三次退货,第一次和第2次试算返回的为false,第三次试算为true
     * 只表示【借据是否全部退货】，由于满减券等场景存在，借据全部退货【不代表用户整笔交易已全部退货】
     */
    private Boolean allReturn;

    private List<StagePlanChangedAmountComp> changedAmountComps = new ArrayList<>();

    @ApiModelProperty("借据退货金额")
    private Integer loanRtnGoodsAmt;
    @ApiModelProperty("借据退货本金")
    private Integer loanRtnGoodsPrincipal;
    @ApiModelProperty("营销退货金额")
    private Integer marketRtnGoodsAmt;

    public StagePlanChangedAmountComp getOrInitChangedAmountComp(Integer stageNo) {
        StagePlanChangedAmountComp comp = fetchByStageNo(stageNo);
        if (comp == null) {
            comp = StagePlanChangedAmountComp.init(stageNo);
            changedAmountComps.add(comp);
        }

        return comp;
    }

    public StagePlanChangedAmountComp fetchByStageNo(Integer stageNo) {
        if (changedAmountComps == null) {
            return null;
        }
        return changedAmountComps.stream().filter(comp -> comp.getStageNo().equals(stageNo)).findFirst().orElse(null);
    }

    public void removeUnchangedAmountComp() {
        if (changedAmountComps == null) {
            return;
        }

        Iterator<StagePlanChangedAmountComp> iterator = changedAmountComps.iterator();
        while (iterator.hasNext()) {
            StagePlanChangedAmountComp comp = iterator.next();
            if (!comp.isValid()) {
                iterator.remove();
            }
        }
    }

    public int getLoanRtnGoodsAmt() {
        return changedAmountComps.stream()
                .mapToInt(stagePlanChangedAmountComp -> stagePlanChangedAmountComp.getRtnGoodsAmountComp().totalAmount())
                .sum();
    }

}
