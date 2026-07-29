package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.accountingoperation.service.hierarchy.HierarchyTradeLogService;
import cn.caijiajia.accountingoperation.service.hierarchy.repository.HierarchyRepository;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLog;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-03
 * Time: 5:09 下午
 * @author liuxinkai
 */
@Component
public class HierarchyTradeLogUpdateUtil {

    @Autowired
    private HierarchyTradeLogService repayTradeLogService;

    public  void  addHierarchyTradeLog(String id,String before,String after,String action){
        TradeLog.TradeLogBuilder tradeLogBuilder = TradeLog.builder()
                .bizType(HierarchyRepository.BIZTYP)
                .bizNo(id)
                .action(action)
                .systemCode(HierarchyRepository.SYSTENCODE)
                .after(JSON.toJSONString(after))
                .before(before);
        repayTradeLogService.addLog(tradeLogBuilder.build());
    }
}
