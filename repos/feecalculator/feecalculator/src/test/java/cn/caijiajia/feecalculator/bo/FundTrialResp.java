package cn.caijiajia.feecalculator.bo;

import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import lombok.Data;

import java.util.List;

@Data
public class FundTrialResp {
    private List<BankStagePlan> stagePlanList;
}
