package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.yillion;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.AbstractPlanAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 亿联银行还款计划同步处理类
 *
 * @Author wangjingyuan
 * @Date 2020/5/27 6:48 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class YillionPlanAnalysisService extends AbstractPlanAnalysisService {

    @Autowired
    private StageService stageService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderMapper stageOrderMapper;

    /**
     * 解析还款计划文件
     *
     * @param lineStr 格式：
     *                0	ACCOUNT_DATE	账务日期	N	对账日期
     *                1	LOAN_NO	借据号	N	贷款借据号
     *                2	TERM_NO	期序	N	期次号，从1开始
     *                3	START_DATE	开始日期	N	该期起始日期
     *                4	END_DATE	到期日期	N	该期到期日期
     *                5	SETTLE_DATE	结清日期	Y	该期实际结清日期， 结清前为空
     *                6	TERM_STATUS	期供状态	N	"U|待还款 O|已逾期 S|已还款 C|已代偿"
     *                7	OVERDUE_DAY	逾期天数	Y	当逾期天数为90天时，当期转表外
     *                8	DESERVED_PRINCIPAL_AMOUNT	应还本金	N	本期应还本金
     *                9	PAID_PRINCIPAL_AMOUNT	已还本金	N	本期已还本金
     *                10	DESERVED_INTEREST_AMOUNT	应还利息	N	本期应还利息
     *                11	PAID_INTEREST_AMOUNT	已还利息	N	本期已还利息
     *                12	DESERVED_INTEREST_PENALTY_AMOUNT	应还罚息	N	本期应还罚息
     *                13	PAID_INTEREST_PENALTY_AMOUNT	已还罚息	N	本期已还罚息
     *                14	DERATE_INTEREST	减免利息	N	本期减免利息
     *                15	DERATE_INTEREST_PENALTY_AMOUNT	减免罚息	N	本期减免罚息
     * @return
     */
    @Override
    public PlanInfo convertToPlan(String lineStr) {
        try {
            List<String> list = Lists.newArrayList(Splitter.on("|").split(lineStr));
            StageOrderExample example = new StageOrderExample();
            example.createCriteria().andLoanReceiptNoEqualTo(list.get(1));
            // 根据借据号查询订单信息
            StageOrder stageOrder = stageOrderMapper.selectByExample(example).get(0);
            if (StageOrderService.isEmpty(stageOrder)) {
                throw new CjjServerException(1001, "查询不到订单号对应订单 订单=" + list.get(1));
            }
            // 还款计划信息
            return PlanInfo.builder()
                    // 订单号
                    .orderNo(stageOrder.getStageOrderNo())
                    // 借据号
                    .loanReceiptNo(stageOrder.getLoanReceiptNo())
                    // 期次
                    .stageNo(Integer.valueOf(list.get(2)))
                    // 本金
                    .principal(MoneyUtil.yuan2Fen(new BigDecimal(list.get(8))))
                    // 利息
                    .interest(MoneyUtil.yuan2Fen(new BigDecimal(list.get(10))))
                    // 罚息
                    .damageFee(Strings.isNullOrEmpty(list.get(12)) ? null : MoneyUtil.yuan2Fen(new BigDecimal(list.get(12))))
                    // 到期还款日
                    .repayDate(DateUtils.stringToDate(list.get(4), DateStyle.YYYYMMDD))
                    // 是否结清
                    .hasPayoff(false)
                    .assetId(stageOrder.getAssetId())
                    .build();
        } catch (Exception e) {
            throw new CjjServerException(1001, "解析亿联银行还款计划文件内容失败 内容=" + lineStr, e);
        }
    }

    @Override
    protected void updatePlan(List<PlanInfo> list, String orderNo) {
        list.forEach(plan -> {
            if (!plan.getHasPayoff()) {
                StagePlan stagePlan = new StagePlan();
                stagePlan.setDamageFee(plan.getDamageFee());

                StagePlanExample stagePlanExample = new StagePlanExample();
                stagePlanExample.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoEqualTo(plan.getStageNo());
                stagePlanService.updateStagePlanSelective(stagePlan, stagePlanExample);
            }
        });
    }

    @Override
    protected void insertPlan(List<PlanInfo> list, String orderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andFundEqualTo(BankEnum.YLYXBANK.name()).andStageOrderNoEqualTo(orderNo);
        List<StagePlan> stagePlanList = stagePlanService.selectByExample(stagePlanExample);
        if (CollectionUtils.isNotEmpty(stagePlanList)){
            updatePlan(list,orderNo);
            return;
        }
        List<StagePlan> collect = list.stream().map(plan -> {
            StagePlan repayPlan = new StagePlan();
            repayPlan.setStageNo(plan.getStageNo());
            repayPlan.setStageOrderNo(orderNo);
            repayPlan.setTotalStage(list.size());
            repayPlan.setRepayDate(plan.getRepayDate());
            repayPlan.setPrincipal(plan.getPrincipal());
            repayPlan.setInterest(plan.getInterest());
            repayPlan.setTotalAmount(plan.getPrincipal() + plan.getInterest());
            repayPlan.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
            repayPlan.setLoanReceiptNo(plan.getLoanReceiptNo());
            repayPlan.setDamageFee(plan.getDamageFee());
            repayPlan.setAssetId(plan.getAssetId());
            return repayPlan;
        }).collect(Collectors.toList());
        stageService.batchInsertStagePlan(collect);
    }



}
