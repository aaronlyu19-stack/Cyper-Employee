package cn.caijiajia.repayengine.service.repay.bill.creater;

import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.service.impl.repay.bill.bo.DbBatch;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitInput;
import cn.caijiajia.repayengine.domain.bo.repaytool.IPayTool;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2018/12/14
 */
public interface IBillCreatorTemplate {

    /**
     * repayApply设为pre_Lock状态，锁订单并更新数据库状态
     */
    void lockRepayApply(String repayApplyNo);

    /**
     * repayApply设为pre_Lock状态，锁订单并更新数据库状态
     */
    void lockRepayApply(RepayApply repayApply, List<String> stagePlanList);
}
