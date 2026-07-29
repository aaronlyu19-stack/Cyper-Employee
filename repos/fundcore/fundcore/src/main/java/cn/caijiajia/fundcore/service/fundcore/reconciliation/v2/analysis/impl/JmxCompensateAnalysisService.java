package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * @Description: 金美信代偿对账解析
 * @Author: zhanghua
 * @CreateDate: 2019-08-26 14:52
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-08-26 14:52
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service(value = "jmxCompensateAnalysisService")
public class JmxCompensateAnalysisService implements IAnalysisService {

    /**
     * 对金美信代偿文件进行解析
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
                String[] dataStr = str.split("\\,");
                JSONObject marginFile = new JSONObject();
                marginFile.put("loanNo", dataStr[1]);
                marginFile.put("stageNo", dataStr[6]);
                marginFile.put("marginAmt", dataStr[7]);
                marginFile.put("marginDate", dataStr[3]);
                marginFile.put("channel", dataStr[5]);
                marginFile.put("interest",dataStr[9]);
                marginFile.put("result", "00000");
                marginFile.put("originData",str);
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
