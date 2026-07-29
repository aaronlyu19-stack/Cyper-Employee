package cn.caijiajia.fundcore.bo.fundcorebo;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.fundcore.bo.common.CreditRepayBo;
import cn.caijiajia.fundcore.bo.common.CreditRepayResult;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRepayBo {

    private String bank;
    private Date repayTime;
    private String uid;
    private String orderNo;
    private List<Integer> stageList;
    private String repayNo;
    private RepayTypeEnum repayTypeEnum;
    private String bizSeiral;
    private CreditRepayBo creditRepayBo;
    private List<IncomeNotify.NotifyPlan> notifyPlans;

    /**
     * 还款结果
     */
    private CreditRepayResult creditRepayResult;


}
