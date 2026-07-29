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
import java.util.Scanner;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.*;

/**
 * Created by huangshimin on 2021-07-21.
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.HAIERCFC, supportBanks = {BankEnum.HAIERCASH})
public class HaiercfcLendReconFileParser implements ILendReconFileParser {


    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        List<JSONObject> jsonObjects = new ArrayList<>();

        try (Scanner scanner = new Scanner(fileStr)) {
            while (scanner.hasNextLine()) {
                String fileLine = scanner.nextLine();

                List<String> stringList = Splitter.on("<#>").splitToList(fileLine);

                String loanNo = stringList.get(4);
                String lendDate = stringList.get(5).substring(0, 8);
                Integer lendAmount = MoneyUtil.yuan2Fen(new BigDecimal(stringList.get(7)));

                // 为了区分海尔分润和海尔助贷
                String loanNoFront = loanNo.substring(0, 10);
                String bankFront = BankEnum.HAIERCASH.name().equals(reconContext.getBank()) ? "HCF-HBRD" : "HCF-HB20";

                if (loanNoFront.startsWith(bankFront)) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put(TRANS_ID, loanNo);
                    jsonObject.put(RECON_TYPE, reconContext.getReconType());
                    jsonObject.put(TRANS_DATE, lendDate);
                    jsonObject.put(TRANS_AMT, lendAmount);
                    jsonObject.put(TRANS_STATUS, TransResultStatus.SUCCESS);
                    jsonObject.put(ORIGIN_DATA, fileStr);
                    jsonObjects.add(jsonObject);
                }
            }
        } catch (Exception e) {
            log.warn("解析海尔分润放款对账文件失败", e);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, String.format("解析海尔分润放款对账文件内容失败：%s", fileStr));
        }


        return jsonObjects;
    }
}
