package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.bobank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * @Author huangshimin
 * @Date 2019-08-28 14:23
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.BOBANK)
public class BobankRepayFileResolveService implements IRepayFileResolveService {

    @Resource
    private TransLogMapper transLogMapper;

    @Autowired
    private StagePlanMapper stagePlanMapper;

    @Autowired
    private Configs configs;

    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        List<StagePlan> stagePlans = getOverdueRepayStagePlans(execDt, BankEnum.BOBANK);

        if (!CollectionUtils.isEmpty(stagePlans)) {
            stagePlans.removeIf(stagePlan -> isEarlySettlement(stagePlan.getStageOrderNo(), stagePlan.getStageNo()));
        }

        log.info("bobank获取的正常还款分期数据为:{}", JSON.toJSONString(stagePlans));
        return stagePlans;
    }

    /**
     * 获取正常还、宽限期内还款分期信息
     * 1.repayDt属于[execDt-宽限期, execDt]
     * 2.hb_status == PAY_OFF
     * 3.fund_status == LENDING
     *
     * @param execDt
     * @return
     */
    public List<StagePlan> getOverdueRepayStagePlans(Date execDt, BankEnum bank) {
        //todo bobank-repay-bugfix-1
        Integer compensateDays = configs.getFundcoreRepayGracePeriod().get(bank.toString());
        Date startDate = new DateTime(execDt).withTimeAtStartOfDay().minusDays(compensateDays).toDate();
        Date endDate = new DateTime(execDt).withTimeAtStartOfDay().toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andHbRepaidTimeLessThan(new DateTime(execDt).withTimeAtStartOfDay().plusDays(1).toDate())
                .andRepayDateBetween(startDate, endDate)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);

        return stagePlans;
    }

    /**
     * 查询是否是提前结清的订单
     * @param stageOrderNo
     * @return
     */
    private boolean isEarlySettlement(String stageOrderNo,int stageNo) {
        TransLogExample example = new TransLogExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andTransTypeEqualTo(TransType.REPAY.name());
        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(transLogs)) {
            return false;
        }
        return transLogs.stream().anyMatch(x -> x.getBeginStage() <= stageNo && x.getEndStage() >= stageNo);
    }
}
