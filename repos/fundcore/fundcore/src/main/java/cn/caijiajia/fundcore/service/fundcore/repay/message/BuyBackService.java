package cn.caijiajia.fundcore.service.fundcore.repay.message;

import cn.caijiajia.bankgateway.common.req.LabelOrderInfoReq;
import cn.caijiajia.fundcore.service.fundcore.repay.message.defaults.DefaultBuyBackHandleService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 回购文件执行
 * @Author: zhanghua
 * @CreateDate: 2020/6/4 10:47 上午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2020/6/4 10:47 上午
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
public class BuyBackService {

    @Autowired
    private DefaultBuyBackHandleService defaultService;

    @Autowired
    private List<AbstractBuyBackHandleService> buyBackHandleServices;

    /**
     * 查找对应的实现类型解析
     * @param bank
     * @param fileBucket
     * @param filePath
     */
    public void handleBuyBackInfo(String bank,String fileBucket,String filePath) {
        BankEnum bankEnum = BankEnum.valueOf(bank);
        AbstractBuyBackHandleService service = ServiceSupportUtils.getAnalysisService(buyBackHandleServices, bankEnum, defaultService);
        service.handleBuyBack(fileBucket,filePath);
    }

    /**
     * 走接口打标逻辑
     * @param labelOrderInfoReq
     */
    public void handleBuyBackByLabel(LabelOrderInfoReq labelOrderInfoReq) {
        BankEnum bankEnum = BankEnum.valueOf(labelOrderInfoReq.getBank());
        AbstractBuyBackHandleService analysisService = ServiceSupportUtils.getAnalysisService(buyBackHandleServices, bankEnum, defaultService);
        analysisService.buyBackByLabel(labelOrderInfoReq);
    }
}
