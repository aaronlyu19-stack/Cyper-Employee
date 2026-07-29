package cn.caijiajia.hbloandeal.service.repay.builder;

import cn.caijiajia.hbloandeal.common.resp.PendingRepayInfoResp;
import lombok.*;

/**
 * Created by Terry on 2019/11/8.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingRepayGroupInfo {
    private PendingRepayInfoResp.PendingRepayment thirtyDaysRepayInfo;
    private PendingRepayInfoResp.PendingRepayment totalRepayInfo;
}
