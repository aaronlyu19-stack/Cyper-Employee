package cn.caijiajia.repayfront.audit.dto.bpm.output;

import cn.caijiajia.repayfront.constants.TradeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/3/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BpmResultMsgOutput {

    private TradeStatus status;

    private String message;
}
