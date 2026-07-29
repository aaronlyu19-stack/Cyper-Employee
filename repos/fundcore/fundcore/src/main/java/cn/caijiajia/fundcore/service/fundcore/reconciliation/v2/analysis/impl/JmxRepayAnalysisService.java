package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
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
 * @Description: 金美信还款对账解析
 * @Author: zhanghua
 * @CreateDate: 2019-08-26 14:52
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-08-26 14:52
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service(value = "jmxRepayAnalysisService")
public class JmxRepayAnalysisService implements IAnalysisService {

    /**
     * 对金美信对账文件进行解析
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
                if (!Strings.isNullOrEmpty(str)) {
                    String[] context = str.split("\\|\\+\\|");
                    //总金额
                    BigDecimal totalAmount = new BigDecimal(context[5]);
                    BigDecimal priciple = new BigDecimal(context[6]);
                    BigDecimal interestAmount = new BigDecimal(context[7]);
                    BigDecimal totalAmountFen = totalAmount.multiply(new BigDecimal("100"));
                    // 申请日
                    String applyDtr = DateUtils.stringToString(context[8], DateStyle.YYYY_MM_DD);
                    String repayType = context[3];
                    if (priciple.compareTo(totalAmount) == 0) {
                        totalAmountFen = (totalAmount.add(interestAmount)).multiply(new BigDecimal("100"));
                    }
                    String stage = repayType.equals("0") ? context[4] : context[4] + ",0";
                    RepayReconInfo reconInfo = RepayReconInfo.builder()
                            .reconType(ReconType.REPAY.toString())
                            // 外部流水号--对应hb流水号
                            .transId(context[1])
                            // 借款金额，分
                            .transAmt(totalAmountFen)
                            .stage(stage)
                            // 放款结果
                            .transStatus(TransResultStatus.SUCCESS)
                            // 申请日
                            .transDate(applyDtr)
                            .originData(str)
                            .build();
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(reconInfo)));
                }
            }
            log.info("JMX还款对账明细{}", JSONObject.toJSONString(list));
            return list;
        } catch (Exception e) {
            log.warn("对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

}
