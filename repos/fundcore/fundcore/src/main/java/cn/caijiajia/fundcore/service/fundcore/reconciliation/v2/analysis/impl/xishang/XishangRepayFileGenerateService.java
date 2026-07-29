package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xishang;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author machi
 */
@Slf4j
@SupportBank(BankEnum.XISHANG)
@Service("xishangRepayFileGenerateService")
public class XishangRepayFileGenerateService implements IRepayFileResolveService {
    @Resource
    private StageOrderService stageOrderService;
    @Resource
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private RepayDetailLogMapper detailLogMapper;
    @Autowired
    private StagePlanService stagePlanService;

    private static final String SYMBOL = "@|@";

    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        log.info("锡商生成代偿文件日期参数execDt={}", DateUtils.dateToString(execDt, DateStyle.YYYY_MM_DD_HH_MM_SS));

        List<StagePlan> normalRepayPlanList = getRepayPlan(execDt);

        return buildRepayPlanContent(normalRepayPlanList, execDt);
    }

    /**
     * 获取需要生成代偿数据的分期
     */
    private List<StagePlan> getRepayPlan(Date execDate) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanService.initStagePlanExampleCriteria().apply(stagePlanExample)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andFundStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andIsMarginEqualTo(Boolean.TRUE)
                .andHbRepaidTimeBetween(new DateTime(execDate).withTimeAtStartOfDay().toDate(),
                        new DateTime(execDate).plusDays(1).withTimeAtStartOfDay().toDate());

        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        if (CollectionUtils.isNotEmpty(stagePlans)) {
            stagePlans.stream().forEach(stagePlan -> {
                //按照资方文档  OD1-期供还款  OD2-提前结清
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
                if (StringUtils.equals(order.getHbStatus(), StagePlanStatusEnum.PAY_OFF.name())) {
                    stagePlan.setIsSettleUpStart("OD2");
                } else {
                    stagePlan.setIsSettleUpStart("OD1");
                }
            });
        }
        return new ArrayList<>(stagePlans);
    }

    /**
     * 构建还款计划
     */
    private List<StagePlan> buildRepayPlanContent(List<StagePlan> repayPlans, Date execDt) {
        StringBuilder finalResult;
        if (CollectionUtils.isEmpty(repayPlans)) {
            return new ArrayList<>();
        }
        for (StagePlan stagePlan : repayPlans) {
            finalResult = new StringBuilder();

            //拼接请求数据
            RepayDetailLogExample example = new RepayDetailLogExample();
            example.createCriteria().andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
                    .andStageNoEqualTo(stagePlan.getStageNo())
                    .andFundEqualTo(stagePlan.getFund());
            List<RepayDetailLog> detailLogs = detailLogMapper.selectByExample(example);
            if (CollectionUtils.isEmpty(detailLogs)){
                continue;
            }

            finalResult.append(DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD)).append(SYMBOL) //业务日期
                    .append("10051001002").append(SYMBOL) //产品编号
                    .append(stagePlan.getLoanReceiptNo()).append(SYMBOL) //借据编号
                    .append(stagePlan.getStageNo()).append(SYMBOL) //期次
                    .append(detailLogs.get(0).getIncomeSerial()).append(SYMBOL) //第三方还款流水号
                    .append(DateUtils.dateToString(execDt, DateStyle.YYYYMMDD)).append(SYMBOL) //实际还款日期
                    .append(stagePlan.getIsSettleUpStart()).append(SYMBOL) //还款类型
                    .append(fentoYuan(stagePlan.getPrincipal())).append(SYMBOL) //实还本金金额
                    .append(fentoYuan(detailLogs.get(0).getFee())).append(SYMBOL) //实还利息金额
                    .append(fentoYuan(detailLogs.get(0).getInterest())).append(SYMBOL) //实还罚息金额
                    .append(fentoYuan(detailLogs.get(0).getWarrantyFee())); //实还担保费

            //将分期需要的数据拼装起来
            stagePlan.setStageOrderNo(finalResult.toString());
        }
        return repayPlans;
    }

    private String fentoYuan(Integer val){
        return new BigDecimal(val).divide(new BigDecimal(100)).toString();
    }
}

