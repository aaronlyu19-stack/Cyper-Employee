package cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.resp;

import cn.caijiajia.repayfront.constants.TradeStatus;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
public class MgrAuditPolicyPostResp {

    private TradeStatus status;

    private String developMsg;
}
