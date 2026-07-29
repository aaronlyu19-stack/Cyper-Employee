package cn.caijiajia.channelcore.components.domain.repay;

import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.resp.RepayIncomeOrderVo;
import cn.caijiajia.channelcore.vo.DeductBillVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepayResultBo extends BaseInfoBo {

    private String bizSerial;

    private List<String> repayOrderNoList;

    /**
     * 还款结果-还款状态
     */
    private RepayOrderStatusEnum repayOrderStatusEnum;

    /**
     * 成功扣款金额
     */
    private Integer repaySuccessAmount;

    /**
     * 扣款流水号
     */
    private DeductBillVo deductBillInfo;

    /**
     * 还款结果-响应码
     */
    private String repayErrorCode;

    /**
     * 还款结果-响应信息
     */
    private String repayErrorMessage;

    /**
     * 还款入账明细
     */
    private List<RepayIncomeOrderVo> repayIncomeOrderList;

    /**
     * 是否联合贷
     */
    private Indicator jointLoan;

    /**
     * 放款方
     */
    private String assetBank;

    /**
     * 放款产品
     */
    private String assetId;

    public void refreshRepayResult(RepayOrderStatusEnum repayOrderStatusEnum, Integer successAmount, String repayErrorCode, String repayErrorMessage) {
        setRepayOrderStatusEnum(repayOrderStatusEnum);
        setRepaySuccessAmount(successAmount);
        setRepayErrorCode(repayErrorCode);
        setRepayErrorMessage(repayErrorMessage);
        setErrorMessage(repayErrorMessage);
    }
}
