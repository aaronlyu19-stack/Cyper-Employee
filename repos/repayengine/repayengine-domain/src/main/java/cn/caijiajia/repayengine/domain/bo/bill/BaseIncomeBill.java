package cn.caijiajia.repayengine.domain.bo.bill;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 入账单
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaseIncomeBill {

    private String repayApplyNo;
    private String deductBillNo;
}
