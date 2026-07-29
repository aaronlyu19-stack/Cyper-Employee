package cn.caijiajia.feecalculator.common.context;

import cn.caijiajia.feecalculator.common.constant.IncomeTypeEnum;
import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v2.bo.PreRepaymentTrialConfigs;
import cn.caijiajia.feecalculator.common.v2.req.repay.IncomeTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepaymentTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepaymentTrialRespV2;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @program feecalculator-parent
 * @description:
 * @author: moruihai
 * @create: 2020/05/15 18:03
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentTrialContext {
    List<RepayTrialOrderV2> repayTrialOrderV2s;

    private Map<String, PreRepaymentTrialConfigs> preRepaymentTrialConfigsMap;

    /**
     * 还款试算请求
     */
    private RepaymentTrialReqV2 repaymentTrialReqV2;


    private List<RepayTrialOrder> repayTrialOrders;

    private RepaymentTrialResp resp;

    private RepaymentTrialReq repaymentTrialReq;

    private RepaymentTrialRespV2 repaymentTrialRespV2;

    /**
     * 入账试算
     */
    private IncomeTrialReqV2 incomeTrialReqV2;

    private IncomeTrialReq incomeTrialReq;

    private IncomeTrialResp incomeTrialResp;

    private IncomeTrialRespV2 incomeTrialRespV2;

    @ApiModelProperty("试算计算方式")
    private IncomeTypeEnum incomeTypeEnum;

    /**
     * 是否是还款试算，入账试算时传false
     */
    private Boolean isRepayTrial;
}
