package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.zafr;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisProcessService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;

@Service
@Slf4j
public class ZafrSyncStagePlanAnalysisService implements IAnalysisProcessService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private Configs configs;

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> list = new ArrayList<>();
        if (StringUtils.isBlank(fileStr)) {
            return null;
        }
        log.info("众安分润获取还款计划信息，文件:{}", fileStr);
        StringBuilder fileContent = new StringBuilder();
        String date = DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD);
        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                String file = scanner.nextLine();
                if (!Strings.isNullOrEmpty(file)) {
                    String[] resultList = file.split(",");
                    StageOrder stageOrder = stageOrderService.getStageOrderByTransSerial(resultList[1]);
                    if (stageOrder != null) {
                        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrder.getStageOrderNo(), Integer.parseInt(resultList[4]));
                        String palnRepayTime = "";
                        if (stagePlan != null && stagePlan.getFundRepaidTime() != null) {
                            palnRepayTime = DateUtils.dateToString(stagePlan.getFundRepaidTime(), DateStyle.YYYYMMDD);
                        }
                        //本金
                        Integer principal = resultList[6] == null ? 0 : MoneyUtil.yuan2Fen(resultList[6]);
                        //利息
                        Integer interest = resultList[7] == null ? 0 : MoneyUtil.yuan2Fen(resultList[7]);
                        //担保费
                        Integer warrantyFee = resultList[8] == null ? 0 : MoneyUtil.yuan2Fen(resultList[8]);
                        //罚息
                        Integer damageFee = resultList[9] == null ? 0 : MoneyUtil.yuan2Fen(resultList[9]);
                        //违约金(逾期)
                        Integer breachOverdue = resultList[10] == null ? 0 : MoneyUtil.yuan2Fen(resultList[10]);
                        //违约金(提前结清)
                        Integer breachEarlySettle = resultList[11] == null ? 0 : MoneyUtil.yuan2Fen(resultList[11]);
                        Integer breach = breachOverdue + breachEarlySettle;
                        //总金额
                        Integer totalAmount = principal + interest + damageFee + warrantyFee + breach;

                        //已还本金
                        Integer relPrincipal = resultList[15] == null ? 0 : MoneyUtil.yuan2Fen(resultList[15]);
                        //已还利息
                        Integer relInterest = resultList[16] == null ? 0 : MoneyUtil.yuan2Fen(resultList[16]);
                        //已还担保费
                        Integer relWarrantyFee = resultList[17] == null ? 0 : MoneyUtil.yuan2Fen(resultList[17]);
                        //已还罚息
                        Integer relDamageFee = resultList[18] == null ? 0 : MoneyUtil.yuan2Fen(resultList[18]);
                        //已还违约金(逾期)
                        Integer relBreachOverdue = resultList[19] == null ? 0 : MoneyUtil.yuan2Fen(resultList[19]);
                        //已还违约金(提前结清)
                        Integer relBreachEarlySettle = resultList[20] == null ? 0 : MoneyUtil.yuan2Fen(resultList[20]);
                        Integer relBreach = relBreachOverdue + relBreachEarlySettle;
                        //已还总金额
                        Integer relTotalAmount = relPrincipal + relInterest + relDamageFee + relWarrantyFee + relBreach;
                        String StagePalnStatus = getPalnStatus(resultList[2]);
                        if (StagePlanStatusEnum.PAY_OFF.toString().equals(StagePalnStatus)) {
                            principal = relPrincipal;
                            interest = relInterest;
                            warrantyFee = relWarrantyFee;
                            damageFee = relDamageFee;
                            breach = relBreach;
                            totalAmount = relTotalAmount;
                        }

                        // 订单号|分期号｜订单状态｜分期状态｜应还款日｜结清日期｜应还金额｜应还本金｜应还利息｜应还罚息｜应还费用金额｜应还违约金|应还提前结清手续费｜已还本金｜已还利息｜已还罚息｜已还费用金额｜已还违约金｜已还提前结清手续费
                        fileContent.append(stageOrder.getStageOrderNo())
                                .append(SPLIT_SYMBOL_2)
                                .append(resultList[4])
                                .append(SPLIT_SYMBOL_2)
                                .append(stageOrder.getFundStatus())
                                .append(SPLIT_SYMBOL_2)
                                .append(StagePalnStatus)
                                .append(SPLIT_SYMBOL_2)
                                .append(StringUtils.isNotEmpty(resultList[3]) ? resultList[3].replace("-", "") : "")
                                .append(SPLIT_SYMBOL_2)
                                .append(palnRepayTime)
                                .append(SPLIT_SYMBOL_2)
                                .append(totalAmount)
                                .append(SPLIT_SYMBOL_2)
                                .append(principal)
                                .append(SPLIT_SYMBOL_2)
                                .append(interest)
                                .append(SPLIT_SYMBOL_2)
                                .append(damageFee)
                                .append(SPLIT_SYMBOL_2)
                                .append(warrantyFee)
                                .append(SPLIT_SYMBOL_2)
                                .append(0)
                                .append(SPLIT_SYMBOL_2)
                                .append(breach)
                                .append(SPLIT_SYMBOL_2)
                                .append(relPrincipal)
                                .append(SPLIT_SYMBOL_2)
                                .append(relInterest)
                                .append(SPLIT_SYMBOL_2)
                                .append(relDamageFee)
                                .append(SPLIT_SYMBOL_2)
                                .append(relWarrantyFee)
                                .append(SPLIT_SYMBOL_2)
                                .append(0)
                                .append(SPLIT_SYMBOL_2)
                                .append(relBreach)
                                .append(CommonConstant.LINE_SEPERATOR);
                    }
                }
            }
            log.info("还款计划信息fileContent:{}", fileContent);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("fileContent", fileContent);
            list.add(jsonObject);
            //上传文件
            updatePlanFile(fileContent.toString(), date);
        } catch (Exception e) {
            log.warn("还款计划文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
        return list;
    }

    private String getPalnStatus(String psStatus) {
        if (StringUtils.isNotEmpty(psStatus) && psStatus.equals("3")) {
            return StagePlanStatusEnum.PAY_OFF.toString();
        }
        return StagePlanStatusEnum.LENDING.toString();
    }

    private void updatePlanFile(String content, String date) {
        // 上传文件流 SHUHE/loancorejob/data/zafr/daySettle/sysStagePlan_yyyymmdd
        StringBuilder fileNameBuilder = new StringBuilder();
        String filePath = configs.getBankProperties().get(BankEnum.ZAFR.toString()).get("sysPlanFilePath").toString();
        String fileName = configs.getBankProperties().get(BankEnum.ZAFR.toString()).get("sysPlanFileNamePrefix").toString() + date;
        fileNameBuilder.append(filePath).append(fileName);
        if (!s3FileTransferService.uploadStrings(fileNameBuilder.toString(),
                ReconciliationConstant.TYPE_SYNC_STAGE_PLAN, content)) {
            log.warn("planfile上传S3失败:{}", fileNameBuilder);
        } else {
            log.info("planfile上传S3成功:{}", fileNameBuilder);
        }
    }

    @Override
    public void process(JSONObject jsonObject) {

    }

}
