package cn.caijiajia.hbloandeal.bo.repay;

import cn.caijiajia.hbloandeal.common.bo.repay.PopInfo;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2020-03-07
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayAuditDetailBo {

    private List<String> manualAuditElementNos;

    private PopInfo popInfo;
}
