package cn.caijiajia.fundcore.service.repay.plan;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.repay.LoanRepayPlanInfoBo;
import cn.caijiajia.fundcore.bo.repay.bank.SpdBankRepayPlanSyncBo;
import cn.caijiajia.fundcore.bo.repay.bank.SpdBankRepayPlanSyncBo.RepayPlanItem;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.standingbook.common.utils.CollectUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author : majunchi
 * create at:  2022/11/9  3:34 下午
 * @description: 浦发还款服务类
 */
@Slf4j
@Component
public class SpdBankFinancialRepayPlanNotifyService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private S3Service s3Service;


    public static final String BIGDATA_FLAG = "bigdata";
    public static final String BIGDATA_SEPERATOR = ",";


    public void readAndSend(String externalData) {
        JSONObject jsonObject = JSONObject.parseObject(externalData);
        String s3Bucket = jsonObject.getString("s3Bucket");
        String s3Path = jsonObject.getString("s3Path");
        String fileDate = jsonObject.getString("fileDate");
        if (StringUtils.isEmpty(fileDate)) {
            fileDate = DateUtils.dateToString(LocalDate.now().minusDays(1).toDate(), DateStyle.YYYYMMDD);
        }
        // 可能会存在多个文件
        try {
            if (s3Bucket.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.setAccount(BIGDATA_FLAG);
            }
            log.info("SpdBankFinancialRepayPlanNotifyService,开始解析数据文件,{} ", externalData);
            s3Path = String.format(s3Path, fileDate);
            ObjectListing listing = s3Service.listObjects(s3Bucket, s3Path);
            if (listing.getObjectSummaries().isEmpty()) {
                log.warn("SpdBankFinancialRepayPlanNotifyService,解析数据文件为空，bucketName {},ossPatch {} ", s3Bucket, s3Path);
                return;
            }
            List<LoanRepayPlanInfoBo> loanRepayPlanInfoBos = new ArrayList<>();
            String preStageOrderNo = "";
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                try (InputStream in = s3Service.downloadFile(s3Bucket, ossObjectSummary.getKey());
                        BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
                    log.info("SpdBankFinancialRepayPlanNotifyService,bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] split = line.split(BIGDATA_SEPERATOR);
                        preStageOrderNo = handRepayPlanNotify(split, loanRepayPlanInfoBos, preStageOrderNo);
                    }

                } catch (Exception e) {
                    log.warn("二清历史数据文件.通过桶下载解析文件异常", e);
                }
            }
            if (CollectUtils.isNotEmpty(loanRepayPlanInfoBos)) {
                handRepayPlanNotify(null, loanRepayPlanInfoBos, preStageOrderNo);
            }
        } catch (Exception e) {
            log.warn("解析数据文件,通过桶下载解析文件异常", e);
        } finally {
            if (s3Bucket.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.removeAccount();
            }
        }
    }

    /**
     * @param planInfo
     * @param loanRepayPlanInfoBos
     * @param preStageOrderNo
     * @return
     */
    public String handRepayPlanNotify(String[] planInfo, List<LoanRepayPlanInfoBo> loanRepayPlanInfoBos, String preStageOrderNo) {
        if (planInfo == null) {
            sendRepayPlanNotify(loanRepayPlanInfoBos);
            return null;
        }
        if (planInfo.length < 27) {
            return preStageOrderNo;
        }
        LoanRepayPlanInfoBo loanRepayPlanInfoBo = LoanRepayPlanInfoBo.convertRepayPlan(planInfo);
        if (StringUtils.isEmpty(preStageOrderNo) || preStageOrderNo.equals(loanRepayPlanInfoBo.getOrderNo())) {
            loanRepayPlanInfoBos.add(loanRepayPlanInfoBo);
            return loanRepayPlanInfoBo.getOrderNo();
        }
        sendRepayPlanNotify(loanRepayPlanInfoBos);
        loanRepayPlanInfoBos.clear();
        loanRepayPlanInfoBos.add(loanRepayPlanInfoBo);
        return loanRepayPlanInfoBo.getOrderNo();
    }

    private void sendRepayPlanNotify(List<LoanRepayPlanInfoBo> loanRepayPlanInfoBos) {
        LoanRepayPlanInfoBo loanRepayPlanInfoBo = loanRepayPlanInfoBos.get(0);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(loanRepayPlanInfoBo.getOrderNo());
        if (stageOrder.getTotalStage() != loanRepayPlanInfoBos.size()) {
            log.warn("期数不匹配数据异常,{}", JSON.toJSONString(loanRepayPlanInfoBo));
            return;
        }
        SpdBankRepayPlanSyncBo repayPlanSyncBo = SpdBankRepayPlanSyncBo.builder().build();
        repayPlanSyncBo.setLoanReqNo("SPDBANK_" + stageOrder.getStageOrderNo());
        repayPlanSyncBo.setReceiptNo(stageOrder.getTransSerial());
        repayPlanSyncBo.setReceiptList(loanRepayPlanInfoBos.stream().map(bo -> {
            SpdBankRepayPlanSyncBo.RepayPlanItem repayPlanItem = new RepayPlanItem();
            repayPlanItem.setTerm(bo.getTerm());
            repayPlanItem.setDueRpyDate(bo.getDueRpyDate());
            repayPlanItem.setRpyDate(bo.getSettleDate());

            repayPlanItem.setDueRpyTotalAmt(fen2Yuan(bo.getDueTotalAmt()));
            repayPlanItem.setDueRpyPrincipal(fen2Yuan(bo.getDuePrincipal()));
            repayPlanItem.setDueRpyInterest(fen2Yuan(bo.getDueInterest()));
            repayPlanItem.setDueRpyPrinPenalInterest(fen2Yuan(bo.getDuePenalty()));
            repayPlanItem.setDueRpyInterPenalInterest("0");
            repayPlanItem.setDueRpyOtherAmt(fen2YuanDecimal(bo.getDueBreachOverdue()).add(fen2YuanDecimal(bo.getDueBreachEarlySettle())).toPlainString());
            repayPlanItem.setDueRpyGuaranteeFee(fen2Yuan(bo.getDueCharge()));
            repayPlanItem.setDueRpyGuaranteePenalFee("0");

            repayPlanItem.setRpyTotalAmt(fen2Yuan(bo.getActualTotalAmt()));
            repayPlanItem.setRpyPrincipal(fen2Yuan(bo.getActualPrincipal()));
            repayPlanItem.setRpyInterest(fen2Yuan(bo.getActualInterest()));
            repayPlanItem.setRpyPrinPenalInterest(fen2Yuan(bo.getActualPenalty()));
            repayPlanItem.setRpyInterPenalInterest("0");
            repayPlanItem.setRpyOtherAmt(fen2YuanDecimal(bo.getActualBreachOverdue()).add(fen2YuanDecimal(bo.getActualBreachEarlySettle())).toPlainString());
            repayPlanItem.setRpyGuaranteeFee(fen2Yuan(bo.getActualCharge()));
            repayPlanItem.setRpyGuaranteePenalFee("0");

            repayPlanItem.setRemainTotalAmt(fen2Yuan(bo.getUnpaidTotalAmt()));
            repayPlanItem.setRemainPrincipal(fen2Yuan(bo.getUnpaidPrincipal()));
            repayPlanItem.setRemainInterest(fen2Yuan(bo.getUnpaidInterest()));
            repayPlanItem.setRemainPrinPenalInterest(fen2Yuan(bo.getUnpaidPenalty()));
            repayPlanItem.setRemainInterPenalInterest("0");
            repayPlanItem.setRemainOtherAmt(fen2YuanDecimal(bo.getUnpaidBreachOverdue()).add(fen2YuanDecimal(bo.getUnpaidBreachEarlySettle())).toPlainString());
            repayPlanItem.setRemainGuaranteeFee(fen2Yuan(bo.getUnpaidCharge()));
            repayPlanItem.setRemainGuaranteePenalFee("0");
            repayPlanItem.setTermStatus(bo.getTermStatus());
            return repayPlanItem;
        }).collect(Collectors.toList()));
        fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_PLAN_NOTIFY, JSONObject.toJSONString(repayPlanSyncBo), RepayResult.class);
    }

    private String fen2Yuan(String amt) {
        if (StringUtils.isEmpty(amt)) {
            return BigDecimal.ZERO.toPlainString();
        }
        return MoneyUtil.fen2Yuan(new BigDecimal(amt)).toPlainString();
    }

    private BigDecimal fen2YuanDecimal(String amt) {
        if (StringUtils.isEmpty(amt)) {
            return BigDecimal.ZERO;
        }
        return MoneyUtil.fen2Yuan(new BigDecimal(amt));
    }

}
