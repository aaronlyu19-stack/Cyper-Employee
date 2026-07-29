package cn.sunline.cls.own.service.tfm.negotiate.query;

import cn.hutool.core.map.MapUtil;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNegotiateItem;
import cn.sunline.cls.base.service.context.negotiate.ClsNegotiateRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsNegotiateFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermNegotiate;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentQueryReq;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentQueryResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 协商还款数据校验
 *
 * @author wuxiaoxing
 * @date 2023/11/24 10:13
 */
public class NegotiateRepayQueryRecordFilter extends AbstractProcessFilter<ClsNegotiateRepayContext<NegotiateRepaymentQueryReq, NegotiateRepaymentQueryResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private NegotiateInquirer negotiateInquirer;

    @Autowired
    private LoanInquirer loanInquirer;

    @Override
    public ExecuteStatus process(ClsNegotiateRepayContext<NegotiateRepaymentQueryReq, NegotiateRepaymentQueryResp> context) {
        NegotiateRepaymentQueryReq negotiateRepaymentQueryReq = (NegotiateRepaymentQueryReq) context.getReqInfo();

        NegotiateRepaymentQueryResp resp = new NegotiateRepaymentQueryResp();

        if(StringUtils.isBlank(negotiateRepaymentQueryReq.getBizSerial()) &&
                StringUtils.isBlank(negotiateRepaymentQueryReq.getOrderNo()) &&
                StringUtils.isBlank(negotiateRepaymentQueryReq.getUid())){
            resp.setCode(RespCode.E_001.name());
            resp.setMsg("业务流水号、用户id、订单号,必传其中一个");
            return ExecuteStatus.STOP;
        }

        List<ClsNegotiateFlow> clsNegotiateFlows = negotiateInquirer.queryNegotiateRecordList(negotiateRepaymentQueryReq.getBizSerial(),
                negotiateRepaymentQueryReq.getUid(), negotiateRepaymentQueryReq.getOrderNo(), negotiateRepaymentQueryReq.getPageSize(),
                negotiateRepaymentQueryReq.getPageNo());
        List<String> bizSerialList = clsNegotiateFlows.stream().map(ClsNegotiateFlow::getBizSerial).distinct().collect(Collectors.toList());
        List<String> orderList = clsNegotiateFlows.stream().map(ClsNegotiateFlow::getBillNo).distinct().collect(Collectors.toList());
        // 期供信息
        Map<String, List<ClsTerm>> termMapWithBillNo = new HashMap<>();
        Map<String, List<ClsTermNegotiate>> clsTermNegotiateMapByBizSerials = new HashMap<>();
        if (CollectionUtils.isNotEmpty(bizSerialList) && CollectionUtils.isNotEmpty(orderList)) {
            clsTermNegotiateMapByBizSerials = negotiateInquirer.queryClsTermNegotiateMapByBizSerials(bizSerialList);
            List<ClsTerm> termByBillNoList = loanInquirer.findTermByBillNoList(orderList);
            termMapWithBillNo = termByBillNoList.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));
        }

        Map<String, List<ClsTermNegotiate>> finalClsTermNegotiateMapByBizSerials = clsTermNegotiateMapByBizSerials;
        Map<String, List<ClsTerm>> finalTermMapWithBillNo = termMapWithBillNo;
        List<NegotiateRepaymentQueryResp.NegotiateRecord> negotiateRecords = clsNegotiateFlows.stream().map(e -> {
            NegotiateRepaymentQueryResp.NegotiateRecord record = new NegotiateRepaymentQueryResp.NegotiateRecord();
            record.setBizSerial(e.getBizSerial());
            record.setUid(e.getUid());
            record.setOrderNo(e.getBillNo());
            record.setNegotiateAmount(e.getNegotiateAmount());
            record.setNegotiateStage(e.getNegotiateStage());
            record.setNegotiateStatus(e.getNegotiateStatus().name());
            record.setDesc(e.getDesc());
            record.setFirstRepaymentDate(e.getNegotiateDate());
            record.setNegotiateInvalidDate(e.getNegotiateInvalidDate());
            record.setNegotiateDate(e.getNegotiateDate());
            if(StringUtils.isNotBlank(e.getNegotiateAdjustInfo())){
                record.setNegotiateAdjustInfoList(JSON.parseArray(e.getNegotiateAdjustInfo(), NegotiateRepaymentQueryResp.NegotiateAdjustInfo.class));
            }
            List<LoanTermNegotiateItem> loanTermNegotiateItems = negotiateInquirer.getNegotiateStagePlanList2(e.getBizSerial(), finalClsTermNegotiateMapByBizSerials, finalTermMapWithBillNo.getOrDefault(e.getBillNo(),Collections.emptyList()));
            record.setNegotiateStagePlanList(loanTermNegotiateItems);
            return record;
        }).collect(Collectors.toList());

        resp.setNegotiateRecordList(negotiateRecords);

        resp.setCode(RespCode.S_000.name());
        resp.setMsg(RespCode.S_000.getDesc());
        context.setRespInfo(resp);
        return ExecuteStatus.STOP;
    }
}
