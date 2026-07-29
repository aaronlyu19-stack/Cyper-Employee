package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.shtrust;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Slf4j
@Service(value = "shtrustRepayAnalysisService")
public class ShtrustRepayAnalysisService implements IAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 国投还款对账文件进行解析
     *
     * @param fileStr
     * @param type
     * @return
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> lists = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String curLine = scanner.nextLine();
                List<String> strs = Splitter.on("|").splitToList(curLine);
                if ("0".equals(strs.get(12))) {
                    continue;
                }
                String transDt = DateUtils.stringToString(strs.get(5), DateStyle.YYYY_MM_DD);
                StageOrder stageOrder = stageOrderService.getStageOrderByTransSerial(strs.get(1));
                if (stageOrder == null) {
                    continue;
                }
                RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                        .transStatus(TransResultStatus.SUCCESS)
                        .transId(stageOrder.getLoanReceiptNo())
                        .repayNo(strs.get(0))
                        .reconType(ReconType.REPAY.toString())
                        .transAmt(new BigDecimal(MoneyUtil.yuan2Fen(new BigDecimal(strs.get(6)))))
                        .actualRepaidPrincipal(MoneyUtil.yuan2Fen(strs.get(7)))
                        .actualRepaidInterest(MoneyUtil.yuan2Fen(strs.get(8)))
                        .actualRepaidPenalty(MoneyUtil.yuan2Fen(strs.get(9)))
                        .actualRepaidBreachEarlySettle(MoneyUtil.yuan2Fen(strs.get(16)) + MoneyUtil.yuan2Fen(strs.get(13)))
                        .reduAmount(IntegerMathUtil.add(MoneyUtil.yuan2Fen(strs.get(10)),MoneyUtil.yuan2Fen(strs.get(14))))
                        .transDate(transDt)
                        .originData(curLine)
                        .build();
                lists.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
            }
            return lists;
        } catch (Exception e) {
            log.warn("上海信托还款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
