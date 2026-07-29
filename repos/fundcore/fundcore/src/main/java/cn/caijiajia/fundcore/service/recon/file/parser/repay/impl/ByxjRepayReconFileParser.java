package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by huangshimin on 2022-06-21.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.BYXJ)
public class ByxjRepayReconFileParser extends AbstractClearingRepayReconHandler {

    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> objects = new ArrayList<>();
        try {
            String[] strArr = fileStr.split("\\|");
            if (!"E".equals(strArr[3])) {
                RepayReconInfo param = RepayReconInfo.builder()
                        .transId(strArr[0])
                        .reconType(ReconType.REPAY.name())
                        .stage(strArr[4])
                        .transDate(strArr[5])
                        .totalAmount(new BigDecimal(strArr[6]))
                        .transStatus("S".equals(strArr[10]) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED)
                        .actualRepaidPrincipal(Integer.valueOf(strArr[7]))
                        .actualRepaidInterest(Integer.valueOf(strArr[8]))
                        .originData(fileStr)
                        .build();
                objects.add(JSONObject.parseObject(JSONObject.toJSONString(param)));
            }
        } catch (Exception e) {
            log.warn("苏宁还款对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }

        return objects;
    }
}
