package cn.caijiajia.accountingoperation.common.dto;

import cn.caijiajia.loan.common.resp.repay.ConfirmRepayPlanResp;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecoveryLimitSwitchDto {
    private ConfirmRepayPlanResp confirmRepayPlanResp;
    //true 代表用ao的额度归还 false 代表用loan的额度归还
    private Boolean ignoreLimit;

}
