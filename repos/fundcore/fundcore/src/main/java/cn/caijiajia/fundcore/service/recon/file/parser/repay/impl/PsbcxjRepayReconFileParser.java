package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by huangshimin on 2021-01-26.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.PSBCXJ)
public class PsbcxjRepayReconFileParser implements IRepayReconFileParser {
    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> objects = new ArrayList<>();
        try {
            List<String> stringList = Splitter.on("|").splitToList(fileStr);

            String loanNo = stringList.get(4);
            String stageNo = stringList.get(5);
            String repayDate = stringList.get(6).replace("-","");
            BigDecimal repayAmt = new BigDecimal(stringList.get(7)).multiply(BigDecimal.valueOf(100));

            RepayReconInfo param = RepayReconInfo.builder()
                    .transId(loanNo)
                    .reconType(ReconType.REPAY.name())
                    .stage(stageNo)
                    .transDate(repayDate)
                    .totalAmount(repayAmt)
                    .transStatus(TransResultStatus.SUCCESS)
                    .originData(fileStr)
                    .build();
            objects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            return objects;
        } catch (Exception e) {
            log.warn("解析中邮还款对账文件失败", e);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, String.format("解析中邮还款对账文件内容失败：%s", fileStr));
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
