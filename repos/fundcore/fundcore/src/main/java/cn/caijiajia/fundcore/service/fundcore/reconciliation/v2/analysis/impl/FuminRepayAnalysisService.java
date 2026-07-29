package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.filegw.common.constant.TransStatus;
import cn.caijiajia.fundcore.bo.common.LendReconInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

@Service
@Slf4j
public class FuminRepayAnalysisService  implements IAnalysisService{
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogMapper transLogMapper;

    @Override
    public List<JSONObject> parseFile(String fileStr, String type) {
        List <JSONObject> jsonObjects = Lists.newArrayList();
        try(Scanner scanner=new Scanner(fileStr)){
            while (scanner.hasNextLine()){
                //如果有一行
                String s = scanner.nextLine();
                try {
                    List <String> format = Lists.newArrayList(Splitter.on("|").split(s));
                    if(!format.get(11).equals("Y")){
                        JSONObject object=new JSONObject();
                        object.put(ReconConstants.RECON_TYPE, ReconType.REPAY.toString());
                        object.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS.toString());
                        object.put(ReconConstants.TRANS_AMT, MoneyUtil.yuan2Fen(new BigDecimal(format.get(4))));
                        object.put(ReconConstants.TRANS_ID, format.get(0));
                        object.put(ReconConstants.STAGE, getStage(format.get(0)));
                        object.put(ReconConstants.TRANS_DATE, format.get(2));
                        object.put(ReconConstants.ORIGIN_DATA, s);
                        jsonObjects.add(object);
                    }
                } catch (Exception e) {
                    log.warn("解析富民对账文件内容失败 内容={}",s,e);
                }
            }
        }
        return jsonObjects;
    }

    private Integer getStage(String loanNo){
        StageOrder stageOrderLoanReceiptNo = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
        if(StageOrderService.isEmpty(stageOrderLoanReceiptNo)){
            return Integer.MAX_VALUE;
        }
        TransLogExample transLogExample=new TransLogExample();
        transLogExample.createCriteria().andTransTypeEqualTo(TransType.REPAY.toString())
                .andStageOrderNoEqualTo(stageOrderLoanReceiptNo.getStageOrderNo())
                .andReconStateEqualTo(ReconResultStatus.UNRECON.toString());
        transLogExample.setOrderByClause(" created_at desc");
        List <TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if(CollectionUtils.isEmpty(transLogs)){
            return Integer.MAX_VALUE;
        }else {
            //找到最近时间的分期
            return transLogs.get(0).getBeginStage();
        }

    }

}
