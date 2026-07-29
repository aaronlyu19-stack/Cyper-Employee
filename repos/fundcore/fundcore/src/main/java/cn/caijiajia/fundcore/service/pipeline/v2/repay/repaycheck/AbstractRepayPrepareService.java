package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;

/**
 * Created by huangshimin on 2019-11-20.
 */
public abstract class AbstractRepayPrepareService {

    public abstract ProcessResult repayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo);

}
