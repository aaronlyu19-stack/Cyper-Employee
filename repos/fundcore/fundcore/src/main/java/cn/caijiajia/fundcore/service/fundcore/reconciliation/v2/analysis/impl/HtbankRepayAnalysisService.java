package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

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

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * @Description: 华通银行还款对账
 * @Author: zhanghua
 * @CreateDate: 2019/11/22 10:19 上午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/11/22 10:19 上午
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service(value = "htbankRepayAnalysisService")
public class HtbankRepayAnalysisService implements IAnalysisService {

    /**
     * 华通还款对账文件解析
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
                    String[] context = str.split("\\|");
                    // 申请日
                    String applyDtr = DateUtils.stringToString(context[4], DateStyle.YYYY_MM_DD);
                    RepayReconInfo reconInfo = RepayReconInfo.builder()
                            .reconType(context[2].equals("00") ? ReconType.REPAY.toString() : ReconType.MARGIN.toString())
                            // 外部流水号--对应hb流水号
                            .transId(context[1])
                            // 借款金额，分
                            .transAmt(MoneyUtil.yuan2FenDecimal(context[5]))
                            // 放款结果
                            .transStatus(context[2].equals("00") ? TransResultStatus.SUCCESS : TransResultStatus.FAILED)
                            // 申请日
                            .transDate(applyDtr)
                            .stage(context.length >= 10 ? context[9] : null)
                            .originData(str)
                            .actualRepaidPrincipal(MoneyUtil.yuan2Fen(context[6]))
                            .actualRepaidInterest(MoneyUtil.yuan2Fen(context[7]))
                            .actualRepaidPenalty(MoneyUtil.yuan2Fen(context[8]))
                            .build();
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(reconInfo)));
                }
            }
            log.info("htbankRepay还款内容{}", JSONObject.toJSONString(list));
            return list;
        } catch (Exception e) {
            log.warn("对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }

}
