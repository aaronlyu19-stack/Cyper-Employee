package cn.caijiajia.fundcore.service.standard.benefit.assembler;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.repay.BatchDeductAmountItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;

import java.util.List;

/**
 *  @desc  ：批扣 扣款信息组装器
 *  @auth  ：majc 
 *  @date  ：2023/5/10
 **/
public interface BenefitPlanAmountItemAssembler {

    RepayApplySubmitReq buildSubmitReq(String bizSerial, StageOrder stageOrder, NotifyResultBo result);

    /**
     * 组装 资方的 应还 和实还
     * @param repayResult
     */
    List<BatchDeductAmountItemBo> assembleAmountItem(StageOrder stageOrder, RepayResult repayResult);


    /**
     * 判断 符合的组装器
     *
     * @param bank
     * @return
     */
    boolean support(String bank);

}
