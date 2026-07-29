package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.util.CzbankFileUtil;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 稠州银行
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.CZBANK, supportBanks = {BankEnum.CZBANK})
public class CzBankLendReconFileParser implements ILendReconFileParser {

    private static final String SUCCESS = "S";

    @Override
    public List<JSONObject> parse(String fileStr, ReconContext reconContext) {
        log.info("稠州银行放款对账内容,fileStr={}", fileStr);
        // 对账文件每行纪录，各个字段所占长度
        // 1.外部流水号  2.借款协议号（合作方贷款业务号）3.合同编号  4.银行记账日期	 5.银行交易柜员号	6.银行交易流水号  7.行内实际放款金额 8.借款年利率 9.放款时间
        // 10.放款状态  11.放款系统时间  12.实际支付借款人金额  13.网贷平台记账日期  14.保留字段1  15.借据号
        List<Integer> lengths = Lists.newArrayList(36, 32, 32, 8, 32, 36, 12, 12, 14, 1, 14, 12, 8, 200, 32);
        List<String> args = CzbankFileUtil.substring(lengths, fileStr);

        // S-成功 F-失败  E-支付失败 P-处理中
        String lendStatus = args.get(9);

        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(ReconConstants.RECON_TYPE, reconContext.getReconType());
            jsonObject.put(ReconConstants.TRANS_STATUS, Objects.equals(SUCCESS, lendStatus) ? TransResultStatus.SUCCESS : TransResultStatus.FAILED);
            jsonObject.put(ReconConstants.TRANS_ID, args.get(14));
            jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(args.get(6)).intValue());
            jsonObject.put(ReconConstants.TRANS_DATE, args.get(10));
            jsonObject.put(ReconConstants.ORIGIN_DATA, fileStr);

            log.info("稠州银行放款对账解析后产出的内容,args={},jsonObject={}", args, jsonObject);
            return Lists.newArrayList(jsonObject);
        } catch (Exception e) {
            log.warn("解析稠州银行放款对账文件失败", e);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, String.format("解析稠州银行放款对账文件内容失败：%s", fileStr));
        }

    }

}
