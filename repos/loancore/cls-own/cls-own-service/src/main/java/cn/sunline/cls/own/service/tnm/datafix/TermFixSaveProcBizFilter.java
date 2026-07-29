package cn.sunline.cls.own.service.tnm.datafix;

import cn.sunline.cls.base.facility.datafix.bo.TermRepairExtend;
import cn.sunline.cls.base.facility.datafix.constants.TermFixStatus;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.server.repos.RClsTermFix;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFix;
import cn.sunline.cls.own.service.api.tnm.proto.TermFixReq;
import cn.sunline.cls.own.service.api.tnm.proto.TermFixResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 台账日切P210交易
 *
 * @author gaomeiling
 */
public class TermFixSaveProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TermFixReq, TermFixResp>> {

    /**
     * 神灯修复逾期结转事件前值
     */
    private static final String PRE_OVERDUE_STATUS = "preOverdueStatus";

    @Autowired
    private RClsTermFix rClsTermFix;

    @Override
    public ExecuteStatus process(ClsTxnContext<TermFixReq, TermFixResp> context) {
        TermFixReq req = context.getReqInfo();
        TermFixResp resp = context.getRespInfo();

        ClsTermFix clsTermFix = new ClsTermFix();
        clsTermFix.setUid(req.getUid());
        clsTermFix.setBillNo(req.getBillNo());
        clsTermFix.setTermId(req.getTermId());
        clsTermFix.setFixType(req.getFixType());
        clsTermFix.setFixStatus(TermFixStatus.INIT.name());
        clsTermFix.setExtend(merge(req.getFixType(), req.getExtend()));
        rClsTermFix.save(clsTermFix);

        resp.setRespCode(RespCode.S_000.name());
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 兼容历史神灯修复逾期结转事件扩展参数
     *
     * @param fixType
     * @param extend
     * @return
     */
    private String merge(String fixType, String extend) {
        if (AdjustType.REPAIR_EXCEED_STATUS.name().equals(fixType) && StringUtils.isNotBlank(extend)) {
            JSONObject originExtend = JSONObject.parseObject(extend);
            String preOverdueStatus = originExtend.getString(PRE_OVERDUE_STATUS);
            if (StringUtils.isNotBlank(preOverdueStatus)) {
                TermRepairExtend termRepair = new TermRepairExtend();
                ClsTerm preClsTerm = new ClsTerm();
                preClsTerm.setOverDueStage(preOverdueStatus);
                termRepair.setPreClsTerm(preClsTerm);
                ClsLoan preClsLoan = new ClsLoan();
                preClsLoan.setOverDueStage(preOverdueStatus);
                preClsLoan.setCutOverDueStage(preOverdueStatus);
                termRepair.setPreClsLoan(preClsLoan);
                termRepair.setEventId("0");
                return JSONObject.toJSONString(termRepair);
            }
        }
        return extend;
    }

}
