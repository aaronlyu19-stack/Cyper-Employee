package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xishbank;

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
@Service(value = "xishbankCompensatoryAnalysisService")
public class XishbankCompensatoryAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    String[] context = str.split("@\\|@");

                    //银行代偿失败的不处理
                    if (!"0".equals(context[11])) {
                        continue;
                    }

                    MarginReconInfo marginReconInfo = MarginReconInfo.builder().transStatus(TransResultStatus.SUCCESS)
                            .transId(context[1])
                            .reconType(ReconType.MARGIN.toString())
                            .transAmt(new BigDecimal(MoneyUtil.yuan2Fen(new BigDecimal(context[5]))))
                            .transDate(DateFormatUtils.format(DateUtils.addDays(new Date(), -1), DateStyle.YYYYMMDD.getValue()))
                            .originData(str)
                            .stage(new Integer(context[3]))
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
