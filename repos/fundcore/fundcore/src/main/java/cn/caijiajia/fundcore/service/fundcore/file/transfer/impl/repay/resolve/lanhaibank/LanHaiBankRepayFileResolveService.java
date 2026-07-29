package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.lanhaibank;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author wuhw
 * @Date 2022-05-04 14:23
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.LANHAIBANK)
public class LanHaiBankRepayFileResolveService implements IRepayFileResolveService {

    @Autowired
    private StagePlanMapper stagePlanMapper;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private TransLogService transLogService;


    public static final String LANHAIBANK_ASSET_ID = "LANHAIBANK_ZSPH";


    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        List<StagePlan> stagePlans = getRepayStagePlans(execDt, BankEnum.LANHAIBANK);

        log.info("lanhaibank获取的正常还款分期数据为:{}", JSON.toJSONString(stagePlans));
        return stagePlans;
    }

    @Override
    public List<StagePlan> getEarlyRepayPlans(Date execDt) {
        Date startDate = new DateTime(execDt).withTimeAtStartOfDay().toDate();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andHbRepaidTimeBetween(startDate, new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        List<StagePlan> filterstagePlans = stagePlans.stream().filter(e ->
                !transLogService.getRepayTransLogsByStageOrderAndStatusAndBeginStage(e.getStageOrderNo(), e.getStageNo()).isEmpty()
                        && e.getIsMargin() == null
        ).collect(Collectors.toList());
        log.info("lanhaibank获取的提前还款分期数据为:{}", JSON.toJSONString(stagePlans));
        return filterstagePlans;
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
    public List<StagePlan> getRepayStagePlans(Date execDt, BankEnum bank) {
        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(bank.name(), LANHAIBANK_ASSET_ID);
        Integer incomePushDeadlineIntervalDays = fundConfigFundRepayRule.getFundIncomePushRuleModule().getIncomePushDeadlineIntervalDays();
        Date startDate = new DateTime(execDt).withTimeAtStartOfDay().minusDays(incomePushDeadlineIntervalDays).toDate();
        Date endDate = new DateTime(execDt).withTimeAtStartOfDay().toDate();
        // 获取还款日在 D-1日 和 D-1-截止天数 区间的所有分期
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                        new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andRepayDateBetween(startDate, endDate)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        //提前还当期的期次
        stagePlans.addAll(getRepayAdvancePlans(execDt));

        // 针对 D-1-截止天数的还款日的分期，针对 hbrepaidtime 进行过滤，剔除时间在截止时间之后的分期
        String incomePushDeadlineTime = fundConfigFundRepayRule.getFundIncomePushRuleModule().getIncomePushDeadlineTime();
        return stagePlans.stream()
                .filter(v -> !fundConfigService.isMargin(v.getRepayDate(), incomePushDeadlineIntervalDays, v.getHbRepaidTime(), incomePushDeadlineTime))
                .collect(Collectors.toList());
    }

    private List<StagePlan> getRepayAdvancePlans(Date execDt) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andRepayDateBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                        new DateTime(execDt).plusDays(2).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andHbPreStatusEqualTo(RepayCheckEnum.REPAY_ADVANCE.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

//    /**
//     * 查询是否是提前结清的订单
//     * @param stageOrderNo
//     * @return
//     */
//    private boolean isEarlySettlement(String stageOrderNo,int stageNo) {
//        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
//        StagePlanExample stagePlanExample = new StagePlanExample();
//        stagePlanExample.createCriteria()
//                .andStageOrderNoEqualTo(stageOrderNo)
//                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
//        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
//        if (stageNo < stagePlans.size() && order.getHbStatus() == StageOrderStatus.PAY_OFF.toString()){
//            return true;
//        }
//        return false;
//    }
}
