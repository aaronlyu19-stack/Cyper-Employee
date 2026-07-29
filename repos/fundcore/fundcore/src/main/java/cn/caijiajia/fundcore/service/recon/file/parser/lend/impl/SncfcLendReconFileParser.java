package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.*;

/**
 * Created by huangshimin on 2022-04-20.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.SNCFC)
public class SncfcLendReconFileParser implements ILendReconFileParser {


    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> jsonObjects = new ArrayList<>();

        try {
            String[] strArr = fileStr.split("\\|");
            if ("S".equals(strArr[10])) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(TRANS_ID, strArr[2]);
                jsonObject.put(RECON_TYPE, reconContext.getReconType());
                jsonObject.put(TRANS_DATE, strArr[6]);
                jsonObject.put(TRANS_AMT, strArr[7]);
                jsonObject.put(TRANS_STATUS, TransResultStatus.SUCCESS);
                jsonObject.put(ORIGIN_DATA, fileStr);
                jsonObjects.add(jsonObject);
            }
        } catch (Exception e) {
            log.warn("解析苏宁消金还款对账文件失败", e);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, String.format("解析苏宁消金对账文件内容失败：%s", fileStr));
        }
        return jsonObjects;
    }

    /**
     * 判断是否为头部或尾部
     *
     * @param curLine
     * @return
     */
    @Override
    public boolean isHeadOrTail(String curLine) {
        List<String> stringList = Splitter.on("|").splitToList(curLine);
        if (stringList.size() == 2) {
            return true;
        }
        return false;
    }
}
