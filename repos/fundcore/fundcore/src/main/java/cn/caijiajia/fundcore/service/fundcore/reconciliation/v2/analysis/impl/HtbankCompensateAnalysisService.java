package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**

* @Description:    华通银行代偿文件解析

* @Author:         zhanghua

* @CreateDate:     2019/11/27 2:21 下午

* @UpdateUser:     zhanghua

* @UpdateDate:     2019/11/27 2:21 下午

* @UpdateRemark:

* @Version:        1.0

*/
@Slf4j
@Service(value = "htbankCompensateAnalysisService")
public class HtbankCompensateAnalysisService implements IAnalysisService {

    /**
     * 华通代偿文件解析
     *
     * @param fileStr
     * @param type
     * @return
     */
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        Scanner in = null;

        try {
            List<JSONObject> list = new ArrayList<>();
            in = new Scanner(fileStr.trim());
            while (in.hasNextLine()) {
                String str = in.nextLine();
                String[] dataStr = str.split("\\|");
                JSONObject marginFile = new JSONObject();
                marginFile.put("loanNo", dataStr[1]);
                marginFile.put("stageNo", dataStr[7]);
                marginFile.put("marginAmt", dataStr[3]);
                marginFile.put("marginDate", dataStr[2]);
                marginFile.put("interest",dataStr[6]);
                marginFile.put("result", new BigDecimal(dataStr[3]).compareTo(BigDecimal.ZERO) > 0 ? "00000" : "00001");
                marginFile.put("originData",str);
                marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, MoneyUtil.yuan2Fen(dataStr[4]));
                marginFile.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, MoneyUtil.yuan2Fen(dataStr[5]));
                marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, MoneyUtil.yuan2Fen(dataStr[6]));
                list.add(marginFile);
            }
            return list;
        } catch (Exception e) {
            log.warn("代偿文件解析失败:", e);
            throw new cn.caijiajia.framework.exceptions.CjjServerException(ErrorResponse.FILE_ERR_CODE,
                    ErrorResponse.FILE_ERR_MSG);
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }
}
