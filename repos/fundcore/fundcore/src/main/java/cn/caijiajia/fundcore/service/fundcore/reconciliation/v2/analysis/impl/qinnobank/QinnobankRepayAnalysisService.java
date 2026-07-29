package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.qinnobank;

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
@Service(value = "qinnobankRepayAnalysisService")
public class QinnobankRepayAnalysisService implements IAnalysisService {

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
                if (!Strings.isNullOrEmpty(str)) {
                    String[] context = str.split(",");

                    String repayMode = getRepayMode(context[5]);
                    //不需要代偿数据
                    if(!"E".equals(repayMode)){
                        String transDt = DateUtils.stringToString(context[3], DateStyle.YYYYMMDD);

                        RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                                .transStatus(TransResultStatus.SUCCESS)
                                .transId(context[0])
                                .repayNo(context[2])
                                .repayMode(repayMode)
                                .stage(Integer.valueOf(context[6]) + 1 + "")
                                .reconType(ReconType.REPAY.toString())
                                .transAmt(new BigDecimal(MoneyUtil.yuan2Fen(new BigDecimal(context[4]))))
                                .totalAmount(new BigDecimal(MoneyUtil.yuan2Fen(new BigDecimal(context[4]))))
                                .actualRepaidPrincipal(MoneyUtil.yuan2Fen(context[7]))
                                .actualRepaidInterest(MoneyUtil.yuan2Fen(context[8]))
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

    private String getRepayMode(String type) {
        switch (type) {
            case "advance":
                return "S";
            case "compensate":
                return "E";
            default:
                return "N";
        }
    }
}
