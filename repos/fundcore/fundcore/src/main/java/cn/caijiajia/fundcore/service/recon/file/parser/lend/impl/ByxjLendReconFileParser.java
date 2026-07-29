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
import static cn.caijiajia.bankgateway.common.constant.ReconConstants.ORIGIN_DATA;

/**
 * Created by huangshimin on 2022-06-13.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.BYXJ)
public class ByxjLendReconFileParser implements ILendReconFileParser {

    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> jsonObjects = new ArrayList<>();

        try {
            String[] strArr = fileStr.split("\\|");
            if ("S".equals(strArr[7])) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(TRANS_ID, strArr[0]);
                jsonObject.put(RECON_TYPE, reconContext.getReconType());
                jsonObject.put(TRANS_DATE, strArr[3]);
                jsonObject.put(TRANS_AMT, strArr[4]);
                jsonObject.put(TRANS_STATUS, TransResultStatus.SUCCESS);
                jsonObject.put(ORIGIN_DATA, fileStr);
                jsonObjects.add(jsonObject);
            }
        } catch (Exception e) {
            log.warn("解析北银消金还款对账文件失败", e);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, String.format("解析北银消金对账文件内容失败：%s", fileStr));
        }
        return jsonObjects;
    }
}
