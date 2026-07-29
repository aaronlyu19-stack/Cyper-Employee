package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.dxalbank;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.IntStream;

import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.ONLINE;
import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;
import static java.util.stream.Collectors.toList;

/**
 * Created by huangshimin on 2022-03-16.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.DXALBANK)
public class DxalBankRepayFileResolveService implements IRepayFileResolveService {

    @Autowired
    private TransLogMapper TransLogMapper;
    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        RepayRule repayRule = fundConfigService.getRepayRuleConfig(BankEnum.DXALBANK.name(), "DXALBANK_ZZX");
        String gracePeriodTime = repayRule.getGracePeriodTime();
        String[] split = gracePeriodTime.split(":");
        String yyyyMMdHHmmss = DateUtils.dateToString(execDt, DateStyle.YYYYMMDD) + split[0] + split[1] + "00";
        Date lastDay = DateUtils.stringToDate(yyyyMMdHHmmss, DateStyle.YYYYMMDDHHMMSS);
        List<TransLog> transLogs = queryLastUntilNow(lastDay);
        List<StagePlan> plans = new ArrayList<>();
        for (TransLog transLog : transLogs) {
            StagePlan stagePlan = new StagePlan();
            List<Integer> integerList = IntStream.range(transLog.getBeginStage(), transLog.getEndStage() + 1)
                    .boxed().collect(toList());
            stagePlan.setStageOrderNo(String.join(SPLIT_SYMBOL_2, transLog.getStageOrderNo(), JSONObject.toJSONString(integerList), transLog.getTransSerial()));
            stagePlan.setStageNo(Collections.min(integerList));
            plans.add(stagePlan);
        }
        return plans;
    }

    private List<TransLog> queryLastUntilNow(Date lastDay) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andCreatedAtGreaterThan(new DateTime(lastDay).plusDays(-1).toDate())
                .andCreatedAtLessThanOrEqualTo(lastDay)
                .andBankEqualTo(BankEnum.DXALBANK.name()).andSubTransTypeEqualTo(ONLINE.name());
        return TransLogMapper.selectByExample(transLogExample);
    }
}
