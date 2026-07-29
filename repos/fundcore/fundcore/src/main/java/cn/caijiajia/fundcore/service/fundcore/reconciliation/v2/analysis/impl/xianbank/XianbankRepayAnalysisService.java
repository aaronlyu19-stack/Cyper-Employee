package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xianbank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Created by huangshimin on 2020-08-21.
 */
@Service
@Slf4j
public class XianbankRepayAnalysisService implements IAnalysisService {

    @Autowired
    private TransLogService  transLogService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> repayFile = new ArrayList<>();

        try(Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                String file = scanner.nextLine();
                if (Strings.isNullOrEmpty(file)) continue;
                try {
                    List<String> fileList = Splitter.on("|&|").splitToList(file);
                    String repayNo = fileList.get(0);
                    String loanNo = fileList.get(2);
                    String realRepayDate = fileList.get(4).replace("/","-");
                    // 还款期次，如果结清为0
                    String stageNo = fileList.get(5);
                    String realRepayAmt = fileList.get(15);
                    BigDecimal repayAmount = new BigDecimal(realRepayAmt).multiply(BigDecimal.valueOf(100));
                    String repayStatus = fileList.get(16);


                    // 是结清的
                    if ("0".equals(stageNo)) {
                        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
                        TransLog transLog = transLogService.selectRepayTransLogBySerialNo(repayNo);
                        stageNo = String.valueOf(transLog.getBeginStage());
                    }

                    RepayReconInfo param = RepayReconInfo.builder()
                            .transId(loanNo)
                            .repayNo(repayNo)
                            .reconType(type)
                            .stage(stageNo)
                            .transDate(realRepayDate)
                            .transAmt(repayAmount)
                            .transStatus(TransResultStatus.SUCCESS)
                            .actualRepaidPrincipal(MoneyUtil.yuan2Fen(fileList.get(8)))
                            .actualRepaidInterest(MoneyUtil.yuan2Fen(fileList.get(10)))
                            .actualRepaidPenalty(MoneyUtil.yuan2Fen(fileList.get(12)) + MoneyUtil.yuan2Fen(fileList.get(14)))
                            .originData(file)
                            .build();
                    repayFile.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
                } catch (Exception e) {
                    log.warn("西安还款对账文件解析失败",e);
                    throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
                }
            }
        }
        return repayFile;
    }
}
