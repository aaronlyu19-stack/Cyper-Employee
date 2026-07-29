/** 
 * Project Name:cls-service <br/>
 * File Name:TNQOrderProcBizFliter.java <br/>
 * Package Name:cn.sunline.cls.own.service.tnq.order <br/> 
 * Date:2017年7月6日下午2:30:05 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.base.service.tnq.repay;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.trial.IncomeOrderTrial;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.service.api.tnq.proto.TNQRepayReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQRepayResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.common.KC.json;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;



@Service
public class TNQRepayProcBizFliter extends AbstractProcessFilter<ClsTxnContext<TNQRepayReq, TNQRepayResp>> {
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
    QClsOrder qClsOrder = QClsOrder.clsOrder;
    QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
    
    @Override
    public ExecuteStatus process(ClsTxnContext<TNQRepayReq, TNQRepayResp> context) {
        TNQRepayResp resp = context.getRespInfo();
        List<ClsOrder> clsOrderList = context.getOrderList();
        BigDecimal amount = BigDecimal.ZERO;
        List<IncomeOrderTrial> incomeOrderTrialList = new ArrayList<IncomeOrderTrial>();
        
        for (ClsOrder clsOrder: clsOrderList){
        	IncomeOrderTrial incomeOrderTrial= json.reSerializerNoType(clsOrder.getRepayInfo(), IncomeOrderTrial.class);
        	incomeOrderTrialList.add(incomeOrderTrial);
        	amount=amount.add(incomeOrderTrial.getRepayAmount());
        }
        resp.setChannel(clsOrderList.get(0).getChannel());
        resp.setExtBizOrderId(clsOrderList.get(0).getExtBizOrderId());
        resp.setIncomeOrderTrialList(incomeOrderTrialList);
        resp.setOrigExtBizOrderId(clsOrderList.get(0).getOrigOrderId());
        resp.setAmount(amount);
        
        return ExecuteStatus.CONTINUE;
    }
    
    
}
