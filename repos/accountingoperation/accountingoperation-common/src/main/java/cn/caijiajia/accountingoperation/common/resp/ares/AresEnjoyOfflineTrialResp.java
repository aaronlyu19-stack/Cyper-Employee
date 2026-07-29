package cn.caijiajia.accountingoperation.common.resp.ares;

import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayTrialResp;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 还享花试算响应
 *
 * @author: wuqingwu
 * @create: 2025/09/23 11:47
 */
@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class AresEnjoyOfflineTrialResp extends BaseResp{

    private List<EnjoyOfflineRepayTrialResp> enjoyOfflineRepayTrialRespList;
}
