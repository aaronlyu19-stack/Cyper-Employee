package cn.caijiajia.channelcore.components.service.loan;

import cn.caijiajia.channelcore.components.domain.loan.LoanSyncBO;
import cn.caijiajia.channelcore.components.integration.loan.LoanProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 账务对接外部接口 服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Slf4j
@Service
public class LoanIntegrationService {

    @Autowired
    private LoanProxy loanProxy;

    /**
     * 同步账务信息
     *
     * @param loanSyncBO 账务同步业务对象
     */
    public void syncLoan(LoanSyncBO loanSyncBO) {
        loanProxy.syncLoan(loanSyncBO);
    }
}
