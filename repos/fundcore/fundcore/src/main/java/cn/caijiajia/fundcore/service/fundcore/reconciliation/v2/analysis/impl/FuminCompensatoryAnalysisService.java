package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;
@Service
@Slf4j
public class FuminCompensatoryAnalysisService implements IAnalysisService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List <JSONObject> jsonObjects = Lists.newArrayList();
        try(Scanner scanner=new Scanner(fileStr)){
            while (scanner.hasNextLine()){
                //如果有一行
                String s = scanner.nextLine();
                try {
                    List <String> format = Lists.newArrayList(Splitter.on("|").split(s));
                    if(format.get(11).equals("Y")){
                        JSONObject marginReconInfo=new JSONObject();
                        marginReconInfo.put("reconType",ReconType.MARGIN.toString());
                        marginReconInfo.put("transStatus",TransResultStatus.SUCCESS);
                        marginReconInfo.put("transId",format.get(0));
                        marginReconInfo.put("transAmt",new BigDecimal(format.get(4)).multiply(BigDecimal.valueOf(100)));
                        marginReconInfo.put("transDate",new DateTime().plusDays(-1).toString("yyyyMMdd"));
                        marginReconInfo.put("originData",s);
                        marginReconInfo.put("orderNo",format.get(0));
                        marginReconInfo.put("stage",getStage(getStagePlan(format.get(0),DateTime.parse(format.get(2),DateTimeFormat.forPattern("yyyyMMdd")))));

                        jsonObjects.add(marginReconInfo);
                    }

                } catch (Exception e) {
                    log.warn("解析富民对账文件内容失败 内容={}",s,e);
                }
            }
        }
        return jsonObjects;
    }

    private Integer getStage(StagePlan stagePlan){
            if(stagePlan==null){
                return Integer.MAX_VALUE;
            }else {
                return stagePlan.getStageNo();
            }
    }

    private StagePlan getStagePlan(String orderNo,DateTime dateTime){
        StageOrder stageOrderLoanReceiptNo = stageOrderService.getStageOrderLoanReceiptNo(orderNo);
        List <StagePlan> stagePlanByStageOrderNo = stagePlanService.getStagePlanByStageOrderNo(stageOrderLoanReceiptNo.getStageOrderNo());
        for (StagePlan stagePlan : stagePlanByStageOrderNo) {
            DateTime repayDate = new DateTime(stagePlan.getRepayDate()).withTimeAtStartOfDay();
            if(repayDate.isBefore(dateTime)&&repayDate.plusMonths(1).isAfter(dateTime)){
                return stagePlan;
            }
        }
        return null;

    }

}
