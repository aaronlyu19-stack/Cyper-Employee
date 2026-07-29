package cn.caijiajia.hbloandeal.repay.bo;

import cn.caijiajia.hbloandeal.repay.resp.PendingRepayCheckSubmitResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 我的待还页-还款校验返回
 *
 * @author hh～～
 * @date 2022/3/8 上午11:43
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5RepaySubmitCheckResultBo {

    private PendingRepayCheckSubmitResp pendingRepayCheckSubmitResp;

    private PendingRepayTrialBo pendingRepayTrialBo;

}
