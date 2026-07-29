package cn.caijiajia.fundcore.service.fundcore.repay.repayentrance;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;

/**
 * 还款处理
 *
 * @author 胡彪
 * @date 2020-07-02
 */
public interface RepayEntranceHandle {
    ProcessResult handle(ProcessContext<RepayTransBo> processContext,RepayTransBo repayTransBo);
}
