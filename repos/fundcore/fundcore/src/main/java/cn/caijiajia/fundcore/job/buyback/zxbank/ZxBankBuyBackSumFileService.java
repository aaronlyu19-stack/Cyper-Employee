package cn.caijiajia.fundcore.job.buyback.zxbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.CalfeeConfig;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.job.buyback.AbstractBuyBackSumFileAnalysisService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.BatchExecuteService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.BatchJobSynService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisProcessService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ZxBankBuyBackSumFileService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    public List<StagePlan> getBuyBackPlans(String bank, Date execDt) {
        DateTime compensateEndDate = new DateTime(execDt).withTimeAtStartOfDay();
        StagePlanCondition condition = StagePlanCondition.builder()
                .hbStatus(StagePlanStatusEnum.PAY_OFF.name())
                .fundStatus(StagePlanStatusEnum.PAY_OFF.name())
                .hbRepaidTimeGreaterOrEqual(compensateEndDate.toDate())
                .hbRepaidTimeLessThan(compensateEndDate.plusDays(1).toDate())
                .fundPreStatus(ClearingRepayLabelEnum.BUYBACK.name())
                .build();
        List<StagePlan> buyBackPlanList = stagePlanService.listByCondition(condition);
        log.info("资方{}--回购文件汇总明细:{}", bank, JSONObject.toJSONString(buyBackPlanList));
        return buyBackPlanList;
    }

    public void generateFileUpload(String bank, Date date){
        List<StagePlan> stagePlanList = getBuyBackPlans(bank,date);
        StringBuilder fileContent = new StringBuilder();
        String uuid =String.format("%s_%s_%s", bank.toLowerCase(),ReconciliationConstant.BUY_BACK_SUM, DateUtils.dateToString(date, DateStyle.YYYYMMDD));;
        if(CollectionUtils.isEmpty(stagePlanList)){
            log.info("ZxBankBuyBackSumFileService-当前时间无代偿文件",bank,date);
            String content = new StringBuilder().append(getFileFirstLine(bank,DateUtils.dateToString(date,DateStyle.YYYYMMDD), 0, uuid))
                    .append(CommonConstant.LINE_SEPERATOR).append(fileContent).append(CommonConstant.LINE_SEPERATOR).append(getFileEndLine(0)).toString();
            updatePlanFile(bank,content,DateUtils.dateToString(date, DateStyle.YYYYMMDD),uuid);
            return ;
        }
        List<String> orderList = stagePlanList.stream().map(StagePlan::getStageOrderNo).distinct().collect(Collectors.toList());
        orderList.stream().forEach(stageOrderNo->{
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
            sb.append(MoneyUtil.fen2Yuan(stagePlanListAll.stream().filter(stagePlan1 -> stagePlan1.getStageNo() <= currentStagePlan.getStageNo()).mapToInt(StagePlan::getPrincipal).sum())).append("|");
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
            fileContent.append(sb).append(CommonConstant.LINE_SEPERATOR);
        });
         String content = new StringBuilder().append(getFileFirstLine(bank,DateUtils.dateToString(date,DateStyle.YYYYMMDD), orderList.size(), uuid))
                .append(CommonConstant.LINE_SEPERATOR).append(fileContent).append(CommonConstant.LINE_SEPERATOR).append(getFileEndLine(orderList.size())).toString();
        log.info("ZxBankBuyBackSumFileService-context,{}",content);
         updatePlanFile(bank,content,DateUtils.dateToString(date, DateStyle.YYYYMMDD),uuid);
    }


    private void updatePlanFile(String bank,String content, String date,String uuid) {
        // 约定上传路径为：Reconciliation_资方名称/对账类型/日期/文件名
        //channelNo_prodNo_yyyyMMdd_reqseqNo_xxxx.txt
        StringBuilder fileNameBuilder = new StringBuilder();
        String filePath = "Reconciliation_"+bank+"/"+ReconciliationConstant.BUY_BACK_SUM+"/"+date+"/";
        String fileName = uuid;
        fileNameBuilder.append(filePath).append(fileName).append(".txt");
        if (!s3FileTransferService.uploadStrings(fileNameBuilder.toString(),
                ReconciliationConstant.BUY_BACK_SUM, content)) {
            log.warn("振兴planfile上传S3失败:{}", fileNameBuilder);
        } else {
            log.info("振兴planfile上传S3成功:{}", fileNameBuilder);
        }
    }
    /**
     * 文件首行
     *
     * @return
     * @param bank,fileDate,size
     */
    private String getFileFirstLine(String bank,String fileDate,Integer size,String uuid) {
        // 文件首行
        StringBuilder fileFirstLine = new StringBuilder("H").append("|");
        // 流水号
        fileFirstLine.append(uuid).append("|");
        // 渠道编号
        fileFirstLine.append(bank.equals(BankEnum.ZXBANK.name()) ? "HBA":"HBB").append("|");
        // 对账日期
        fileFirstLine.append(fileDate).append("|");
        // 还款总笔数
        fileFirstLine.append(size).append("|");
        // 同步时间
        fileFirstLine.append(DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));
        return fileFirstLine.toString();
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
