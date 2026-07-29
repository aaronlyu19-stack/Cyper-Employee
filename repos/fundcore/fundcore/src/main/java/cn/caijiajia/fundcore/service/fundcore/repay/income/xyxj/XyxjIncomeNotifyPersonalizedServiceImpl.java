package cn.caijiajia.fundcore.service.fundcore.repay.income.xyxj;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyCommonMethodsService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IFundStandardIncomeNotifyPersonalizedService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 兴业消金入账通知个性化处理
 *
 * @author liuchenglong
 * @date 2022/04/25/15:14
 */
@Service
//@SupportBank(value = BankEnum.XYXJ)
public class XyxjIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {

    @Autowired
    private IncomeNotifyCommonMethodsService commonMethodsService;

    @Autowired
    private StageOrderService stageOrderService;

    private static final List<String> XYXJ_ZHX_FDB = Lists.newArrayList("XYXJ_ZHX_FDB24","XYXJ_ZHX_FDB36","XYXJ_YLC_24","XYXJ_YLC_36");

    @Override
    public boolean isPersonalizedHold(IncomeNotify incomeNotify, List<StagePlan> stagePlans, List<String> checkItems) {
        // 兴业消金线下还款，除了提前结清，全部hold不推资方

        StageOrder order = stageOrderService.getStageOrderByStageOrderNoThrowError(incomeNotify.getStageOrderNo());
        boolean isAdvanceSettle = StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus())
                && DateUtils.compareDate(incomeNotify.getRepaymentDate(), stagePlans.get(0).getRepayDate()) < 0;

        // 如果是提前结清，不需要hold帐
        if (isAdvanceSettle) {
            return false;
        }

        boolean isOnlineByChannel = !commonMethodsService.isOnlineByChannel(incomeNotify);

        // 这个资金包是本息结清推送资方
        if (XYXJ_ZHX_FDB.contains(order.getAssetId())) {
            isOnlineByChannel = stagePlans.size() == 1 && isOnlineByChannel;
        }

        return isOnlineByChannel;
    }
}
