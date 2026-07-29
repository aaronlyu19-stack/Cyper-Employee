package cn.caijiajia.fundcore.service.standard.repay.repaysync.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.standard.repay.repaysync.IRepaySynService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;

/**
 * fbhybank还款通知接口实现
 *
 * @author huchen
 * @date 2025/11/10
 */
@Service
@Slf4j
public class FBHYBANKRepaySynServiceImpl implements IRepaySynService {

    @Override
    public Optional<ProcessResult> preCheck(RepayTransBo repayTransBo) {
        // 富邦联合贷跳过该节点
        if (repayTransBo.getJointLoan()) {
            return Optional.of(createSuccessProcessResult());
        }
        return Optional.empty();
    }

    @Override
    public String getBank() {
        return BankEnum.FBHYBANK.name();
    }

}
