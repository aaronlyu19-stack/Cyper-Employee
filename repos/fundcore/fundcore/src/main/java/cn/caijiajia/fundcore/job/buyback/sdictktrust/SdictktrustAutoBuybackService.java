package cn.caijiajia.fundcore.job.buyback.sdictktrust;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonBuyBackService;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.ThreadLocalUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static cn.caijiajia.fundcore.constant.recon.MarginReconConstant.*;

@Service
@SupportBank(BankEnum.SDICTKTRUST)
public class SdictktrustAutoBuybackService extends CommonBuyBackService {

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Override
    public Integer getCount(Date date) {
        StagePlanExample stagePlanExample = getStagePlanExample(date);
        return stagePlanService.countByExample(stagePlanExample);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = getStagePlanExample(date);
        stagePlanExample.setOrderByClause("id asc limit 0," + limit);
        List<StagePlan> stagePlans = stagePlanService.selectByExample(stagePlanExample);
        if (CollectionUtils.isEmpty(stagePlans)) {
            return;
        }
        Map<String, List<StagePlan>> orderMap = stagePlans.stream().collect(Collectors.groupingBy(StagePlan::getStageOrderNo));
        Date now = new Date();
        for (Map.Entry<String, List<StagePlan>> entry : orderMap.entrySet()) {
            String stageOrderNo = entry.getKey();
            StagePlan minStagePlan = entry.getValue().stream().min(Comparator.comparing(StagePlan::getStageNo)).orElse(null);
            if (Objects.isNull(minStagePlan)) {
                continue;
            }
            StagePlan sp = new StagePlan();
            sp.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            sp.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
            sp.setFundRepaidTime(now);
            sp.setIsMargin(true);
            sp.setActualAmount(0);
            List<Integer> stageNoList = IntStream.rangeClosed(minStagePlan.getStageNo(), minStagePlan.getTotalStage())
                    .boxed().collect(Collectors.toList());
            StagePlanExample spe = new StagePlanExample();
            spe.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                    .andStageNoIn(stageNoList)
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanService.updateByExampleSelective(sp, spe);
            // 订单置为PAY_OFF，设置fundRepayTime
            StageOrder order = new StageOrder();
            order.setFundStatus(StageOrderStatus.PAY_OFF.name());
            order.setFundRepayTime(now);
            stageOrderService.updateByStageOrderNos(order, Collections.singletonList(stageOrderNo));
            // repay_plan相关打标
            markLabel(minStagePlan.getLoanReceiptNo(), stageNoList, now);
        }
    }

    private StagePlanExample getStagePlanExample(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        Integer buyBackDay = repayConfigs.getBuyBackPeriod().get(DbKeyThreadlocalStore.getBankThreadLocal());
        Date calculateRepayDate = new DateTime(date).minusDays(buyBackDay).withTimeAtStartOfDay().toDate();
        stagePlanExample.createCriteria()
                .andRepayDateLessThanOrEqualTo(calculateRepayDate)
                .andHbStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andAssetIdEqualTo(ThreadLocalUtils.getProperties());
        return stagePlanExample;
    }

    private void markLabel(String loanReceiptNo, List<Integer> stageNoList, Date now) {
        for (Integer stageNo : stageNoList) {
            JSONObject data = new JSONObject();
            data.put(LOAN_NO, loanReceiptNo);
            data.put(MARGIN_DATE, now);
            data.put(STAGE_NO, stageNo);
            data.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, 0);
            data.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, 0);
            data.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, 0);
            data.put(ClearingReconConstant.ACTUAL_REPAID_FEE, 0);
            clearingRepayReconAgentAdapter.handleMargin(data, ClearingRepayLabelEnum.BUYBACK);
        }
    }
}
