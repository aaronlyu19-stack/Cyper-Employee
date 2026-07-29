package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 锡商分润文件解析类
 */
@Slf4j
@Service(value = "xishangRebateAnalysisService")
public class XishangRebateAnalysisService implements IAnalysisService {

    private static final String split = "|";

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str)) {
                    //首行剔除
                    if (str.contains("ASSETS_PAYMENT")){
                        continue;
                    }
                    List<String> context = Lists.newArrayList(Splitter.on(split).split(str));
                    RepayReconInfo repayReconInfo = RepayReconInfo.builder()
                            .stageOrder(context.get(0)) //订单号
                            .stage(String.valueOf(context.get(1))) //期次号
                            .totalAmount(new BigDecimal(context.get(2))) //还款总金额
                            // 0:非结清 1：结清
                            .reconType(context.get(3)) //是否结清
                            .originData(str)
                            .build();
                    list.add(JSONObject.parseObject(JSONObject.toJSONString(repayReconInfo)));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("锡商应分润文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
