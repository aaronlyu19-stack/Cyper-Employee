package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.marginorder.ncbank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.margin.AbstractMarginStageInfoFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.marginorder.IMarginOrderFileResolveService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 代偿后还款借据变更明细文件
 */
@Slf4j
@Service
@SupportBank(BankEnum.NCBANK)
public class NcbankMarginOrderAnalysisService implements AbstractMarginStageInfoFileAnalysisService, IMarginOrderFileResolveService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private Configs configs;

    private static final String SYMBOL = "|";

    @Override
    public List<String> getMarginOrders(Date execDt) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andIsMarginEqualTo(true)
                .andHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                        new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andFundIn(Arrays.asList(BankEnum.NCBANK.name(), BankEnum.NCXWDBANK.name()));
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        String key = DbKeyThreadlocalStore.getBankThreadLocal() + "_" + DateUtils.dateToString(execDt, DateStyle.YYYYMMDD);
        if (configs.getBankAssetidList().containsKey(key)) {
            stagePlans.addAll(listFixPlan(key));
        }
        return stagePlans.stream().map(stagePlan -> stagePlan.getFund() + "&" + stagePlan.getStageOrderNo() + "&" + stagePlan.getStageNo())
                .distinct()
                .collect(Collectors.toList());
    }

    private List<StagePlan> listFixPlan(String key) {
        List<String> strings = configs.getBankAssetidList().get(key);
        return strings.stream().map(v -> {
            String[] split = v.split("&");
            String orderNo = split[0];
            String stageNo = split[1];
            StagePlanExample stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria()
                    .andIsMarginEqualTo(true)
                    .andStageOrderNoEqualTo(orderNo)
                    .andStageNoEqualTo(Integer.parseInt(stageNo))
                    .andFundIn(Arrays.asList(BankEnum.NCBANK.name(), BankEnum.NCXWDBANK.name()));
            List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
            return CollectionUtils.isEmpty(stagePlans) ? null : stagePlans.get(0);
        }).filter(Objects::nonNull).collect(Collectors.toList());

    }


    @Override
    public String analysis(String bank, String stageOrderNoAndStageNo) {
        try {
            String[] stageOrderAndStageNo = stageOrderNoAndStageNo.split("&");
            if (stageOrderAndStageNo.length != 3) {
                return null;
            }
            // 订单
            String fund = stageOrderAndStageNo[0];
            String stageOrderNo = stageOrderAndStageNo[1];
            Integer stageNo = Integer.parseInt(stageOrderAndStageNo[2]);
            DbKeyThreadlocalStore.setBankThreadLocal(fund);
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            if (Objects.isNull(stageOrder)) {
                throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单信息不存在:" + stageOrderAndStageNo[0]);
            }

            UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
            List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBs = repayDetailLogService.queryRepayDetailsWithBLOBS(stageOrderNo, Lists.newArrayList(stageNo));
            if (CollectionUtils.isEmpty(repayDetailLogWithBLOBs)) {
                throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "repayDetailLog记录不存在:" + stageOrderNo + ":" + stageNo);
            }
            IncomeNotify.NotifyPlan notifyPlan = JSON.parseObject(repayDetailLogWithBLOBs.get(0).getRsvTxt1(), IncomeNotify.NotifyPlan.class);

            StringBuilder sb = new StringBuilder();
            //账务日期
            sb.append(DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD)).append(SYMBOL);
            //客户姓名
            sb.append(userInfo.getName()).append(SYMBOL);
            //交易流水号
            sb.append(UUID.randomUUID().toString().replace("-", "")).append(SYMBOL);
            // 借据号
            sb.append(stageOrder.getLoanReceiptNo()).append(SYMBOL);
            //申请日期
            sb.append(DateUtils.dateToString(stageOrder.getCreatedAt(), DateStyle.YYYYMMDD)).append(SYMBOL);
            //确认日期
            sb.append(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD)).append(SYMBOL);
            //到期日期
            StagePlan lastStagePlan = stagePlanService.getStagePlan(stageOrderNo, stageOrder.getTotalStage());
            sb.append(DateUtils.dateToString(lastStagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append(SYMBOL);
            //借据金额
            sb.append(fen2yuan(stageOrder.getAmount())).append(SYMBOL);
            //还款方式
            sb.append("1").append(SYMBOL);
            //实还日期
            StagePlan curStagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
            sb.append(DateUtils.dateToString(curStagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(SYMBOL);
            //期次
            sb.append(stageNo).append(SYMBOL);
            //还款状态
            sb.append("02").append(SYMBOL);
            //实收金额 本息罚
            sb.append(fen2yuan(notifyPlan.getPrinciple() + notifyPlan.getFee() + notifyPlan.getInterest())).append(SYMBOL);
            //本金发生额
            sb.append(fen2yuan(notifyPlan.getPrinciple())).append(SYMBOL);
            //利息发生额
            sb.append(fen2yuan(notifyPlan.getFee())).append(SYMBOL);
            //罚息发生额
            sb.append(fen2yuan(notifyPlan.getInterest())).append(SYMBOL);
            //历史最大逾期天数
            sb.append(getMaxOverDay(stageOrderNo));
            return sb.toString();
        } finally {
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NCBANK.name());
        }
    }

    /**
     * 获取最近一起代偿的订单分期
     *
     * @param stageOrderNo
     * @return
     */
    private Long getMaxOverDay(String stageOrderNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andIsMarginEqualTo(true)
                .andStageOrderNoEqualTo(stageOrderNo)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        StagePlan stagePlan = stagePlans.stream().max(Comparator.comparingInt(StagePlan::getId)).orElse(new StagePlan());

        return Duration.between(stagePlan.getRepayDate().toInstant(), stagePlan.getHbRepaidTime().toInstant()).toDays();
    }

    private static BigDecimal fen2yuan(Integer amount) {
        if (amount == null) {
            return null;
        }
        return new BigDecimal(amount).movePointLeft(2);
    }
}
