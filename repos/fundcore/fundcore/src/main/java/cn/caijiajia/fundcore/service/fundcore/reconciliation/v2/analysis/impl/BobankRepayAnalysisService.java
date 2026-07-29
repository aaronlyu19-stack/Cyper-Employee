package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.bo.reconciliation.ArrayMappingParse;
import cn.caijiajia.fundcore.bo.reconciliation.bobank.BobankRepayFileBo;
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
@Slf4j
@Service(value = "bobankRepayAnalysisService")
public class BobankRepayAnalysisService implements IAnalysisService {
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List<JSONObject> list = new ArrayList<>();
        if (StringUtils.isNotBlank(fileStr)) {
            try (Scanner scanner = new Scanner(fileStr)) {
                while (scanner.hasNextLine()) {
                    String str = scanner.nextLine();
                    if (!Strings.isNullOrEmpty(str)
                            && str.startsWith("D")) {
                        String[] context = str.split("\\|");
                        BobankRepayFileBo bobankRepayFileBo = ArrayMappingParse.arrayMappingBean(context, BobankRepayFileBo.class);
                        list.add(transferRepayFileBo(bobankRepayFileBo));
                    }
                }
            }
        }
        list.removeAll(Collections.singleton(null));

        log.info("Bobank parse file content={}", JSONObject.toJSONString(list));
        return list;
    }

    private JSONObject transferRepayFileBo(BobankRepayFileBo bobankRepayFileBo) {
        return Optional.ofNullable(bobankRepayFileBo).map(repayFileBo -> {

            JSONObject object = new JSONObject();
            object.put(ReconConstants.RECON_TYPE, ReconType.REPAY.toString());
            if (repayFileBo.getStatus().equals("S")) {
                // S-成功
                object.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.toString());
            } else {
                // E-失败
                object.put(ReconConstants.TRANS_STATUS, TransResultStatus.FAILED.toString());
            }
            // 还款金额
            object.put(ReconConstants.TRANS_AMT, MoneyUtil.yuan2Fen(new BigDecimal(repayFileBo.getTotalAmt())));
            // 借据号
            object.put(ReconConstants.STAGE_ORDER, repayFileBo.getOuterLoanId());

            // 还款类型(0-批量(正常)还款；1-提前还款-不允许单期提前结清，只对应提前结清； 2-部分代偿 3-全部代偿 4-逾期还 款)
            object.put("repayMode", repayFileBo.getRepayType());

            // 期次，A-全部代偿 期次-单期代偿
            object.put(ReconConstants.STAGE, repayFileBo.getScheduleNo());

            // 流水号
            object.put(ReconConstants.TRANS_ID, repayFileBo.getOuterLoanId());

            // 还款日期
            object.put(ReconConstants.TRANS_DATE, repayFileBo.getRepayDate());

            // 原数据
            object.put(ReconConstants.ORIGIN_DATA, repayFileBo);
            return object;

        }).orElse(null);
    }
}
