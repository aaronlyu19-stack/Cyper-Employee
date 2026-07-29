package cn.caijiajia.fundcore.service.fundcore.file.parser;

import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.log4j.Log4j;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
@Service
@Slf4j
public class FuqiHxbParserDelegator implements IFileParserDelegator {
    @Override
    public List<String> parseFile(String fileStr) {
        Scanner in = null;
        try {
            List<String> list = new ArrayList<>();
            in = new Scanner(fileStr.trim());
            while (in.hasNextLine()) {
                String str = in.nextLine();
                String[] dataStr = str.split("\\|");
                if("D".equals(dataStr[0])){
                    if("1".equals(dataStr[7])){
                        JSONObject batchFile = new JSONObject();
                        batchFile.put("loanReceiptNo", dataStr[1]);
                        batchFile.put("serialNo", dataStr[2]);
                        batchFile.put("transSerial", dataStr[2]);
                        batchFile.put("claimAmt", dataStr[4]);
                        batchFile.put("actualClaimAmt", dataStr[5]);
                        batchFile.put("repayDate", dataStr[3]);
                        list.add(JSONObject.toJSONString(batchFile));
                    }else {
                        log.warn("理赔结果失败 文件格式内容={}",str);
                    }
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("理赔文件解析失败:", e);
            throw new cn.caijiajia.framework.exceptions.CjjServerException(ErrorResponse.FILE_ERR_CODE,
                    ErrorResponse.FILE_ERR_MSG);
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }

    @Override
    public String getBank() {
        return BankEnum.FUQIHXB.toString();
    }
}
