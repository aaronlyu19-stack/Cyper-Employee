package cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.PlanInfo;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 15:53
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxRepayPlanResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 241025877524806407L;
    /**
     * 结果
     * S 成功 F 失败 U:该申请号不存在
     */
    private String result;

    /**
     * 借据信息
     */
    private LoanInfoSync loanInfo;

    /**
     * 还款计划
     */
    private List<PlanInfo> planInfoList;
}
