package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.syxj;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Slf4j
@Service(value = "syxjRepayAnalysisService")
public class SyxjRepayAnalysisService implements IAnalysisService {
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.warn("syxj对账文件解析-{}数据:{}", type, fileStr);
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            int lineCount = 0;
            String transDate = null;
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    /**
                     * 第一行是汇总信息，需单独处理
                     */
                    if (lineCount == 0) {
                        String[] headResultList = str.split("\\|");
                        if (headResultList != null && headResultList.length > 0) {
                            if (headResultList[1] != null) {
                                transDate = headResultList[1];
                            } else {
                                transDate = DateUtils.dateToString(DateTime.now().plusDays(1).withTimeAtStartOfDay().toDate(), DateStyle.YYYY_MM_DD.getValue());
                            }

                        }
                        lineCount++;
                    }

                    /**
                     * 第二行是空行，需过滤
                     */
                    if (lineCount == 1) {
                        lineCount++;
                        continue;
                    }
                    String[] resultList = str.split("\\|");
                    TransResultStatus status = TransResultStatus.SUCCESS;
                    String transId = resultList[2] == null ? "" : resultList[2];
                    String stageNo = resultList[4] == null ? "" : resultList[4];
                    String repayNo = resultList[1] == null ? "" : resultList[1];
                    String transAmt = resultList[5] == null ? "0" : resultList[5];
                    String repayType = resultList[11] == null ? "" : resultList[11];
                    String dcMark = resultList[13] == null ? "" : resultList[13];

                    String repayMode = "N";
                    if (dcMark.equals("DC")) {
                        repayMode = "E";
                    }
                    RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                            .transStatus(status)
                            .transId(transId)
                            .repayNo(repayNo)
                            .reconType(ReconType.REPAY.toString())
                            .transAmt(new BigDecimal(transAmt).multiply(BigDecimal.valueOf(100)))
                            .transDate(transDate)
                            .originData(str)
                            .repayMode(repayMode)
                            .stage(stageNo)
                            .actualRepaidPrincipal(MoneyUtil.yuan2Fen(resultList[7]))
                            .actualRepaidInterest(MoneyUtil.yuan2Fen(resultList[8]))
                            .actualRepaidPenalty(MoneyUtil.yuan2Fen(resultList[9]))
                            .actualRepaidFee(MoneyUtil.yuan2Fen(resultList[10]))
                            .build();
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
                }
            }

            return list;
        } catch (Exception e) {
            log.warn("还款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
