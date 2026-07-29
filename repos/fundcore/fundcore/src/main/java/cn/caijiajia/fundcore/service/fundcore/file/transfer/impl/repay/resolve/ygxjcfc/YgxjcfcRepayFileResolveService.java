package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.ygxjcfc;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 这边优先按分期维度统计
 * <p>
 * Created by huangshimin on 2021-04-26.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.YGXJCFC)
public class YgxjcfcRepayFileResolveService implements IRepayFileResolveService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private Configs configs;

    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        List<StagePlan> stagePlanList = queryNormalRepayPlan(execDt);
//        List<StageOrder> stageOrderList = querySettleOrders(execDt);
        List<StagePlan> compensateRepayPlan = queryCompensateRepayPlan(execDt);

        // 保留不重复订单号
        Set<String> orderNos = new HashSet<>();
        // 最后统计的还款计划集合
        List<StagePlan> stagePlans = new ArrayList<>();

        // 查找出结清的首期
//        for (StageOrder order : stageOrderList) {
//            StagePlan stagePlan = queryRepayPlanByHbRepaidTime(execDt, order.getStageOrderNo());
//            stagePlans.add(stagePlan);
//            orderNos.add(order.getStageOrderNo());
//        }

        for (StagePlan normalPlan : stagePlanList) {
            if (orderNos.contains(normalPlan.getStageOrderNo())) continue;
            stagePlans.add(normalPlan);
            orderNos.add(normalPlan.getStageOrderNo());
        }

        Iterator<StagePlan> iterator = compensateRepayPlan.iterator();
        while (iterator.hasNext()) {
            StagePlan plan = iterator.next();
            String stageOrderNo = plan.getStageOrderNo();

            // 应还款日
            Date repayDate = plan.getRepayDate();
            // 用户实际还款时间
            Date hbRepaidTime = plan.getHbRepaidTime();
            // 代偿天数
            Integer compensateDay = configs.getFundcoreRepayGracePeriod().get(BankEnum.YGXJCFC.name());
            // 代偿最后一天
            Date lastCompensateDay = new DateTime(repayDate).plusDays(compensateDay).withTimeAtStartOfDay().toDate();

            // 如果用户还款时间在最后一天宽限期后，就不放在还款明细文件中
            if (orderNos.contains(stageOrderNo) || DateUtils.compareDate(hbRepaidTime, lastCompensateDay) > 0) {
                orderNos.add(stageOrderNo);
                continue;
            }

            stagePlans.add(plan);
            orderNos.add(stageOrderNo);
            iterator.remove();
        }

        return stagePlans;
    }

    /**
     * 因为阳光不支持提前推送，所有提前还当期的订单都到还款日推，也就是在还款日的第二天的文件中
     *
     * @param date
     * @return
     */
    private List<StagePlan> queryNormalRepayPlan(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name()).andRepayDateEqualTo(date)
                .andHbRepaidTimeLessThan(new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    /**
     * 查询宽限期内还款分期
     *
     * @return
     */
    private List<StagePlan> queryCompensateRepayPlan(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name()).andHbRepaidTimeBetween(new DateTime(date).withTimeAtStartOfDay().toDate(),
                new DateTime(date).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanMapper.selectByExample(stagePlanExample);
    }
}
