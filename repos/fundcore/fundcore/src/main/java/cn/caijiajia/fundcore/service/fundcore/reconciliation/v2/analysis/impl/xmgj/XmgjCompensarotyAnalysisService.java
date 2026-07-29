package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xmgj;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.MarginReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 厦门国际代偿对账文件解析
 */
@Slf4j
@Service(value = "xmgjbankCompensatoryAnalysisService")
public class XmgjCompensarotyAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try(Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    String[] context = str.split("\\|");
                    //应还款时间
                    String transDt = DateUtils.stringToString(context[3], DateStyle.YYYY_MM_DD);
                    if ("S".equals(context[7]) && "E".equals(context[1])){
                        MarginReconInfo marginReconInfo = MarginReconInfo.builder()
                                .transStatus(TransResultStatus.SUCCESS)
                                .transId(context[0])
                                .stage(Integer.parseInt(context[2]))
                                .reconType(ReconType.MARGIN.toString())
                                .transAmt(new BigDecimal(context[4]))
                                .actualRepaidPrincipal(new BigDecimal(context[5]).intValue())
                                .actualRepaidInterest(StringUtils.isEmpty(context[6]) ? 0 : new BigDecimal(context[6]).intValue())
                                .transDate(transDt)
                                .originData(str)
                                .build();
                        marginReconInfo.setActualRepaidPenalty(marginReconInfo.getTransAmt().subtract(new BigDecimal(IntegerMathUtil.add(marginReconInfo.getActualRepaidPrincipal(),marginReconInfo.getActualRepaidInterest()))).intValue());
                        list.add(JSONObject.parseObject(JSONObject.toJSONString(marginReconInfo)));
                    }
                }
            }
            return list;
        }catch (Exception e){
            log.warn("厦门国际代偿对账文件解析失败",e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
