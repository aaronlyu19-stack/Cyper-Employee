package cn.caijiajia.fundcore.service.fundcore.batch.xwyh;

import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.service.fundcore.common.PostLoanStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
public class XwyhObtainPostLoanDataService {

    @Autowired
    private XwyhHandleRepayStage xwyhHandleRepayStage;

    @Autowired
    private XwyhHandleOverRepayStage xwyhHandleOverRepayStage;

    @Autowired
    private XwyhHandleOverStage xwyhHandleOverStage;

    @Autowired
    private PostLoanStatusService postLoanStatusService;

    public void execute(Date date) {
        try {
            // 获取昨天同步给新网的分期的贷后数据
            xwyhHandleRepayStage.execute(date);
            // 获取处于逾期状态的分期的贷后数据
            xwyhHandleOverStage.execute(date);
            // 获取代偿后还款的分期的贷后数据
            xwyhHandleOverRepayStage.execute(date);
        } catch (Exception e) {
            log.warn("新网银行获取贷后数据异常", e);
            throw CommonExceptionFactory.jobExecuteException;
        }
    }
}
