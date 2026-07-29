package cn.caijiajia.fundcore.service.fundcore.batch.cycfc;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.FundStrandIncomeNotifyPushService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class CycfcRepayAdvanceService  extends LimitQueryService{
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private FundStrandIncomeNotifyPushService fundStrandIncomeNotifyPushService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Override
    public Integer getCount(Date date) {
        return stagePlanMapper.countByExample(createStagePlanExample(date));
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        stagePlanExample.setOrderByClause("id limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        stagePlans.forEach(this::incomeNotify);
    }

    @Override
    public Integer limit() {
        return 500;
    }

    public void execute(Date date) {
        execute0(date);
    }

    private StagePlanExample createStagePlanExample(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateEqualTo(date)
                .andHbRepaidTimeLessThan(date)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andHbPreStatusEqualTo(RepayCheckEnum.REPAY_ADVANCE.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    private void incomeNotify(StagePlan stagePlan) {
        List<RepayDetailLog> repayDetailLogList = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(stagePlan.getStageOrderNo(), stagePlan.getStageNo());
        if (CollectionUtils.isNotEmpty(repayDetailLogList)) {
            IncomeNotify incomeNotify = buildIncomeNotify(stagePlan, repayDetailLogList);
            log.info("长银提前还款推送incomeNotify:{}", JSONObject.toJSONString(incomeNotify));
            if (incomeNotify != null) {
                fundStrandIncomeNotifyPushService.pushIncomeNotify(incomeNotify, false);
            }
        }
    }

    private IncomeNotify buildIncomeNotify(StagePlan stagePlan, List<RepayDetailLog> repayDetailLogList) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        return IncomeNotify.builder()
                .bizSerial(UUID.randomUUID().toString())
                .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                .type(TransType.REPAY.toString())
                .stageOrderNo(stagePlan.getStageOrderNo())
                .deductChannel(DbKeyThreadlocalStore.getBankThreadLocal())
                .uid(stageOrder.getUid())
                .cardNo(stageOrder.getLendCardNo())
                .bankAmount(getAmount(repayDetailLogList))
                .repaymentDate(new Date())
                .notifyPlans(buildNotifyPlans(stagePlan, repayDetailLogList))
                .ext(buildExt())
                .build();
    }

    private String buildExt() {
        JSONObject ext = new JSONObject();
        ext.put("online", "false");
        ext.put("multiShare", "false");
        return ext.toJSONString();
    }

    private List<IncomeNotify.NotifyPlan> buildNotifyPlans(StagePlan stagePlan, List<RepayDetailLog> repayDetailLogList) {
        List<IncomeNotify.NotifyPlan> notifyPlans = new ArrayList<>();
        notifyPlans.add(IncomeNotify.NotifyPlan.builder()
                .stageOrderNo(stagePlan.getStageOrderNo())
                .stageNo(stagePlan.getStageNo())
                .totalAmount(getAmount(repayDetailLogList))
                .realRepayAmount(getRelAmount(repayDetailLogList))
                .principle(getPrinciple(repayDetailLogList))
                .interest(getFee(repayDetailLogList))//罚息
                .fee(getInterest(repayDetailLogList))//利息
                .warrantyFee(getWarrantyFee(repayDetailLogList))
                .merchantFee(getMerchantFee(repayDetailLogList))
                .prepaymentFee(getPrepaymentFee(repayDetailLogList))
                .repayDate(new Date())
                .status(StagePlanStatusEnum.PAY_OFF.name())
                .leftAmount(0)
                .build());
        return notifyPlans;
    }

    private Integer getFee(List<RepayDetailLog> repayDetailLogList) {
        return repayDetailLogList.stream().mapToInt(RepayDetailLog::getFee).sum();
    }

    private Integer getPrepaymentFee(List<RepayDetailLog> repayDetailLogList) {
        return repayDetailLogList.stream().mapToInt(RepayDetailLog::getPrepaymentFee).sum();
    }

    private Integer getMerchantFee(List<RepayDetailLog> repayDetailLogList) {
        return repayDetailLogList.stream().mapToInt(RepayDetailLog::getMerchantFee).sum();
    }

    private Integer getWarrantyFee(List<RepayDetailLog> repayDetailLogList) {
        return repayDetailLogList.stream().mapToInt(RepayDetailLog::getWarrantyFee).sum();
    }

    private Integer getInterest(List<RepayDetailLog> repayDetailLogList) {
        return repayDetailLogList.stream().mapToInt(RepayDetailLog::getInterest).sum();
    }

    private Integer getPrinciple(List<RepayDetailLog> repayDetailLogList) {
        return repayDetailLogList.stream().mapToInt(RepayDetailLog::getPrinciple).sum();
    }

    private Integer getAmount(List<RepayDetailLog> repayDetailLogList) {
        return repayDetailLogList.stream().mapToInt(RepayDetailLog::getRepayAmount).sum();
    }

    private Integer getRelAmount(List<RepayDetailLog> repayDetailLogList) {
        return repayDetailLogList.stream().mapToInt(RepayDetailLog::getRealRepayAmount).sum();
    }

}
