package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.dyccb;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.AmountUtil;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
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
 * 东营银行放款对账文件解析
 *
 * @Author 胡彪
 * @Date 2019-07-30 14:10
 * @Version 1.0
 **/
@Slf4j
@Service(value = "dyccbLoanAnalysisService")
public class DyccbLendAnalysisService implements IAnalysisService {

    /**
     *
     *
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
                if (!Strings.isNullOrEmpty(str)&&str.startsWith("D")) {
                    String[] context = str.split("\\|");
                    String transDt = DateUtils.stringToString(context[4], DateStyle.YYYY_MM_DD);
                    LendReconInfo reconInfo = LendReconInfo.builder()
                            // 对账类型
                            .reconType(ReconType.LOAN.toString())
                            // 交易状态
                            .transStatus("S".equalsIgnoreCase(context[6]) ? TransResultStatus.SUCCESS :
                                    ("E".equalsIgnoreCase(context[6]) ? TransResultStatus.FAILED : TransResultStatus.UNKNOWN))
                            // 借据号
                            .transId(context[2])
                            // 放款金额
                            .transAmt(new BigDecimal(AmountUtil.yuanToFen(context[5])))
                            .transDate(transDt)
                            .originData(str)
                            .build();
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(reconInfo)));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
