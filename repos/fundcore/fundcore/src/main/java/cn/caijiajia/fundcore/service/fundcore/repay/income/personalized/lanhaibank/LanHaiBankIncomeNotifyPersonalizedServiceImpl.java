package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.lanhaibank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.FundStrandIncomeNotifyPushService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IFundStandardIncomeNotifyPersonalizedService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeChecker;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 蓝海银行个性化处理
 *
 * @author wuhw
 * @date 2022/05/05/15:24
 */
@Service
@SupportBank(BankEnum.LANHAIBANK)
public class LanHaiBankIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {

    @Autowired
    private FundStrandIncomeNotifyPushService fundStrandIncomeNotifyPushService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StandIncomeChecker standIncomeChecker;

    @Override
    public boolean isPersonalizedHold(IncomeNotify incomeNotify, List<StagePlan> stagePlans, List<String> checkItems) {
        if (standIncomeChecker.support(incomeNotify)) {
            return false;
        }
        //是否提前结清
        Boolean settle = Boolean.FALSE;
        if (incomeNotify.getExt() != null) {
            JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
            settle = (jsonObject.getBoolean("settle") != null && jsonObject.getBoolean("settle")) ? Boolean.TRUE : Boolean.FALSE;
        }
        if (settle){
            //是否逾期
            return stagePlans.stream().anyMatch(this::isOverdue);
        }
        return false;
    }

    private boolean isOverdue(StagePlan stagePlan) {
        Date hbRepaidTime = stagePlan.getHbRepaidTime();
        return DateTimeComparator.getInstance().compare(hbRepaidTime, stagePlan.getRepayDate()) >= 0;
    }

    @Override
    public TransLog getFileRepayTransLog(IncomeNotify incomeNotify, StageOrder order) {
        if (standIncomeChecker.support(incomeNotify)) {
            return null;
        }
        //是否提前结清
        Boolean settle = Boolean.FALSE;
        if (incomeNotify.getExt() != null) {
            JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
            settle = (jsonObject.getBoolean("settle") != null && jsonObject.getBoolean("settle")) ? Boolean.TRUE : Boolean.FALSE;
        }
        if (settle){
            List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), stageNos);
            boolean settleAdvance = stagePlanService.settleAdvance(stagePlans,incomeNotify.getBank());
            if (settleAdvance){
                return null;
            }
        }
        return fundStrandIncomeNotifyPushService.buildTransLog(incomeNotify, order, false, TransResultStatus.SUCCESS.name());
    }
}
