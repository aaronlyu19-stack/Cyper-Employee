package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.syxj;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 盛银还款文件
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SYXJ)
public class SyxjRepayFileResolveService implements IRepayFileResolveService {

    @Autowired
    private StagePlanMapper stagePlanMapper;

    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        execDt=new DateTime(execDt).withTimeAtStartOfDay().toDate();
        log.info("SyxjRepayFileResolveService execDt:{}",execDt);
        List<StagePlan> planList = new ArrayList<>();
        //实还计划
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
//                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                        new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> repayPlans = stagePlanMapper.selectByExample(stagePlanExample);
        List<StagePlan> filterRepayPlans = repayPlans.stream().filter(stagePlan -> {
            if (stagePlan.getHbPreStatus() != null && RepayCheckEnum.REPAY_ADVANCE.name().equals(stagePlan.getHbPreStatus())) {
                return false;
            } else {
                return true;
            }
        }).collect(toList());
        planList.addAll(filterRepayPlans);
        //还款日未还计划
        StagePlanExample unRepayStagePlanExample = new StagePlanExample();
        unRepayStagePlanExample.createCriteria()
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andRepayDateEqualTo(execDt)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> unRepayPlans = stagePlanMapper.selectByExample(unRepayStagePlanExample);
        planList.addAll(unRepayPlans);
        //提前还且到期分期计划
        StagePlanExample adRepayStagePlanExample = new StagePlanExample();
        adRepayStagePlanExample.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andHbPreStatusEqualTo(RepayCheckEnum.REPAY_ADVANCE.name())
                .andRepayDateEqualTo(execDt)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> adRepayPlans = stagePlanMapper.selectByExample(adRepayStagePlanExample);
        planList.addAll(adRepayPlans);
        log.info("syxj 还款明细文件分期明细：{}", JSONObject.toJSONString(planList));
        return planList;
    }
}
