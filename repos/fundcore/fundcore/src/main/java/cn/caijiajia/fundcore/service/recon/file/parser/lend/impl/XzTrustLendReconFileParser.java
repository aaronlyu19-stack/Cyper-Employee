package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.*;

/**
 * Created by huangshimin on 2020-12-29.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.XZTRUST)
public class XzTrustLendReconFileParser implements ILendReconFileParser {


    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> objects = new ArrayList<>();
        try {
            List<String> stringList = Splitter.on("|").splitToList(fileStr);

            String loanNo = stringList.get(0);
            String bizDate = stringList.get(2);
            Integer lendAmt = MoneyUtil.yuan2Fen(new BigDecimal(stringList.get(3)));

            JSONObject jsonObject = new JSONObject();
            jsonObject.put(TRANS_ID, loanNo);
            jsonObject.put(RECON_TYPE, reconContext.getReconType());
            jsonObject.put(TRANS_DATE, bizDate);
            jsonObject.put(TRANS_AMT, lendAmt);
            jsonObject.put(TRANS_STATUS, TransResultStatus.SUCCESS);
            jsonObject.put(ORIGIN_DATA, fileStr);
            objects.add(jsonObject);
            return objects;
        } catch (Exception e) {
            log.warn("解析西藏信托放款对账文件失败", e);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, String.format("解析西藏放款对账文件内容失败：%s", fileStr));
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
        List<String> stringList = Splitter.on("|").splitToList(curLine);
        if (stringList.size() == 2) {
            return true;
        }
        return false;
    }
}
