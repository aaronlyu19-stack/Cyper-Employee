package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.dyccb;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.MarginReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

/**
 * 锡商代偿对账文件解析
 *
 * @Author wangjingyuan
 * @Date 2019-07-30 14:10
 * @Version 1.0
 **/
@Slf4j
@Service(value = "dyccbCompensatoryAnalysisService")
public class DyccbCompensatoryAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)&&str.startsWith("D")) {
                    String[] context = str.split("\\|");

                    //银行代偿失败的不处理
                    if (!"S".equalsIgnoreCase(context[12])) {
                        continue;
                    }

                    MarginReconInfo marginReconInfo = MarginReconInfo.builder().transStatus(TransResultStatus.SUCCESS)
                            .transId(context[2])
                            .reconType(ReconType.MARGIN.toString())
                            .transAmt(new BigDecimal(MoneyUtil.yuan2Fen(new BigDecimal(context[6]))))
                            .actualRepaidPrincipal(MoneyUtil.yuan2Fen(context[10]))
                            .actualRepaidInterest(MoneyUtil.yuan2Fen(context[7]))
                            .actualRepaidPenalty(MoneyUtil.yuan2Fen(context[8]))
                            .actualRepaidFee(MoneyUtil.yuan2Fen(context[9]))
                            .transDate(context[11])
                            .originData(str)
                            .stage(new Integer(context[5]))
                            .build();

                    list.add(JSONObject.parseObject(JSONObject.toJSONString(marginReconInfo)));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
