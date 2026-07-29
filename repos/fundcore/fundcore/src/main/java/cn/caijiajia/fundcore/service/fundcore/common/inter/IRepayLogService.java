package cn.caijiajia.fundcore.service.fundcore.common.inter;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;

/**
 * Created by zhanghao on 2019/7/30.
 */
public interface IRepayLogService {

    void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo);

    String getBank();
}
