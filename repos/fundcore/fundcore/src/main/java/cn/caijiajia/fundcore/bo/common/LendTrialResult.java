package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.resp.StageOrderTrialResp;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author wangjingyuan
 * @Date 2019-07-21 10:07
 * @Version 1.0
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendTrialResult implements IBaseResult {

    /**
     * 状态
     */
    private StatusEnum status;


    /**
     * 返回码
     */
    private String retCode;


    /**
     * 返回描述
     */
    private String retMsg;


    /**
     * 还款计划
     */
    private List<StageOrderTrialResp.StagePlan> stagePlans;

    /**
     * 费率表还款方式
     */
    private Integer repayType;

    /**
     * 费率ID
     */
    private Integer feeId;

    /**
     * 年化利率
     */
    private String ratioYear;

    /**
     * 借款试算号
     */
    private String loanTrialNo;

    /**
     * 借款支持的地域
     */
    private List<String> supplyAddressList;

    /**
     * 放款试算应还本金总金额
     */
    private Integer lendTrialTotalPrincipal;

    /**
     * 联合贷使用
     * 子借据信息，子借据试算总金额
     */
    private List<SubLoanReceiptBo> subLoanReceiptBoList;

    /**
     * 权益试算信息
     */
    private FundEquityTrialInfo fundEquityTrialInfo;

    /**
     * 权益id
     */
    private String benefitId;

    /**
     * AMC模式的试算信息
     */
    private FundAmcTrialInfo fundAmcTrialInfo;

    /**
     * 资金模式
     */
    private String loanFundMode;
}
