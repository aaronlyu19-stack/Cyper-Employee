package cn.caijiajia.feecalculator.domain.bo.context;

import cn.caijiajia.feecalculator.common.v2.bo.LightAssetTrialLoanInfo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanLightAssetDetail;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialLightAssetResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialLightAssetBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoanTrialLightAssetContext {


    /**
     * 轻资产计算上下文
     */
    private LoanTrialLightAssetBo loanTrialLightAssetBo;
    /**
     * 试算临时变量（非最终计划）
     */
    private List<TrialPlanLightAssetDetail> lightAssetDetailList;

    private LightAssetTrialLoanInfo normalTrial;

    private LightAssetTrialLoanInfo equityTrial;

    private LightAssetTrialLoanInfo amcTrial;
    /**
     * 最终试算结果
     */
    private LoanTrialLightAssetResp loanTrialLightAssetResp;

}
