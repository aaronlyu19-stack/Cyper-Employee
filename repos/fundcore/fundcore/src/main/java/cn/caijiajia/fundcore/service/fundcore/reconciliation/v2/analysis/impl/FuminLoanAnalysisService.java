package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Service
@Slf4j
public class FuminLoanAnalysisService implements IAnalysisService {
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List <JSONObject> jsonObjects = Lists.newArrayList();
        try(Scanner scanner=new Scanner(fileStr)){
            while (scanner.hasNextLine()){
                //如果有一行
                String s = scanner.nextLine();
                try {
                    List <String> format = Lists.newArrayList(Splitter.on("|").split(s));
                    LendReconInfo build = LendReconInfo.builder().build();
                    build.setReconType(ReconType.LOAN.toString());
                    build.setTransStatus(parseTransResultStatus(format.get(3)));
                    build.setTransId(format.get(0));
                    build.setTransAmt(new BigDecimal(format.get(7)).multiply(BigDecimal.valueOf(100)));
                    build.setTransDate(DateTime.parse(format.get(4), DateTimeFormat.forPattern("yyyyMMdd")).toString("yyyy-MM-dd"));
                    build.setOriginData(s);
                    jsonObjects.add(JSONObject.parseObject(JSONObject.toJSONString(build)));


                } catch (Exception e) {
                    log.warn("解析富民对账文件内容失败 内容={}",s,e);
                }
            }
        }
        return jsonObjects;
    }

    private TransResultStatus parseTransResultStatus(String status){
        switch (status){
            case "00":
                return  TransResultStatus.SUCCESS;
            case "01":
            case "02":
                return TransResultStatus.FAILED;
            default:
                return TransResultStatus.UNKNOWN;
        }

    }
}
