package cn.caijiajia.fundcore.service.fundcore.repay.income.njcb;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.dockingmigration.service.NjcbGrayChecker;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.FundStandardIncomeNotifyServiceImpl;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@SupportBank(value = BankEnum.NJCB)
public class NjcbIncomeNotifyService implements IncomeNotifyService {
    @Autowired
    private FundStandardIncomeNotifyServiceImpl fundStandardIncomeNotifyService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private NjcbGrayChecker njcbGrayChecker;

    @Override
    public void incomeNotify(IncomeNotify incomeNotify) {
        try {
            StageOrder stageOrderByStageOrderNo = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
            if (stageOrderByStageOrderNo == null) {
                log.warn("南京入账异常,无对应分期,{}", JSONObject.toJSONString(incomeNotify));
                return;
            }
            if (!njcbGrayChecker.checkGrayIncomeNotify()) {
                log.info("未开启迁移docking,不符合灰度规则");
                return;
            }
            log.info("开启迁移docking,符合灰度规则");

            List<Integer> stageNoList = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderByStageOrderNo.getStageOrderNo(), stageNoList);
            if (CollectionUtils.isEmpty(stagePlans) || stagePlans.size() != stageNoList.size()) {
                log.warn("南京入账异常,无对应分期,{}", JSONObject.toJSONString(incomeNotify));
                return;
            }
            fundStandardIncomeNotifyService.incomeNotify(incomeNotify);

        } catch (Exception e) {
            log.warn("南京入账异常,{}", JSONObject.toJSONString(incomeNotify), e);
        }
    }


}
