/** 
 * Project Name:cls-service <br/>
 * File Name:TNQOrderLoadCheckFliter.java <br/>
 * Package Name:cn.sunline.cls.own.service.tnq.order <br/> 
 * Date:2017年7月6日下午2:21:16 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.base.service.tnq.returnflow;

import cn.sunline.cls.base.service.api.tnq.proto.TNQReturnFlowReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQReturnFlowResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsReturnFlow;
import cn.sunline.cls.infrastructure.shared.model.QClsReturnFlow;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.RefundList;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;


/**
 * <p>退货流水查询--校验</p>
 * @version 1.0 2017年7月6日 Zcoup 修改内容:初版
 */
@Service
public class TNQReturnFlowProcBizFliter extends AbstractProcessFilter<ClsTxnContext<TNQReturnFlowReq, TNQReturnFlowResp>> {

    @PersistenceContext(unitName = "default")
    private EntityManager em;


    @Override
    public ExecuteStatus process(ClsTxnContext<TNQReturnFlowReq, TNQReturnFlowResp> context) {
        TNQReturnFlowReq req = context.getReqInfo();
        TNQReturnFlowResp resp = context.getRespInfo();

        QClsReturnFlow clsReturnFlow = QClsReturnFlow.clsReturnFlow;

        ClsReturnFlow returnFlow = new JPAQueryFactory(em).select(clsReturnFlow).from(clsReturnFlow)
                .where(clsReturnFlow.refundSerNo.eq(req.getRefundSerNo())).fetchFirst();

        if (returnFlow == null) {
            resp.setRespCode(RespCode.E_042.name());
        } else {
            resp.setRefundAmt(Optional.ofNullable(returnFlow.getReturnAmt()).map(BigDecimal::intValue).orElse(null));
            String scheduleList = returnFlow.getScheduleList();
            if (StringUtils.isNotBlank(scheduleList)) {
                List<RefundList> refundLists = new Gson().fromJson(scheduleList, new TypeToken<List<RefundList>>(){}.getType());
                if (CollectionUtils.isNotEmpty(refundLists)) {
                    resp.setRefundPrin(refundLists.stream().map(RefundList::getRefundPrin).mapToInt(BigDecimal::intValue).sum());
                    resp.setRefundInt(refundLists.stream().map(RefundList::getRefundInt).mapToInt(BigDecimal::intValue).sum());
                    resp.setRefundGuarFee(refundLists.stream().map(RefundList::getRefundGuarFee).mapToInt(BigDecimal::intValue).sum());
                    resp.setDepositBal(refundLists.stream().map(RefundList::getDepositBal).mapToInt(BigDecimal::intValue).sum());
                }
            }
            resp.setRespCode(RespCode.S_000.name());
        }

        return ExecuteStatus.CONTINUE;
    }

}
