package cn.caijiajia.hbloandeal.service.lend.trylend.procedure.lendstatuscheck.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.domain.CreditPipelineTaskExample;
import cn.caijiajia.hbloandeal.service.lend.trylend.procedure.lendstatuscheck.ILendStatusCheckService;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.loanproduct.common.constant.ErrorResponseConstants;
import cn.caijiajia.loanproduct.common.constant.PipelineName;
import cn.caijiajia.loanproduct.mapper.LoanproductCreditPipelineTaskMapper;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName InLendingLendStatusCheckService
 * @Author wangzhenbin
 * @Date 2019/6/12 3:27 PM
 * @Version 1.0
 **/
@Service
public class InLendingLendStatusCheckService implements ILendStatusCheckService {

    @Autowired
    private LoanproductCreditPipelineTaskMapper creditPipelineTaskMapper;

    @Override
    public void lendStatusCheck(String uid) {
        checkLendPipeline();
    }

    private void checkLendPipeline() {
        boolean hasPipeline = true;

        CreditPipelineTaskExample example = new CreditPipelineTaskExample();
        example.createCriteria().andUidEqualTo(ParameterThreadLocal.getUid())
                .andNameEqualTo(PipelineName.TT_NO_CREDIT_LEND_APPLY.toString())
                .andExecStatusNotEqualTo(PipelineExecStatus.DONE.toString());

        if (creditPipelineTaskMapper.selectByExample(example).size() == 0) {
            hasPipeline = false;
        }

        if (hasPipeline) {
            throw new CjjClientException(ErrorResponseConstants.LEND_AUDING_ERROR_CODE,
                    ErrorResponseConstants.LEND_AUDING_ERROR_MSG,
                    BlockedSenceConstants.LOAN_STEP_ONE_PROCESSING.toString());
        }
    }
}
