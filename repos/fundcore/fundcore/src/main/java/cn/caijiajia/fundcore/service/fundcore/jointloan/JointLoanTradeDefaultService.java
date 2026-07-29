package cn.caijiajia.fundcore.service.fundcore.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import groovy.util.logging.Slf4j;
import org.springframework.stereotype.Service;


/**
 * 联合贷款交易服务类
 *
 * @author huchen
 * @date 2025/07/28
 */
@Service
@Slf4j
public class JointLoanTradeDefaultService implements IJointLoanTradePersonalService {

    /**
     * 联合贷放款后个性化流程
     */
    @Override
    public void doJointLoanLendAfter(ProcessContext processContext) {
    }

    /**
     * 联合贷还款成功后个性化流程
     */
    @Override
    public void doJointLoanRepaySuccessAfter(ProcessContext processContext) {

    }

    @Override
    public String getBank() {
        return "DEFAULT";
    }

}
