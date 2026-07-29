package cn.caijiajia.repayengine.domain.bo.dcp;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/10/19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialPlanListComponent {

    private Integer repayAmount;

    private BankEnum assetBank;

    private String assetId;
    private String fundTag;
    private String loanSubject;

    private List<PayToolItem> paymentTypeList;

    private List<StagePlanRepayComponent> stagePlanRepayComponentList;

}
