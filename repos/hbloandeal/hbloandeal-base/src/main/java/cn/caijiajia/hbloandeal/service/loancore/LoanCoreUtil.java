package cn.caijiajia.hbloandeal.service.loancore;


import cn.caijiajia.hbloandeal.service.LoanCoreService;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.model.tnq.ContractInfoFeign;
import cn.sunline.feignclient.model.tnq.TNQContractReqFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import cn.sunline.feignclient.model.tnt.stmt.TermListFeign;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Sets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;


@Slf4j
@Service
public class LoanCoreUtil {

    public static final String ENJOY_PAY = "ENJOY_PAY";

    public static final String RANG_C = "C";

    public static final String RANG_T = "T";

    public static final String PAY_FLAG_Y = "Y";

    @Autowired
    private LoanCoreService loanCoreService;

    //获取用户最早一笔的待还信息
    public StmtListFeign getFirstLeftAmount(String uid) {
        String contrNo = loanCoreService.queryEnjoyPayContractNo(uid);

        TNTStmtQueryRespFeign allTNTStmt = loanCoreService.queryBillInfo(contrNo, null, null);
        if (null == allTNTStmt || CollectionUtils.isEmpty(allTNTStmt.getStmtList())) {
            return null;
        }

        List<StmtListFeign> haveLeftAmountLists = allTNTStmt.getStmtList().stream()
                .sorted(Comparator.comparing(StmtListFeign::getStmtNo))
                .filter(stmtList -> stmtList.getStmtLeftAmt() > 0)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(haveLeftAmountLists)) {
            return haveLeftAmountLists.get(0);
        }
        return null;
    }

    /**
     * 判断X月账单是否有处理中的订单
     *
     * @param uid
     * @param stmtNo
     * @return
     */
    public boolean havePayingStatusLoan(String uid,String stmtNo){
        //调用合同详情
        TNQContractReqFeign req = new TNQContractReqFeign();
        req.setUid(uid);
        req.setRange(RANG_T);
        TNQContractRespFeign contractResp =loanCoreService.queryContractInfo(req);
        final AtomicBoolean havePaying = new AtomicBoolean(false);
        List<ContractInfoFeign> contractList = contractResp.getContrList();
        if (CollectionUtils.isNotEmpty(contractList)){
            contractList.forEach(x ->{
                if (CollectionUtils.isNotEmpty(x.getLoanList())){
                    x.getLoanList().forEach(y -> {
                        if (CollectionUtils.isNotEmpty(y.getTermList())){
                            y.getTermList().forEach(z ->{
                                if(stmtNo.equals(z.getStmtNo()) && PAY_FLAG_Y.equals(z.getPayFlag())) {
                                    havePaying.set(true);
                                }
                            });
                        }
                    });
                }
            });
        }
        return havePaying.get();
    }

    /**
     * 根据账期获取账单信息
     *
     * @param uid
     * @param billCycleList
     * @return
     */
    public List<String> getBillOrderNos(String uid, List<String> billCycleList) {
        String contrNo = loanCoreService.queryEnjoyPayContractNo(uid);
        if (CollectionUtils.isNotEmpty(billCycleList) && StringUtils.isNotEmpty(contrNo)) {
            TNTStmtQueryRespFeign stmtQueryRespFeign = loanCoreService.queryBillInfo(contrNo, RepayStatus.U.name(), billCycleList);
            if (stmtQueryRespFeign != null && CollectionUtils.isNotEmpty(stmtQueryRespFeign.getStmtList())) {
                Set<String> orderNoSet = Sets.newHashSet();
                Set<String> planNoSet = Sets.newHashSet();
                stmtQueryRespFeign.getStmtList().forEach(stmtListFeign -> planNoSet.addAll(stmtListFeign.getTermList().stream().map(TermListFeign::getTermId).collect(Collectors.toSet())));
                TNQContractReqFeign req = new TNQContractReqFeign();
                req.setUid(uid);
                req.setBillNos(Lists.newArrayList(orderNoSet));
                req.setRange(RANG_T);
                TNQContractRespFeign contractResp =loanCoreService.queryContractInfo(req);
                if (contractResp != null && CollectionUtils.isNotEmpty(contractResp.getContrList())) {
                    contractResp.getContrList().stream().filter(contractInfoFeign -> CollectionUtils.isNotEmpty(contractInfoFeign.getLoanList()))
                            .map(ContractInfoFeign::getLoanList).collect(Collectors.toList())
                            .stream().flatMap(Collection::stream).collect(Collectors.toList())
                            .stream().filter(loanInfoItemFeign -> CollectionUtils.isNotEmpty(loanInfoItemFeign.getTermList())).forEach(loanInfoItemFeign -> {
                        if (CollectionUtils.isNotEmpty(loanInfoItemFeign.getTermList())) {
                            loanInfoItemFeign.getTermList().forEach(loanTermItemFeign -> {
                                if (planNoSet.contains(loanTermItemFeign.getTermId()) && (TermStatus.U.equals(loanTermItemFeign.getTermStatus())
                                        || TermStatus.X.equals(loanTermItemFeign.getTermStatus())
                                        || TermStatus.O.equals(loanTermItemFeign.getTermStatus()))) {
                                    orderNoSet.add(loanInfoItemFeign.getBillNo());
                                }
                            });
                        }
                    });
                } else {
                    stmtQueryRespFeign.getStmtList().forEach(stmtListFeign -> orderNoSet.addAll(stmtListFeign.getTermList().stream().map(TermListFeign::getBillNo).collect(Collectors.toSet())));
                }

                return Lists.newArrayList(orderNoSet);
            }
        }
        return null;
    }

}
