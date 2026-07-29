package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.focusloanxd;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IFundStandardIncomeNotifyPersonalizedService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 小贷income都算是线下还款
 *
 * @author 黄士民
 * @date 2024/11/14 14:40
 */
@Service
@SupportBank(value = BankEnum.FOCUS_LOAN_XD)
public class FocusLoanXdIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {

    @Autowired
    private TransLogService transLogService;

    /**
     * 如果已经存在正在推送中的退货，这笔入账不用处理了
     *
     * @param incomeNotify
     * @param stagePlans
     * @param checkItems
     * @return
     */
    @Override
    public boolean isPersonalizedHold(IncomeNotify incomeNotify, List<StagePlan> stagePlans, List<String> checkItems) {
        List<TransLog> transLogs = transLogService.selectTransLogListByOrderNoAndTransType(incomeNotify.getStageOrderNo(), TransType.REFUND.name());
        return transLogs.stream().anyMatch(log -> StatusEnum.UNKNOWN.name().equals(log.getResult()));
    }

    /**
     * 修改income的扩展字段为线下
     *
     * @param context
     * @param oriReq
     */
    @Override
    public void beforeHbIncomeProcess(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        String ext = oriReq.getExt();
        JSONObject extJson = JSONObject.parseObject(ext);
        extJson.put("online", false);
        oriReq.setExt(extJson.toJSONString());
    }
}
