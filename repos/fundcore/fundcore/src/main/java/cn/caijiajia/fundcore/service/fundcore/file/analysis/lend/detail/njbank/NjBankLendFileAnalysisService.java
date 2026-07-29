package cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.njbank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.lend.detail.AbstractLendDetailAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by huangshimin on 2022-07-01.
 */
@Service
@SupportBank(value = BankEnum.NJBANK, supportBanks = {BankEnum.NYFBCFC})
public class NjBankLendFileAnalysisService extends AbstractLendDetailAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;


    @Override
    public String analysis(String bank, String orderNo) {

        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);

        return new StringBuilder().append("D|")
                .append(order.getTransSerial()).append(ReconciliationConstant.PARTITION)
                .append(order.getLoanReceiptNo()).append(ReconciliationConstant.PARTITION)
                .append(DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD_HH_MM_SS)).append(ReconciliationConstant.PARTITION)
                .append(MoneyUtil.fen2Yuan(order.getAmount())).append(ReconciliationConstant.PARTITION)
                .append(order.getTotalStage()).append(ReconciliationConstant.PARTITION)
                .append(getCustName(order))
                .toString();
    }

    private String getCustName(StageOrder stageOrder) {
        UserApplyInfoResp user = this.obtainUserInfoService.getUserInfo(stageOrder.getUid());
        return user.getName();
    }
}
