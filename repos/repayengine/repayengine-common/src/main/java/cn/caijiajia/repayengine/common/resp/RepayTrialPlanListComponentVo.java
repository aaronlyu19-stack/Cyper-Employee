package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.Data;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/10/19
 */
@Data
public class RepayTrialPlanListComponentVo {

    private Integer repayAmount;

    private BankEnum assetBank;

    private String assetId;

    private List<RepayTrialResp.PaymentType> paymentTypeList;

    private List<StagePlanRepayComponent> stagePlanRepayComponentList;
}
