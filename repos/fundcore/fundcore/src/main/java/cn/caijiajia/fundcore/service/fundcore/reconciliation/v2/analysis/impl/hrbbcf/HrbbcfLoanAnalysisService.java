package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.hrbbcf;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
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
 * @Description 哈银放款对账文件解析
 * @Author zhuangyusong
 * @Date 2020/4/23 4:26 下午
 **/

@Slf4j
@Service
public class HrbbcfLoanAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {

        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
//                    hrbbcf2020050700000000194@!@CI418274933615362560@!@吴松松@!@0@!@370102198903075555@!@9@!@S@!@@!@20200507@!@20210605@!@180048@!@156@!@02@!@M@!@6@!@3@!@S@!@0@!@@!@6217001355556655545@!@吴松松@!@0@!@OTH@!@0.0000@!@PAY20200507643@!@2020-05-07 16:46:03@!@20201205
//                    180048
//                    20200507
//                    S
//                    hrbbcf2020050700000000194
                    String[] context = str.split("@!@");
                        // 借款金额
                        BigDecimal amount = new BigDecimal(context[10]);
                        // 放款日
                        String applyDtr = DateUtils.stringToString(context[8], DateStyle.YYYY_MM_DD);
                        // 放款结果
                        String lendStatus = context[16];
                        TransResultStatus status;
                        if ("S".equals(lendStatus)) {
                            status = TransResultStatus.SUCCESS;
                        } else if ("F".equals(lendStatus)) {
                            status = TransResultStatus.FAILED;
                        } else {
                            status = TransResultStatus.PROCESSING;
                        }
                        LendReconInfo reconInfo = LendReconInfo.builder()
                                .reconType(ReconType.LOAN.toString())
                                // 借据号--对应hb借据号
                                .transId(context[0])
                                // 借款金额，分
                                .transAmt(amount)
                                // 放款结果
                                .transStatus(status)
                                // 申请日
                                .transDate(applyDtr)
                                .originData(str)
                                .build();
                        list.add(JSONObject.parseObject(JSONObject.toJSONString(reconInfo)));

                }
            }
            return list;
        } catch (Exception e) {
            log.warn("哈银消金放款对账文件解析失败,fileStr:{}",fileStr, e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
