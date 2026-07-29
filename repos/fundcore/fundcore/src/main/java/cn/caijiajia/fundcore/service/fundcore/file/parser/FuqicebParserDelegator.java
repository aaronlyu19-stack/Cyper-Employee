package cn.caijiajia.fundcore.service.fundcore.file.parser;

import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Created by wangzhiwei on 2020/1/16.
 */
@Slf4j
@Service
public class FuqicebParserDelegator implements IFileParserDelegator {
    @Override
    public List<String> parseFile(String fileStr) {
        Scanner in = null;
        try {
            List<String> list = new ArrayList<>();
            in = new Scanner(fileStr.trim());
            while (in.hasNextLine()) {
                String str = in.nextLine();
                String[] dataStr = str.split("\\|\\+\\|");
                if (dataStr[6].equals("1")) {
                    JSONObject batchFile = new JSONObject();
                    batchFile.put("loanReceiptNo", dataStr[0]);
                    batchFile.put("serialNo", dataStr[1]);
                    batchFile.put("transSerial", dataStr[2]);
                    batchFile.put("claimAmt", dataStr[3]);
                    batchFile.put("actualClaimAmt", dataStr[4]);
                    batchFile.put("repayDate", dataStr[5]);
                    list.add(JSONObject.toJSONString(batchFile));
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
        return BankEnum.FUQICEB.toString();
    }
}
