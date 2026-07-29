package cn.sunline.cls.own.service.tfm.repayPlans;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.StringUtils;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRepayPlansResp;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 还款锁分期数据校验
 *
 * @author tanghaitao
 */
public class TFMRepayPlansLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFMRepayPlansReq, TFMRepayPlansResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private LoadService loadService;

    @Autowired
    private SystemStatusService globalManagementService;

    @Autowired
    private LoanInquirer loanInquirer;

    @Autowired
    private OrderManager orderManager;
    @Autowired
    private ClsTermArchContext clsTermArchContext;

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    private QClsTerm qClsTerm = QClsTerm.clsTerm;



    @Override
    public ExecuteStatus process(ClsTxnContext<TFMRepayPlansReq, TFMRepayPlansResp> context) {
        TFMRepayPlansReq req = context.getReqInfo();
        logger.debug("校验订单表是否存在该还款流水号的数据：{}", req.getOrigExtBizOrderId());
        ProductGroupType productGroupType = req.getProductGroupType();
        TFMRepayPlansResp resp = context.getRespInfo();
        // 根据还款流水号查订单表
        List<ClsOrder> clsOrderList = loadService
                .loadOrderByOrigOrderIdList(req.getOrigExtBizOrderId());
        if (!clsOrderList.isEmpty()) {
//            checkOrder(req);
            if (req.getStmtNo() != null) {
                resp.setStmtNo(req.getStmtNo());
            }
            if (ProductGroupType.Z.equals(req.getProductGroupType())) {
                List<String> billNoList = new JPAQueryFactory(em).select(qClsTerm.billNo).from(qClsTerm)
                        .where(qClsTerm.uid.eq(req.getUid()).and(qClsTerm.stmtNo.eq(req.getStmtNo()))).fetch();
                if (billNoList.isEmpty()) {
                    resp.setRespCode("8920");
                    resp.setRespDesc("没有查询到用户Id为：" + req.getUid() + ",账期为：" + req.getStmtNo() + "对应的期供信息");
                    context.setRespInfo(resp);
                    return ExecuteStatus.STOP;
                }
                resp.setBillNoList(billNoList);
            } else {
                if (!Objects.isNull(req.getBillNoList())
                        && !req.getBillNoList().isEmpty()) {
                    resp.setBillNoList(req.getBillNoList());
                }
            }
            resp.setRespCode(RespCode.S_000.name());
            resp.setRespDesc(RespCode.S_000.getDesc() + "[幂等交易]");
            context.setRespInfo(resp);
            logger.info("校验订单表幂等该还款流水号的数据：{}已存在", req.getOrigExtBizOrderId());
//			RespCode.E_001.exception("该还款流水号["+req.getOrigExtBizOrderId()+"}已存在,请勿重复发起" );
            return ExecuteStatus.STOP;
        }

        //根据借据号查询借据表,是否有该借据
        if (ProductGroupType.D == productGroupType) {
            List<String> sList = req.getBillNoList();
            if (!Objects.isNull(sList) && sList.size() != 0) {
                List<ClsLoan> loanByBillNos = loanInquirer.findLoanByBillNos(sList);
                // 增加订单归档校验
                clsTermArchContext.checkLoanArch(loanByBillNos);
                List<String> loanListBill = new ArrayList<>();
                for (ClsLoan clsLoan:loanByBillNos) {
                    loanListBill.add(clsLoan.getBillNo());
                }
                List<String> differenceList = sList.stream().filter(billNo-> !loanListBill.contains(billNo)).collect(Collectors.toList());
                if (differenceList.size() > 0) {
                    resp.setRespCode("8920");
                    resp.setRespDesc("加载借据信息失败，找不到billNo为["+ differenceList.toString() +"]的借据表信息");
                    context.setRespInfo(resp);
                    return ExecuteStatus.STOP;
                }
                for (ClsLoan clsLoan:loanByBillNos) {
                    LoanStatus loanStatus = clsLoan.getLoanStatus();
                    if(loanStatus.isEnd()){
                        resp.setRespCode("8920");
                        resp.setRespDesc("借据号：[" + clsLoan.getBillNo() + "]借据状态["+clsLoan.getLoanStatus().name()+"]已无欠款，请勿再次发起还款");
                        context.setRespInfo(resp);
                        return ExecuteStatus.STOP;
                    }
                }
                List<String> stringList = orderManager.journeyOrder(sList);
                if (!Objects.isNull(stringList) && stringList.size() != 0) {
                    resp.setRespCode("8920");
                    resp.setRespDesc("存在在途订单,借据号：[" + stringList.toString() + "]");
                    context.setRespInfo(resp);
                    return ExecuteStatus.STOP;
                }
            }
            String lockTermDetails = req.getLockTermDetails();
            boolean isHave = false;
            if(StringUtils.isNotBlank(lockTermDetails)) {
                Map<String, String> listMap = JSONObject.parseObject(lockTermDetails, Map.class);
                String stringList = listMap.get("loanTermDetails");
                if (StringUtils.isNotBlank(stringList)) {
                    List<String> termList = JSONObject.parseArray(stringList, String.class);
                    int sizeArray = termList.size();
                    List<ClsTerm> clsTerms = new JPAQueryFactory(em).selectFrom(qClsTerm).where(qClsTerm.termId.in(termList)).fetch();
                    int sizeClsTerm = clsTerms.size();
                    if(Objects.isNull(clsTerms) || sizeArray != sizeClsTerm){
                        resp.setRespCode("8920");
                        resp.setRespDesc("loanTermDetails：[" + termList.toString()+ "]有不存在的期供信息");
                        context.setRespInfo(resp);
                        return ExecuteStatus.STOP;
                    }
                    context.setClsTermList(clsTerms);
                    for (ClsTerm clsTerm:clsTerms) {
                        TermStatus termStatus = clsTerm.getTermStatus();
                        if(termStatus.isEnd()){
                            isHave = true;
                            break;
                        }
                    }
                }
            }
            if (isHave){
                resp.setRespCode("8920");
                resp.setRespDesc("LockTermDetails中含有已结清的Termid:" + req.getLockTermDetails().toString());
                context.setRespInfo(resp);
                return ExecuteStatus.STOP;
            }
        } else if (ProductGroupType.Z == productGroupType && !Objects.isNull(req.getStmtNo())) {
            String contrNo = req.getContrNo();
            if (Objects.isNull(contrNo) || "".equals(contrNo)) {
                resp.setRespCode("8920");
                resp.setRespDesc("账单制合同号不能为空或空字符串");
                context.setRespInfo(resp);
                return ExecuteStatus.STOP;
            }
            List<ClsTerm> clsTermList = loadService.retrieveTermByContrNoAndStmtNo(contrNo, req.getStmtNo());
            if(clsTermList.size() == 0){
                resp.setRespCode("8920");
                resp.setRespDesc("不存在合同号contrNo：[" + contrNo + "]和账期stmtNo：" + req.getStmtNo() + "的期供信息");
                context.setRespInfo(resp);
                return ExecuteStatus.STOP;
            }
            boolean isEnd = true;
            for (ClsTerm clsTerm : clsTermList) {
                if(!clsTerm.getTermStatus().isEnd()){
                    isEnd = false;
                    break;
                }
            }
            if(isEnd){
                resp.setRespCode("8920");
                resp.setRespDesc("uid：[" + req.getUid() + "]账期：["+req.getStmtNo()+"]已无欠款,请勿再次发起还款");
                context.setRespInfo(resp);
                return ExecuteStatus.STOP;
            }
            context.setClsTermList(clsTermList);
            List<String> stringList = orderManager.journeyOrder(clsTermList.stream().map(item -> item.getBillNo()).collect(Collectors.toList()));
            if (!Objects.isNull(stringList) && stringList.size() != 0) {
                resp.setRespCode("8920");
                resp.setRespDesc("合同号:[" + req.getContrNo() + "],账期[" + req.getStmtNo() + "]存在在途订单借据号：[" + stringList.toString() + "]");
                context.setRespInfo(resp);
                return ExecuteStatus.STOP;
            }
        }
        context.getLoanInfo().setProcessDate(globalManagementService.getSystemStatus().getBizDateTime());

        return ExecuteStatus.CONTINUE;
    }

}