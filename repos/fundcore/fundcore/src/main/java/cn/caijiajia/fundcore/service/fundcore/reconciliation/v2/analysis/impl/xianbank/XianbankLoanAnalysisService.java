package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xianbank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Strings;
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
public class XianbankLoanAnalysisService implements IAnalysisService {


    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> loanFile = new ArrayList<>();

        try(Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                String file = scanner.nextLine();
                if (Strings.isNullOrEmpty(file)) continue;
                try {
                    List<String> fileList = Splitter.on("|&|").splitToList(file);
                    String loanNo = fileList.get(0);
                    String loanAmount = fileList.get(5);
                    BigDecimal lendAmount = new BigDecimal(loanAmount).multiply(BigDecimal.valueOf(100));
                    String bizDate = fileList.get(6).replace("/","-");
                    String loanStatus = fileList.get(9);

                    RepayReconInfo reconInfo = RepayReconInfo.builder()
                            .transId(loanNo)
                            .reconType(type)
                            .transDate(bizDate)
                            .transAmt(lendAmount)
                            .transStatus("S".equals(loanStatus) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED)
                            .originData(file)
                            .build();
                    loanFile.add(JSONObject.parseObject(JSONObject.toJSONString(reconInfo)));
                } catch (Exception e) {
                    log.warn("西安放款对账文件解析失败",e);
                    throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
                }
            }
        }
        return loanFile;
    }
}
