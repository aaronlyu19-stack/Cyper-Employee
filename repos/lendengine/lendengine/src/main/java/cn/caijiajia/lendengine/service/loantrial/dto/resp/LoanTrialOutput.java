package cn.caijiajia.lendengine.service.loantrial.dto.resp;

import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author handian
 * @Date 2022/3/28 19:31
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanTrialOutput {

    private LoanTrialResp loanTrialResp;

    /**
     * 资金成本
     */
    private BigDecimal capitalIRR;

    /**
     * 使用此类代替
     */
    private BigDecimal irrByDay;

}
