package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.bo.reconciliation.ArrayMappingParse;
import cn.caijiajia.fundcore.bo.reconciliation.XwyhLoanFileBo;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service(value = "xwyhLoanAnalysisService")
public class XwyhLoanAnalysisService implements IAnalysisService {
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> list = new ArrayList<>();
        if (StringUtils.isNotBlank(fileStr)) {
            try (Scanner scanner = new Scanner(fileStr)) {
                while (scanner.hasNextLine()) {
                    String str = scanner.nextLine();
                    if (StringUtils.isNotBlank(str)) {
                        String[] context = str.split("\\|");
                        XwyhLoanFileBo xwyhLoanFileBo = ArrayMappingParse.arrayMappingBean(context, XwyhLoanFileBo.class);
                        list.add(transferLoanFileBo(xwyhLoanFileBo));
                    }
                }
            }
        }
        list.removeAll(Collections.singleton(null));
        return list;
    }

    private JSONObject transferLoanFileBo(XwyhLoanFileBo xwyhLoanFileBo) {
        return Optional.ofNullable(xwyhLoanFileBo).map(loanFileBo -> {
            if ("成功".equals(loanFileBo.getStageOrderStatus())) {
                JSONObject object = new JSONObject();
                object.put(ReconConstants.RECON_TYPE, ReconType.LOAN.toString());
                object.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.toString());
                object.put(ReconConstants.TRANS_AMT, MoneyUtil.yuan2Fen(new BigDecimal(loanFileBo.getLoanAmount())));
                object.put(ReconConstants.TRANS_ID, loanFileBo.getParOrderNo());
                object.put(ReconConstants.ORIGIN_DATA, loanFileBo);
                return object;
            }
            return null;
        }).orElse(null);
    }
}
