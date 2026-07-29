package cn.sunline.cls.own.service.tnm.datafix;

import cn.sunline.cls.base.facility.datafix.constants.TermFixType;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.own.service.api.tnm.proto.PreCutDayTagFixReq;
import cn.sunline.cls.own.service.api.tnm.proto.PreCutDayTagFixResp;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.jpa.impl.JPAQueryFactory;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2022-01-05 14:39
 **/
public class PreCutDayTagFixCheckFilter extends AbstractProcessFilter<ClsTxnContext<PreCutDayTagFixReq, PreCutDayTagFixResp>> {
    @PersistenceContext(unitName = "default")
    private EntityManager em;

    QClsLoan qClsLoan = QClsLoan.clsLoan;

    @Override
    public ExecuteStatus process(ClsTxnContext<PreCutDayTagFixReq, PreCutDayTagFixResp> context) {
        PreCutDayTagFixReq req = context.getReqInfo();
        PreCutDayTagFixResp resp = context.getRespInfo();

        String fixType = req.getFixType();
        TermFixType termFixType = TermFixType.valueFrom(fixType);
        if (termFixType == null) {
            resp.setRespCode(RespCode.E_001.name());
            resp.setRespDesc("fixType error" + fixType);
            return ExecuteStatus.STOP;
        }
        ClsLoan clsLoan = new JPAQueryFactory(em).selectFrom(qClsLoan).where(qClsLoan.billNo.eq(req.getBillNo())).fetchFirst();

        if (clsLoan == null) {
            resp.setRespCode(RespCode.E_001.name());
            resp.setRespDesc("PreCutDayTagFixCheckFilter no need fix billNo:" + req.getBillNo());
            return ExecuteStatus.STOP;
        }
        if(Indicator.Y.name().equals(clsLoan.getCutDayTag())){
            resp.setRespCode(RespCode.S_000.name());
            resp.setRespDesc("借据日切预标示已经为Y" + req.getBillNo());
            return ExecuteStatus.STOP;
        }

        context.setClsLoan(clsLoan);
        return ExecuteStatus.CONTINUE;
    }
}
