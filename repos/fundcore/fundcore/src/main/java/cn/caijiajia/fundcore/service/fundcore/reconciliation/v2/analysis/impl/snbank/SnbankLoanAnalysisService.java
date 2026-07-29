package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.snbank;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Slf4j
@Service(value = "snbankLoanAnalysisService")
public class SnbankLoanAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    List<String> format = Lists.newArrayList(Splitter.on("|").split(str));
                    if (format.size() == 2){
                        continue;
                    }
                    if (StringUtils.equals("0", format.get(5))){
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put(ReconConstants.TRANS_ID, format.get(0)); //资方订单号
                        jsonObject.put(ReconConstants.TRANS_DATE, format.get(2));
                        jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(format.get(3)).multiply(new BigDecimal(100)));
                        jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
                        jsonObject.put(ReconConstants.RECON_TYPE, ReconType.LOAN.toString());
                        jsonObject.put(ReconConstants.ORIGIN_DATA, str);
                        list.add(jsonObject);
                    }
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("苏宁银行对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
