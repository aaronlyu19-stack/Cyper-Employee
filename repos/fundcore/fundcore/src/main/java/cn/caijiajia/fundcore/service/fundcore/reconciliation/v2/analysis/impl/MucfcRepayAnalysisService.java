package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.bo.reconciliation.ArrayMappingParse;
import cn.caijiajia.fundcore.bo.reconciliation.MucfcRepayFileBo;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Created by zhanghao on 2019/8/16.
 */
@Service(value = "mucfcRepayAnalysisService")
@Slf4j
public class MucfcRepayAnalysisService implements IAnalysisService {

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> list = new ArrayList<>();
        if (StringUtils.isNotBlank(fileStr)) {
            try (Scanner scanner = new Scanner(fileStr)) {
                while (scanner.hasNextLine()) {
                    String str = scanner.nextLine();
                    if (!Strings.isNullOrEmpty(str)) {
                        String[] context = str.split("\\|");
                        MucfcRepayFileBo mucfcRepayFileBo = ArrayMappingParse.arrayMappingBean(context, MucfcRepayFileBo.class);
                        list.add(transferRepayFileBo(mucfcRepayFileBo));
                    }
                }
            }
        }
        list.removeAll(Collections.singleton(null));
        log.info("mucfc transfer recon content={}", JSONObject.toJSONString(list));
        return list;
    }

    private JSONObject transferRepayFileBo(MucfcRepayFileBo mucfcRepayFileBo) {
        return Optional.ofNullable(mucfcRepayFileBo).map(repayFileBo -> {

            JSONObject object = new JSONObject();
            object.put(ReconConstants.RECON_TYPE, ReconType.REPAY.toString());
            if (repayFileBo.getRepayStatus().equals("0") || repayFileBo.getRepayStatus().equals("2")) {
                // 还款成功
                object.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.toString());
            } else if (repayFileBo.getRepayStatus().equals("1")) {
                // 失败
                object.put(ReconConstants.TRANS_STATUS, TransResultStatus.FAILED.toString());
            }
            // 订单号
            object.put(ReconConstants.STAGE_ORDER, repayFileBo.getOrderNo());
            // 流水号
            object.put(ReconConstants.TRANS_ID, repayFileBo.getOrderNo());
            // 还款日
            object.put(ReconConstants.TRANS_DATE, repayFileBo.getRepayTime());
            // 扣款类型(1-正常还 2-提前部分还 3-提前结清 4-担保或保险代偿 5-逾期还)
            object.put("repayMode", repayFileBo.getRepayType());
            // 利息
            String paidIntAmt = repayFileBo.getPaidIntAmt() == null ? "0" : repayFileBo.getPaidIntAmt();
            Integer paidIntAmtFen = MoneyUtil.yuan2Fen(new BigDecimal(paidIntAmt));
            object.put(ReconConstants.PAID_FEE, paidIntAmtFen);

            // 本金
            String paidPrinAmt = repayFileBo.getPaidPrinAmt() == null ? "0" : repayFileBo.getPaidPrinAmt();
            Integer paidPrinAmtFen = MoneyUtil.yuan2Fen(new BigDecimal(paidPrinAmt));
            object.put(ReconConstants.PAID_PRINCIPLE, paidPrinAmtFen);

            // 罚息
            String paidOvdIntAmt = repayFileBo.getPaidOvdIntAmt() == null ? "0" : repayFileBo.getPaidOvdIntAmt();
            Integer paidOvdIntAmtFen = MoneyUtil.yuan2Fen(new BigDecimal(paidOvdIntAmt));
            object.put(ReconConstants.PAID_LATE_FEE, paidOvdIntAmtFen);

            // 总金额
            Integer totalAmt = paidPrinAmtFen + paidIntAmtFen + paidOvdIntAmtFen;
            object.put(ReconConstants.TRANS_AMT, totalAmt);

            object.put(ReconConstants.ORIGIN_DATA, JSONObject.toJSONString(repayFileBo));
            return object;

        }).orElse(null);
    }

}
