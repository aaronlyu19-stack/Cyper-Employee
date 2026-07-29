package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.bo.reconciliation.ArrayMappingParse;
import cn.caijiajia.fundcore.bo.reconciliation.XwyhRepayFileBo;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * Created by zhanghao on 2019/8/16.
 */
@Service(value = "xwyhRepayAnalysisService")
public class XwyhRepayAnalysisService implements IAnalysisService {
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> list = new ArrayList<>();
        if (StringUtils.isNotBlank(fileStr)) {
            try (Scanner scanner = new Scanner(fileStr)) {
                while (scanner.hasNextLine()) {
                    String str = scanner.nextLine();
                    if (!Strings.isNullOrEmpty(str)) {
                        String[] context = str.split("\\|");
                        XwyhRepayFileBo xwyhRepayFileBo = ArrayMappingParse.arrayMappingBean(context, XwyhRepayFileBo.class);
                        list.add(transferRepayFileBo(xwyhRepayFileBo));
                    }
                }
            }
        }
        list.removeAll(Collections.singleton(null));
        return list;
    }

    private JSONObject transferRepayFileBo(XwyhRepayFileBo xwyhRepayFileBo) {
        return Optional.ofNullable(xwyhRepayFileBo).map(repayFileBo -> {
            if (("代扣".equals(xwyhRepayFileBo.getChildTradeType()) || "代还".equals(xwyhRepayFileBo.getChildTradeType())) && ("到期还款".equals(repayFileBo.getRepayMode()) || "提前结清".equals(repayFileBo.getRepayMode())
                    || "逾期还款".equals(repayFileBo.getRepayMode()))) {
                JSONObject object = new JSONObject();
                object.put(ReconConstants.RECON_TYPE, ReconType.REPAY.toString());
                object.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.toString());
                object.put(ReconConstants.TRANS_AMT, MoneyUtil.yuan2Fen(new BigDecimal(repayFileBo.getRepaySum())));
                object.put(ReconConstants.TRANS_ID, repayFileBo.getParOrderNo());
                object.put("repayMode", repayFileBo.getRepayMode());
                object.put(ReconConstants.STAGE, Integer.parseInt(repayFileBo.getCurrentTerm()));
                object.put(ReconConstants.TRANS_DATE, repayFileBo.getPreBizDay());
                object.put(ReconConstants.ORIGIN_DATA, repayFileBo);
                return object;
            }
            return null;
        }).orElse(null);
    }
}
