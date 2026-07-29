package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.fmbank;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Slf4j
@Service(value = "fmbankRepayPlanNoAnalysisService")
public class FmBankRepayPlanNoAnalysisService implements IAnalysisService {
    private static final String split = "|";
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.info("fmbank还款分期文件解析-{}数据:{}", type, fileStr);
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            int lineCount = 0;
            String transDate = null;
            while (scanner.hasNextLine()) {
                String curLine = scanner.nextLine();
                if (!Strings.isNullOrEmpty(curLine)) {
                    /**
                     * 第一行是统计信息，过滤掉
                     */
                    if (lineCount == 0) {
                        lineCount++;
                        continue;
                    }

                    List<String> args = Lists.newArrayList(Splitter.on(split).split(curLine));
                    Integer actualPrincipal=new BigDecimal(args.get(3)).multiply(new BigDecimal(100)).intValue();
                    Integer actualInterest=new BigDecimal(args.get(4)).multiply(new BigDecimal(100)).intValue();
                    Integer actualPenalty=new BigDecimal(args.get(5)).multiply(new BigDecimal(100)).intValue();
                    Integer totalAmt=actualPrincipal+actualInterest+actualPenalty;
                    RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                            .transId(args.get(0))
                            .stage(args.get(2))
                            .repayNo(args.get(1))
                            .actualRepaidPrincipal(actualPrincipal) //实还本金
                            .actualRepaidInterest(actualInterest) //实还利息
                            .actualRepaidPenalty(actualPenalty) //实还罚息
                            .totalAmount(new BigDecimal(totalAmt))
                            .transAmt(new BigDecimal(totalAmt))
                            .actualRepaidFee(0)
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