package cn.sunline.cls.own.service.tnm.datafix;


import cn.sunline.cls.base.facility.datafix.constants.TermFixType;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tnm.proto.TermFixReq;
import cn.sunline.cls.own.service.api.tnm.proto.TermFixResp;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * 保存分期修复数据表
 *
 * @author wangtaotao
 * @date 2021/9/16
 */
public class TermFixSaveLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TermFixReq, TermFixResp>> {

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    @Override
    public ExecuteStatus process(ClsTxnContext<TermFixReq, TermFixResp> context) {
        TermFixReq req = context.getReqInfo();
        TermFixResp resp = context.getRespInfo();

        String billNo = req.getBillNo();
        Integer termNo = req.getTermNo();

        QClsLoan qClsLoan = QClsLoan.clsLoan;
        ClsLoan clsLoan = new JPAQueryFactory(clsEm).select(qClsLoan).from(qClsLoan)
                .where(qClsLoan.billNo.eq(billNo)).fetchOne();
        QClsTerm qClsTerm = QClsTerm.clsTerm;
        ClsTerm clsTerm = new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
                .where(qClsTerm.billNo.eq(billNo).and(qClsTerm.termNo.eq(termNo))).fetchOne();

        if (clsTerm == null || clsLoan == null) {
            String error = String.format("no need fix term by termId: %s and billNo: %s", termNo, billNo);
            resp.setRespCode(RespCode.E_001.name());
            resp.setRespDesc(error);
            return ExecuteStatus.STOP;
        }
        req.setTermId(clsTerm.getTermId());
        req.setUid(clsTerm.getUid());

        String fixType = req.getFixType();
        TermFixType termFixType = TermFixType.valueFrom(fixType);
        if (termFixType == null) {
            String error = String.format("fixType error: %s", fixType);
            resp.setRespCode(RespCode.E_001.name());
            resp.setRespDesc(error);
            return ExecuteStatus.STOP;
        }

        return ExecuteStatus.CONTINUE;
    }

}
