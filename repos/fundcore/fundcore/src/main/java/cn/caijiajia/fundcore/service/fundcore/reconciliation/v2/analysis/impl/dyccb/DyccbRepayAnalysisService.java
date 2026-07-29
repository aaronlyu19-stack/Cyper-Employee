package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.dyccb;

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
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * 锡商银行还款对账文件解析
 *
 * @Author 胡彪
 * @Date 2019-07-30 14:10
 * @Version 1.0
 **/
@Slf4j
@Service(value = "dyccbRepayAnalysisService")
public class DyccbRepayAnalysisService implements IAnalysisService {

    private static final List<String> NOT_REPAY_RECON_MODE = Arrays.asList("4", "5");
    /**
     * @param fileStr
     * @param type
     * @return
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str) && str.startsWith("D")) {
                    String[] context = str.split("\\|");

                    //只处理成功的
                    if ("S".equals(context[14]) && !NOT_REPAY_RECON_MODE.contains(context[13])) {
                        String transDt = DateUtils.stringToString(context[6], DateStyle.YYYY_MM_DD);

                        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                                .transStatus(TransResultStatus.SUCCESS)
                                .transId(context[2])
                                .repayNo(context[4])
                                .stage(context[5])
                                .repayMode(context[13].equals("1") ? "N" : "S")
                                .reconType(ReconType.REPAY.toString())
                                .transAmt(new BigDecimal(MoneyUtil.yuan2Fen(new BigDecimal(context[7]))))
                                .actualRepaidPrincipal(MoneyUtil.yuan2Fen(context[8]))
                                .actualRepaidInterest(MoneyUtil.yuan2Fen(context[9]))
                                .actualRepaidPenalty(MoneyUtil.yuan2Fen(context[10]))
                                .actualRepaidFee(MoneyUtil.yuan2Fen(context[11]))
                                .transDate(transDt)
                                .originData(str)
                                .build();
                        list.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
                    }


                }
            }
            return list;
        } catch (Exception e) {
            log.warn("对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
