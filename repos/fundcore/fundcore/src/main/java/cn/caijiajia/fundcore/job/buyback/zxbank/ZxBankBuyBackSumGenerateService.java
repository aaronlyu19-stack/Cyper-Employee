package cn.caijiajia.fundcore.job.buyback.zxbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.job.buyback.AbstractBuyBackFileAnalysisService;
import cn.caijiajia.fundcore.job.buyback.AbstractBuyBackSumFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * 回购 还款文件 通知
 *
 * @Author wuhw
 * @Date 2022-05-04 16:38
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.ZXBANK,supportBanks = {BankEnum.ZXXWDBANK})
public class ZxBankBuyBackSumGenerateService extends AbstractBuyBackSumFileAnalysisService {

    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;


    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<StagePlan> buyBackPlans = getBuyBackPlans(bank, executeDate);
        return buyBackPlans.stream().map(stagePlan ->
                stagePlan.getStageOrderNo() + SPLIT_SYMBOL + DateUtils.dateToString(executeDate,DateStyle.YYYY_MM_DD)).distinct().collect(Collectors.toList());
    }

    /**
     * 获取回购信息
     * @param bank
     * @param execDt
     * @return
     */
    public List<StagePlan> getBuyBackPlans(String bank, Date execDt) {
        DateTime compensateEndDate = new DateTime(execDt).withTimeAtStartOfDay();
        List<StagePlan> buyBackPlanList = new ArrayList<>();
        StagePlanCondition condition = StagePlanCondition.builder()
                .hbStatus(StagePlanStatusEnum.PAY_OFF.name())
                .fundStatus(StagePlanStatusEnum.PAY_OFF.name())
                .hbRepaidTimeGreaterOrEqual(compensateEndDate.toDate())
                .hbRepaidTimeLessThan(compensateEndDate.plusDays(1).toDate())
                .fundPreStatus(ClearingRepayLabelEnum.BUYBACK.name())
                .build();

        buyBackPlanList.addAll(stagePlanService.listByCondition(condition));
        log.info("资方{}--DefaultBuyBackFileResolveService回购文件明细:{}", bank, JSON.toJSONString(buyBackPlanList));
        return buyBackPlanList;
    }

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 执行日期
        Date date = DateUtils.stringToDate(orderAndStage[1],DateStyle.YYYY_MM_DD);
        List<StagePlan> stagePlanListAll = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        StagePlan currentStagePlan =stagePlanListAll.stream().filter(plan->!plan.getRepayDate().before(date))
                .sorted(Comparator.comparing(StagePlan::getStageNo)).findFirst()
                .orElse(stagePlanListAll.stream().sorted(Comparator.comparing(StagePlan::getStageNo).reversed()).collect(Collectors.toList()).get(0));
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(stageOrder.getUid());
        StringBuilder sb = new StringBuilder();
        // 数据行
        sb.append("D").append("|");
        // 借据号
        sb.append(stageOrder.getLoanReceiptNo()).append("|");
        //客户姓名
        sb.append(userInfo.getName()).append("|");
        //客户证件号
        sb.append(userInfo.getIdentificationNo()).append("|");
        //客户证件类型
        sb.append("ID_CARD").append("|");
        // 当前还款日
        sb.append(DateUtils.dateToString(currentStagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append("|");
        //期次
        sb.append(currentStagePlan.getStageNo()).append("|");
        //结清日期
        sb.append(StageOrderStatus.PAY_OFF.name().equals(stageOrder.getHbStatus()) ? DateUtils.dateToString(currentStagePlan.getHbRepaidTime(), DateStyle.YYYYMMDD) : "").append("|");
        //应还本金
        BigDecimal princple = MoneyUtil.fen2Yuan(stagePlanListAll.stream().filter(stagePlan1 -> stagePlan1.getStageNo() <= currentStagePlan.getStageNo()).mapToInt(StagePlan::getPrincipal).sum());
        sb.append(princple).append("|");
        //已还本金
        sb.append(MoneyUtil.fen2Yuan(stagePlanListAll.stream().filter(stagePlan1 -> StageOrderStatus.PAY_OFF.toString().equals(stagePlan1.getHbStatus())).mapToInt(StagePlan::getPrincipal).sum())).append("|");
        //贷款本金余额
        sb.append(MoneyUtil.fen2Yuan(stageOrder.getAmount()-stagePlanListAll.stream().filter(stagePlan1 -> StageOrderStatus.PAY_OFF.toString().equals(stagePlan1.getHbStatus())).mapToInt(StagePlan::getPrincipal).sum())).append("|");
        //逾期本金余额
        sb.append(MoneyUtil.fen2Yuan(stagePlanListAll.stream().filter(stagePlan1 -> stagePlan1.getStageNo() <= currentStagePlan.getStageNo()).filter(stagePlan1 -> StageOrderStatus.LENDING.toString().equals(stagePlan1.getHbStatus())).mapToInt(StagePlan::getPrincipal).sum())).append("|");
        //应还利息
        sb.append(MoneyUtil.fen2Yuan(stagePlanListAll.stream().filter(stagePlan1 -> stagePlan1.getStageNo() <= currentStagePlan.getStageNo()).mapToInt(StagePlan::getInterest).sum())).append("|");
        //已还利息
        sb.append(MoneyUtil.fen2Yuan(stagePlanListAll.stream().filter(stagePlan1 -> stagePlan1.getStageNo() <= currentStagePlan.getStageNo()).filter(stagePlan1 -> StageOrderStatus.PAY_OFF.toString().equals(stagePlan1.getHbStatus())).mapToInt(StagePlan::getInterest).sum())).append("|");
        //正常利息余额
        sb.append(MoneyUtil.fen2Yuan(stagePlanListAll.stream().filter(stagePlan1 -> stagePlan1.getStageNo() >= currentStagePlan.getStageNo()).filter(stagePlan1 -> StageOrderStatus.LENDING.toString().equals(stagePlan1.getHbStatus())).mapToInt(StagePlan::getInterest).sum())).append("|");
        //逾期利息余额
        sb.append(MoneyUtil.fen2Yuan(stagePlanListAll.stream().filter(stagePlan1 -> stagePlan1.getStageNo() <= currentStagePlan.getStageNo()).filter(stagePlan1 -> StageOrderStatus.LENDING.toString().equals(stagePlan1.getHbStatus())).mapToInt(StagePlan::getInterest).sum())).append("|");
        //应还罚息
        sb.append(MoneyUtil.fen2Yuan(stagePlanListAll.stream().filter(stagePlan1 -> stagePlan1.getStageNo() <= currentStagePlan.getStageNo()).mapToInt(StagePlan::getDamageFee).sum())).append("|");
        //已还罚息
        sb.append(MoneyUtil.fen2Yuan(stagePlanListAll.stream().filter(stagePlan1 -> stagePlan1.getStageNo() <= currentStagePlan.getStageNo()).filter(stagePlan1 -> StageOrderStatus.PAY_OFF.toString().equals(stagePlan1.getHbStatus())).mapToInt(StagePlan::getDamageFee).sum())).append("|");
        //罚息余额
        sb.append(MoneyUtil.fen2Yuan(stagePlanListAll.stream().filter(stagePlan1 -> stagePlan1.getStageNo() <= currentStagePlan.getStageNo()).filter(stagePlan1 -> StageOrderStatus.LENDING.toString().equals(stagePlan1.getHbStatus())).mapToInt(StagePlan::getDamageFee).sum())).append("|");
        //逾期复利余额
        sb.append("").append("|");
        //应还借款服务费等其他费用
        sb.append("").append("|");
        //已还借款服务费等其他费用
        sb.append("").append("|");
        //累计逾期期数
        List<StagePlan> overPlanList = stagePlanListAll.stream().filter(stagePlan1 -> stagePlan1.getRepayDate().before(stagePlan1.getHbRepaidTime() == null ? new Date() :stagePlan1.getHbRepaidTime())).sorted(Comparator.comparing(StagePlan::getStageNo).reversed()).collect(Collectors.toList());
        sb.append(!CollectionUtils.isEmpty(overPlanList) ? overPlanList.size() : 0).append("|");
        //当前逾期期数
        sb.append(!CollectionUtils.isEmpty(overPlanList) ? overPlanList.get(0).getStageNo() : "").append("|");
        //当前本金逾期天数
        sb.append(!CollectionUtils.isEmpty(overPlanList) ? DateUtils.getIntervalDays(overPlanList.get(0).getHbRepaidTime() == null ? new Date() :overPlanList.get(0).getHbRepaidTime(),overPlanList.get(0).getRepayDate()): "").append("|");
        //当前利息逾期天数
        sb.append(!CollectionUtils.isEmpty(overPlanList) ? DateUtils.getIntervalDays(overPlanList.get(0).getHbRepaidTime() == null ? new Date() :overPlanList.get(0).getHbRepaidTime(),overPlanList.get(0).getRepayDate()): "").append("|");
        //借据状态
        sb.append(StageOrderStatus.PAY_OFF.toString().equals(stageOrder.getHbStatus()) ? "4" :!CollectionUtils.isEmpty(overPlanList) ? overPlanList.stream().filter(stagePlan1 -> StageOrderStatus.LENDING.toString().equals(stagePlan1.getHbStatus())).count()>0 ?"1":"0": "0");
        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().totalAmount(princple).contentList(Collections.singletonList(sb.toString())).build();
        return JSONObject.toJSONString(singleAssembleResult);
    }

    @Override
    public String assembleFileHead(FileTransferBo fileTransferBo) {
        return getFileFirstLine(fileTransferBo);
    }
    /**
     * 文件首行
     *
     * @return
     * @param fileTransferBo
     */
    private String getFileFirstLine(FileTransferBo fileTransferBo) {
//        String uuid =String.format("%s_%s_%s", fileTransferBo.getBank().toLowerCase(), ReconciliationConstant.BUY_BACK_SUM, fileTransferBo.getDateStr());;
        // 文件首行
        StringBuilder fileFirstLine = new StringBuilder("H").append("|");
        // 流水号fileTransferBo.getBizSerial()
        fileFirstLine.append(fileTransferBo.getFileGenType().name().toLowerCase().replaceAll("_",""));

        fileFirstLine.append(DateFormatUtil.formatDateTime("yyyyMMdd",new Date())).append("|");
        // 渠道编号
        fileFirstLine.append(fileTransferBo.getBank().equals(BankEnum.ZXBANK.name()) ? "HBA":"HBB").append("|");
        // 对账日期
        fileFirstLine.append(fileTransferBo.getDateStr()).append("|");
        // 还款总笔数
        fileFirstLine.append(fileTransferBo.getContentLineNum()).append("|");
        // 同步时间
        fileFirstLine.append(DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));
        return fileFirstLine.toString();
    }

    /**
     * 组装文件尾
     *
     * @param fileTransferBo 文件传输信息
     * @return 文件尾
     */
    @Override
    public String assembleFileTail(FileTransferBo fileTransferBo) {
        return getFileEndLine(fileTransferBo.getContentLineNum());
    }

    /**
     * 文件尾行
     *
     * @return
     */
    private String getFileEndLine(Integer size) {

        // 文件尾行
        StringBuilder fileEndLine = new StringBuilder("F").append("|");
        // 还款总笔数
        fileEndLine.append(size);

        return fileEndLine.toString();
    }
}
