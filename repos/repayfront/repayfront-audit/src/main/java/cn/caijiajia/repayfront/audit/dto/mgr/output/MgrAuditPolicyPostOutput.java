package cn.caijiajia.repayfront.audit.dto.mgr.output;

import cn.caijiajia.repayfront.constants.TradeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MgrAuditPolicyPostOutput {

    private TradeStatus status;

    private String developMsg;
}
