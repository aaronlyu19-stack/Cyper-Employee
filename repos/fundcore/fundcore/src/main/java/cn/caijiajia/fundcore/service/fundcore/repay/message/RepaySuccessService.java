package cn.caijiajia.fundcore.service.fundcore.repay.message;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.fundcore.service.fundcore.repay.message.defaults.DefaultRepaySuccessService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 还款成功处理类
 *
 * @Author wangjingyuan
 * @Date 2019-08-20 17:11
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepaySuccessService implements IRepaySuccessService {

    @Autowired
    private DefaultRepaySuccessService defaultService;
    @Autowired
    private List<AbstractRepaySuccessService> repaySuccessServices;

    /**
     * 查找对应的实现类型解析
     *
     * @param repaySuccessInfo
     */
    @Override
    public void handleRepaySuccessInfo(RepaySuccessInfo repaySuccessInfo) {
        BankEnum bank = repaySuccessInfo.getBank();
        AbstractRepaySuccessService service = ServiceSupportUtils.getAnalysisService(repaySuccessServices, bank, defaultService);
        service.handleRepaySuccessInfo(repaySuccessInfo);
    }
}
