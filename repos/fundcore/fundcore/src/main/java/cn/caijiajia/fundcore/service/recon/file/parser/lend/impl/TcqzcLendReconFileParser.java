package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.*;

/**
 * Created by huangshimin on 2021-03-15.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.TCQZC)
public class TcqzcLendReconFileParser implements ILendReconFileParser {


    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> objects = new ArrayList<>();
        try {
            JSONObject json = JSONObject.parseObject(fileStr);

            String loanNo = json.getString("loanNo");
            Integer lendAmount = json.getInteger("principle");
            String lendDate = json.getString("bizDate").replace("-", "");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put(TRANS_ID, loanNo);
            jsonObject.put(RECON_TYPE, reconContext.getReconType());
            jsonObject.put(TRANS_DATE, lendDate);
            jsonObject.put(TRANS_AMT, lendAmount);
            jsonObject.put(TRANS_STATUS, TransResultStatus.SUCCESS);
            jsonObject.put(ORIGIN_DATA, fileStr);
            objects.add(jsonObject);
            return objects;
        } catch (Exception e) {
            log.warn("解析同程放款对账文件失败", e);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, String.format("解析同程放款对账文件内容失败：%s", fileStr));
        }
    }


    /**
     * 判断是否为头部或尾部
     *
     * @param curLine
     * @return
     */
    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
