package cn.caijiajia.repayfront.middleware.tradelog;

import cn.caijiajia.repayfront.util.RepayPropertyValidator;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLog;
import cn.caijiajia.tradecommon.tradelog.service.log.ITradeLogService;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2020/3/12
 */
@Service
public class RepayTradeLogService {

    @Autowired
    private ITradeLogService tradeLogService;

    @Autowired
    private RepayPropertyValidator validator;

    /**
     * 添加log
     */
    public void addLog(TradeLog tradeLog) {
        validator.validate(tradeLog);
        Args.notNull(tradeLog.getActionDesc(), "actionDesc");
        Args.notNull(tradeLog.getBefore(), "before");
        Args.notNull(tradeLog.getAfter(), "after");

        tradeLogService.addLog(tradeLog);
    }
}
