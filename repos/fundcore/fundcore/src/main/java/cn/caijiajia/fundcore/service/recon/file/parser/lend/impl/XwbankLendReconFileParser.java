package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@SupportBankRecon(value = BankEnum.XWBANK)
public class XwbankLendReconFileParser implements ILendReconFileParser {

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        // 0对账日期;1产品编码;2合作伙伴订单编号;3新网借据编号;4商户编号;5放款时间;6合同到期时间;7用户姓名;8用户身份证号;9贷款总额;
        // 10客群标识;11执行利率;12还款日;13分期期数;14借据状态;15交易流水号;16放款状态;17备注;18借据类型;19AMC标志;20利息;
        // 21罚息;22用户id;23失败原因;24收款账户名称;25收款账户号;26车贷金额;27附加带金额;28贴息金额;
        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));

            if (StringUtils.equals("成功", format.get(16))) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(ReconConstants.TRANS_ID, format.get(2)); //借据号，新网没有借据号，使用订单号
                jsonObject.put(ReconConstants.TRANS_DATE, format.get(5));
                jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(format.get(9)).multiply(new BigDecimal(100)));
                jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
                jsonObject.put(ReconConstants.RECON_TYPE, context.getReconType());
                jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
                return Lists.newArrayList(jsonObject);
            }
            return null;
        } catch (Exception ex) {
            log.warn("新网银行对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "新网银行放款对账文件逐行解析发生异常");
        }
    }

}
