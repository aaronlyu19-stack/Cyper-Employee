package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.shtrust;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 上海信托放款对账
 * @Author: zhanghua
 * @Date: 2021/3/19
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.SHTRUST)
public class ShtrustLendReconFileParser implements ILendReconFileParser {
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));
        if (format.size() < 3) {
            return null;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByTransSerial(format.get(1));
        if (stageOrder != null) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(ReconConstants.RECON_TYPE, context.getReconType());
            jsonObject.put(ReconConstants.TRANS_STATUS, format.get(6).equals("0") ? TransResultStatus.SUCCESS : TransResultStatus.FAILED);
            jsonObject.put(ReconConstants.TRANS_ID, stageOrder.getLoanReceiptNo());
            jsonObject.put(ReconConstants.TRANS_AMT, MoneyUtil.yuan2Fen(new BigDecimal(format.get(4))));
            jsonObject.put(ReconConstants.TRANS_DATE, format.get(3));
            jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
            return Lists.newArrayList(jsonObject);
        }
        return null;
    }
}
