package cn.caijiajia.fundcore.service.recon.file.parser.compensatory.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.service.recon.file.parser.repay.impl.AbstractRepayResultAnalysisService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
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

@Slf4j
@Service(value = "cycfcCompensatoryAnalysisService")
public class CycfcCompensatoryAnalysisService extends AbstractRepayResultAnalysisService implements IAnalysisService {
    private static final String split = ",";

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        log.info("长银代偿：{}", fileStr);
        try (Scanner scanner = new Scanner(fileStr)) {
            List<JSONObject> list = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String str = scanner.nextLine();
                if (!Strings.isNullOrEmpty(str) && !str.contains("out_appl_seq")) {
                    List<String> context = Lists.newArrayList(Splitter.on(split).split(str));
                    RepayReconInfo marginReconInfo = RepayReconInfo.builder()
                            .transStatus(TransResultStatus.SUCCESS)
                            .transId(context.get(3))
                            .stage(context.get(5))
                            .reconType(ReconType.MARGIN.toString())
                            .totalAmount(new BigDecimal(context.get(7)).multiply(new BigDecimal(100)))
                            .actualRepaidPrincipal(new BigDecimal(context.get(8)).multiply(new BigDecimal(100)).intValue())
                            .actualRepaidInterest(new BigDecimal(context.get(9)).multiply(new BigDecimal(100)).intValue())
                            .actualRepaidPenalty(new BigDecimal(context.get(10)).multiply(new BigDecimal(100)).intValue())
                            .transDate(context.get(4))//代偿日期
                            .originData(str)
                            .build();

                    list.add(JSONObject.parseObject(JSONObject.toJSONString(marginReconInfo)));
                }
            }
            return list;
        } catch (Exception e) {
            log.warn("cycfc代偿对账文件解析失败", e);
            throw new CjjServerException(ErrorResponse.PARSE_FILE_ERR_CODE, ErrorResponse.PARSE_FILE_ERR_MSG);
        }
    }
}
