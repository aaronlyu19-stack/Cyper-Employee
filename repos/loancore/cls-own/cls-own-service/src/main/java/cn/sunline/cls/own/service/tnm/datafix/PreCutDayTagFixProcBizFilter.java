package cn.sunline.cls.own.service.tnm.datafix;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.service.api.tnm.proto.PreCutDayTagFixReq;
import cn.sunline.cls.own.service.api.tnm.proto.PreCutDayTagFixResp;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import lombok.extern.slf4j.Slf4j;

/**
 * @program: cls-parent
 * @description:
 * @author: moruihai
 * @create: 2022-01-05 14:40
 **/
@Slf4j
public class PreCutDayTagFixProcBizFilter extends AbstractProcessFilter<ClsTxnContext<PreCutDayTagFixReq, PreCutDayTagFixResp>> {


    @Override
    public ExecuteStatus process(ClsTxnContext<PreCutDayTagFixReq, PreCutDayTagFixResp> context) {
        PreCutDayTagFixResp resp = context.getRespInfo();
        ClsLoan clsLoan = context.getClsLoan();
        clsLoan.setCutDayTag(Indicator.Y.name());

        resp.setRespCode(RespCode.S_000.name());
        return ExecuteStatus.CONTINUE;
    }
}
