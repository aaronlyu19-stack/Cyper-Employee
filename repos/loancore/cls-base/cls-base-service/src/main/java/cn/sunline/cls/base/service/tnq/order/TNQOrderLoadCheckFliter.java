/** 
 * Project Name:cls-service <br/>
 * File Name:TNQOrderLoadCheckFliter.java <br/>
 * Package Name:cn.sunline.cls.own.service.tnq.order <br/> 
 * Date:2017年7月6日下午2:21:16 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.base.service.tnq.order;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;


/** 
 * <p>支付订单流水查询--校验</p>
 * @version 1.0 2017年7月6日 Zcoup 修改内容:初版
 */
@Service
public class TNQOrderLoadCheckFliter extends AbstractProcessFilter<ClsTxnContext<TNQOrderReq, TNQOrderResp>> {

    @Override
    public ExecuteStatus process(ClsTxnContext<TNQOrderReq, TNQOrderResp> context) {
        TNQOrderReq req = context.getReqInfo();
        List<String> billNoList =req.getBillNoList();
        List<String> custOrderNolist =req.getCusOrderNoList();

        if (StringUtils.isBlank(req.getUid())
        		&& StringUtils.isBlank(req.getContrNo())
        		&& CollectionUtils.isEmpty(billNoList)
                && CollectionUtils.isEmpty(custOrderNolist)
                && StringUtils.isBlank(req.getExBizOrderId())
                && StringUtils.isBlank(req.getExTxnSeq()))
            RespCode.E_001.exception("客户编号/合同号/借据号/对客订单编号/外部业务流水号/外部交易流水号不能同时为空或空字符串");

        // 校验分页信息
        boolean flag = ((null == req.getPage()) && (null != req.getSize())) || ((null != req.getPage()) && (null == req.getSize()));
        if (flag) {
            RespCode.E_001.exception("页码与每页条数只允许同时为空或同时不为空");
        }
        
        return ExecuteStatus.CONTINUE;
    }

}
