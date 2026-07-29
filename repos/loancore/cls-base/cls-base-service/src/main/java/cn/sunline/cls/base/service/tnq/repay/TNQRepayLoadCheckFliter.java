/** 
 * Project Name:cls-service <br/>
 * File Name:TNQOrderLoadCheckFliter.java <br/>
 * Package Name:cn.sunline.cls.own.service.tnq.order <br/> 
 * Date:2017年7月6日下午2:21:16 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.base.service.tnq.repay;

import java.util.ArrayList;
import java.util.List;

import cn.sunline.yer.dictionary.enums.RespCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.service.api.tnq.proto.TNQRepayReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQRepayResp;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;


@Service
public class TNQRepayLoadCheckFliter extends AbstractProcessFilter<ClsTxnContext<TNQRepayReq, TNQRepayResp>> {

	
    @Autowired
    private LoadService loadService;
    
    @Override
    public ExecuteStatus process(ClsTxnContext<TNQRepayReq, TNQRepayResp> context) {
        TNQRepayReq req = context.getReqInfo();
        String extBizOrderId = req.getExtBizOrderId();
        String billNo = req.getBillNo();
//        List<ClsOrder> clsOrderList = new ArrayList<ClsOrder>();
       //数据借据号只查询还款入账流水号下的借据
       /*if(req.getBillNo()!=null){
           clsOrderList = loadService.retrieveOrderByOrigOrderIdOrBillNo(context,req.getExtBizOrderId(), req.getBillNo());
       }else {
           clsOrderList = loadService.retrieveOrderByOrigOrderIdOrBillNo(context,req.getExtBizOrderId(), null);
       }*/
        List<ClsOrder> clsOrderList = loadService.retrieveOrder(context, extBizOrderId, billNo);
        if(clsOrderList.size() == 0){
           RespCode.E_001.exception("没有查询到入账流水号：["+req.getExtBizOrderId()+"]对应的入账记录");
       }
        
        return ExecuteStatus.CONTINUE;
    }

}
