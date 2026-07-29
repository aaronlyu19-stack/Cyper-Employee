package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.zyxjbank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisProcessService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;

@Service
@Slf4j
public class ZyxjbankSyncStagePlanAnalysisService implements IAnalysisProcessService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private Configs configs;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> list = new ArrayList<>();
        if (StringUtils.isBlank(fileStr)) {
            return null;
        }
//        log.info("中原分润5期获取还款计划信息，文件:{}", fileStr);
        StringBuilder fileContent = new StringBuilder();
        String date = DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD);
        try (Scanner scanner = new Scanner(fileStr)) {
            int lineCount = 0;
            while (scanner.hasNextLine()) {
                String file = scanner.nextLine();

                if (!Strings.isNullOrEmpty(file)) {
                    /**
                     * 第一行是统计信息，过滤掉
                     */
                    if (lineCount == 0) {
                        lineCount++;
                        continue;
                    }
                    JSONObject fileInfo = JSONObject.parseObject(file);
                    String orderNo = getOrderNo(fileInfo.getString("loan_no"));
                    if (orderNo != null) {
                        // 订单号|分期号｜订单状态｜分期状态｜应还款日｜结清日期｜应还金额｜应还本金｜应还利息｜应还罚息｜应还费用金额｜应还违约金|应还提前结清手续费｜已还本金｜已还利息｜已还罚息｜已还费用金额｜已还违约金｜已还提前结清手续费
                        JSONArray playAll = fileInfo.getJSONArray("play_all");
                        for (Object plan : playAll) {
                            JSONObject planJson = (JSONObject) plan;
                            fileContent.append(orderNo)
                                    .append(SPLIT_SYMBOL_2)
                                    .append(planJson.getString("ps_perd_no"))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(fileInfo.getString("loan_debt_sts"))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(getPalnStatus(planJson.getString("ps_sts")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(StringUtils.isNotEmpty(planJson.getString("ps_due_dt")) ? planJson.getString("ps_due_dt").replace("-", "") : "")
                                    .append(SPLIT_SYMBOL_2)
                                    .append(StringUtils.isNotEmpty(planJson.getString("last_setl_dt")) ? planJson.getString("last_setl_dt").replace("-", "") : "")
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_instm_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("ps_prcp_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("ps_norm_int")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("ps_od_int_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("fee_sum_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("penal_fee_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(0)
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_prcp")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_norm_int")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_od_int_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_fee_amt")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(MoneyUtil.yuan2Fen(planJson.getBigDecimal("setl_fee_amt2")))
                                    .append(SPLIT_SYMBOL_2)
                                    .append(0)
                                    .append(CommonConstant.LINE_SEPERATOR);
                              // 20220323 二清成分不全，测试要求注释，已还款计划为准
//                            clearingRepayPlanRecon(fileInfo.getString("loan_no"), planJson);
                        }
                    }
                }
            }
//            log.info("中原分润4期还款计划信息fileContent:{}", fileContent);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("fileContent", fileContent);
            list.add(jsonObject);
            //上传文件
            updatePlanFile(fileContent.toString(), date);
        } catch (Exception e) {
            log.warn("中原分润4期还款计划文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
        return list;
    }

    private void updatePlanFile(String content, String date) {
        // 上传文件流 SHUHE/loancorejob/data/zyxf/daySettle/zyxf104_yyyymmdd
        StringBuilder fileNameBuilder = new StringBuilder();
        String filePath = configs.getBankProperties().get(BankEnum.ZYXJBANK.toString()).get("sysPlanFilePath").toString();
        String fileName = configs.getBankProperties().get(BankEnum.ZYXJBANK.toString()).get("sysPlanFileNamePrefix").toString() + date;
        fileNameBuilder.append(filePath).append(fileName);
        if (!s3FileTransferService.uploadStrings(fileNameBuilder.toString(),
                ReconciliationConstant.TYPE_SYNC_STAGE_PLAN, content)) {
            log.warn("中原分润5期planfile上传S3失败:{}", fileNameBuilder);
        } else {
            log.info("中原分润5期planfile上传S3成功:{}", fileNameBuilder);
        }
    }

    private String getPalnStatus(String psStatus) {
        if (psStatus.equals("3") || psStatus.equals("4")) {
            return StagePlanStatusEnum.PAY_OFF.toString();
        }
        return StagePlanStatusEnum.LENDING.toString();
    }

    private String getOrderNo(String loanNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
        if (stageOrder != null) {
            return stageOrder.getStageOrderNo();
        }
        return null;
    }

    private void clearingRepayPlanRecon(String loanNo, JSONObject planJson) {
        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                .transId(loanNo)
                .transStatus(TransResultStatus.SUCCESS)
                .reconType(ReconType.REPAY.toString())
                .stage(planJson.getString("ps_perd_no"))
                .transDate(planJson.getString("last_setl_dt"))
                .actualRepaidPrincipal(decimal2Int(planJson.getBigDecimal("setl_prcp")))
                .actualRepaidInterest(decimal2Int(planJson.getBigDecimal("setl_norm_int")))
                .actualRepaidPenalty(decimal2Int(planJson.getBigDecimal("setl_od_int_amt")))
                .actualRepaidFee(decimal2Int(planJson.getBigDecimal("setl_fee_amt")))
                .actualRepaidBreachEarlySettle(decimal2Int(planJson.getBigDecimal("setl_fee_amt2")))
                .build();

        if (StringUtils.isEmpty(repayReconInfo.getTransDate())) {
            return;
        }
        clearingRepayReconAgentAdapter.handle(JSONObject.parseObject(JSON.toJSONString(repayReconInfo)));

    }

    private Integer decimal2Int(BigDecimal decimal) {
        return Optional.ofNullable(decimal).orElse(BigDecimal.ZERO).multiply(new BigDecimal(100)).intValue();
    }

    @Override
    public void process(JSONObject jsonObject) {

    }

}