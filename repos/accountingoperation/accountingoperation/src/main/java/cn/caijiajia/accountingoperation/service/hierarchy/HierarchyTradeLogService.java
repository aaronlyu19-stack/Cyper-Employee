package cn.caijiajia.accountingoperation.service.hierarchy;


import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLog;
import cn.caijiajia.tradecommon.tradelog.service.log.ITradeLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-10-23
 * Time: 4:53 下午
 *
 * @author liuxinkai
 */
@Service
public class HierarchyTradeLogService {

    @Autowired
    private ITradeLogService tradeLogService;

    /**
     * 添加log
     */
    public void addLog(TradeLog tradeLog) {
        tradeLogService.addLog(tradeLog);
    }
}

