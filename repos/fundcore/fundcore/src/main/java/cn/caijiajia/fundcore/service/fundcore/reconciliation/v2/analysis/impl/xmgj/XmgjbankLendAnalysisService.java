package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xmgj;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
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
 * @Description: 厦门国际放款对账文件解析
 * @Author: zhanghua
 * @CreateDate: 2020/11/6 6:55 下午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2020/11/6 6:55 下午
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service(value = "xmgjbankLoanAnalysisService")
public class XmgjbankLendAnalysisService implements IAnalysisService {

    /**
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
                    String status = context[6];
                    LendReconInfo reconInfo = LendReconInfo.builder()
                            // 对账类型
                            .reconType(ReconType.LOAN.toString())
                            // 交易状态
                            .transStatus("S".equalsIgnoreCase(status) ? TransResultStatus.SUCCESS :
                                    ("F".equalsIgnoreCase(status) ? TransResultStatus.FAILED : TransResultStatus.UNKNOWN))
                            // 借据号
                            .transId(context[0])
                            // 放款金额
                            .transAmt(new BigDecimal(context[3]))
                            .transDate(context[2])
                            .originData(str)
                            .build();
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(reconInfo)));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
