package cn.caijiajia.fundcore.service.pipeline.lend.prepare;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.CheckStatus;

/**
 * @author MJC
 * @create 2022/6/16
 * @desc 放款检查
 **/
public interface ILendChecker {

    CheckStatus check(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo);

    boolean ifSupport(LendTransBo lendTransBo);

}
