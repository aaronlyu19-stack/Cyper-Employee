package cn.caijiajia.accountingoperation.common.resp.offlinerepay;


import cn.caijiajia.accountingoperation.common.bo.ChargeUpRecordRepayInfo;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class GetPlanIncomeInfoResp {
    /**
     * 挂帐记录维度，挂帐记录的还款信息
     */
    List<ChargeUpRecordRepayInfo> chargeUpRecordRepayInfos;
}
