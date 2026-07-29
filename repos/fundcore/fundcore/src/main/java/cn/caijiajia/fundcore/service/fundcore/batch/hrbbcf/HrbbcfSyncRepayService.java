package cn.caijiajia.fundcore.service.fundcore.batch.hrbbcf;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonSyncRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.hrbbcf.HrbbcfRepaySuccessMqService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Component
@SupportBank(BankEnum.HRBBCF)
public class HrbbcfSyncRepayService extends CommonSyncRepayService {

    @Autowired
    private HrbbcfRepaySuccessMqService hrbbcfRepaySuccessMqService;

    @Autowired
    protected StagePlanMapper stagePlanMapper;

    @Override
    public void handleTaskByOrderNo(String orderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (stageOrder != null) {
            handleTaskByStageOrder(stageOrder);
        }
    }

    @Override
    public Integer getCount(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andRepayDateEqualTo(date).andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanMapper.countByExample(stagePlanExample);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andRepayDateEqualTo(date).andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.toString())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanExample.setOrderByClause("id asc limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        stagePlans.stream().forEach(stagePlan -> handleTaskByOrderNo(stagePlan.getStageOrderNo()));
    }

    private void handleTaskByStageOrder(StageOrder stageOrder) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
        List<StagePlan> filterStagePlan = stagePlans.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())
                && StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getHbStatus())
                && !Objects.equals(stagePlan.getHbPreStatus(), RepayCheckEnum.PRINCIPAL_INTEREST_ADVANCE.name())
                && !Objects.equals(stagePlan.getHbPreStatus(), RepayCheckEnum.REPAY_ADVANCE.name())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(filterStagePlan)) {
            filterStagePlan.sort(Comparator.comparingInt(StagePlan::getStageNo));
            StagePlan firstPlan = filterStagePlan.get(0);
            final boolean settleUp = StageOrderStatus.PAY_OFF.name().equals(stageOrder.getHbStatus());
            if (settleUp) {
                hrbbcfRepaySuccessMqService.handleSettleAdvance(hrbbcfRepaySuccessMqService.buildRepaySuccessInfo(firstPlan), filterStagePlan, stageOrder);
            } else if (DateTimeComparator.getInstance().compare(firstPlan.getRepayDate(), DateTime.now().withTimeAtStartOfDay().toDate()) <= 0) {
                createAndRunRepayBizFlowTask(firstPlan, stageOrder);
            }
        }
    }

    public void createAndRunRepayBizFlowTask(StagePlan stagePlan, StageOrder stageOrder) {
        hrbbcfRepaySuccessMqService.handleSingleRepay(hrbbcfRepaySuccessMqService.buildRepaySuccessInfo(stagePlan), stagePlan, stageOrder);
    }
}
