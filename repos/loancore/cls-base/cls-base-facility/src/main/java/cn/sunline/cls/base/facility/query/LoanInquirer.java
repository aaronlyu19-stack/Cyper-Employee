package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.query.arch.ClsTermQueryService;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanExt;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.enums.*;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Function;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 借据类通用查询
 *
 * @author yuyang
 * @see {@link cn.sunline.cls.base.facility.constants.ReadMe}
 */
@Service
public class LoanInquirer {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    private QClsTxnAdjReg qTxnAdjReg = QClsTxnAdjReg.clsTxnAdjReg;
    private QClsLoanFeeDef qLoanFeeDef = QClsLoanFeeDef.clsLoanFeeDef;
    private QClsLoanDef qLoanDef = QClsLoanDef.clsLoanDef;
    private QClsLoanReg qLoanReg = QClsLoanReg.clsLoanReg;
    private QClsTermFee qTermFee = QClsTermFee.clsTermFee;
    private QClsLoan qLoan = QClsLoan.clsLoan;
    private QClsTerm qTerm = QClsTerm.clsTerm;
    private QClsStmt qClsStmt = QClsStmt.clsStmt;
    private QClsLoanTag qClsLoanTag = QClsLoanTag.clsLoanTag;
    private QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;
    QClsLedgerSeq qClsLedgerSeq = QClsLedgerSeq.clsLedgerSeq;
    private QClsLoanExt qClsLoanExt = QClsLoanExt.clsLoanExt;
    private QClsTermExt qClsTermExt = QClsTermExt.clsTermExt;
    private QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;
    private QClsLoanMonitor qClsLoanMonitor = QClsLoanMonitor.clsLoanMonitor;

    @Autowired
    private RClsLoanExt rClsLoanExt;

    @Autowired
    private OrderManager orderManager;

    @Autowired
    private LoanCutMsgManager loanCutMsgManager;
    @Autowired
    private ClsTermQueryService clsTermQueryService;

    /**
     * 按借据号查询借据
     *
     * @param billNo
     * @return
     */
    public ClsLoan findLoanByBillNo(String billNo) {
        ClsLoan loan = new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.billNo.eq(billNo)).fetchFirst();
        logger.trace("findLoanByBillNo, size={}", loan == null ? "0" : "1");
        return loan;
    }


    /**
     * 按借据号查询借据
     *
     * @param billNos
     * @return
     */
    public List<ClsLoan> findLoanByBillNos(List<String> billNos) {
        return new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.billNo.in(billNos)).fetch();
    }


    /**
     * 按外部授权流水号查询借据
     *
     * @param exBizOrderId
     * @return
     */
    public ClsLoan findLoanByExBizOrderId(String exBizOrderId) {
        ClsLoan loan = new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.exBizOrderId.eq(exBizOrderId)).fetchOne();
        logger.trace("findLoanByExBizOrderId, size={}", loan == null ? "0" : "1");
        return loan;
    }

    /**
     * 根据合同号查询借据
     *
     * @param contrNo
     * @return
     */
    public List<ClsLoan> findLoansByContrNo(String contrNo) {
        List<ClsLoan> loans = new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.loanAcctNo.eq(contrNo)).fetch();
        logger.trace("findLoansByContrNo, size={}", CollectionUtils.isEmpty(loans) ? 0 : loans.size());
        return loans;
    }

    /**
     * 根据合同号查询借据
     *
     * @param uid
     * @return
     */
    public List<ClsLoan> findLoansByUidAndBusinessType(String uid, String businessType) {
        List<ClsLoan> loans = new JPAQueryFactory(em).selectFrom(qLoan)
                .where(qLoan.uid.eq(uid), qLoan.businessType.eq(businessType))
                .fetch();
        logger.trace("findLoansByUidAndBusinessType, size={}", CollectionUtils.isEmpty(loans) ? 0 : loans.size());
        return loans;
    }

    /**
     * 按借据号查询给定期供
     *
     * @param billNo
     * @param termNo
     * @return
     */
    public ClsTerm findCurrTermByBillNo(String billNo, Integer termNo) {
        ClsTerm term = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.billNo.eq(billNo), qTerm.termNo.eq(termNo)).fetchOne();
        logger.trace("findCurrTermByBillNo, size={}", term == null ? "0" : "1");
        return term;
    }

    /**
     * 按借据号查询所有期供
     *
     * @param billNo
     * @return
     */
    public List<ClsTerm> findTermByBillNo(String billNo) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.billNo.eq(billNo)).orderBy(qTerm.termNo.asc().nullsFirst()).fetch();
        logger.trace("findTermByBillNo, size={}", termList.size());
        return termList;
    }

    /**
     * 按合同号查询所有期供
     *
     * @param contrNo
     * @return
     */
    public List<ClsTerm> findTermByContrNo(String contrNo) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.loanAcctNo.eq(contrNo)).orderBy(qTerm.termNo.asc().nullsFirst()).fetch();
        logger.trace("findTermByContrNo, size={}", termList.size());
        return termList;
    }

    /**
     * 根据合同号查询并按期供号排序的所有期供信息。
     * 使用JPAQueryFactory查询满足条件的期供信息列表，如果列表不为空，则对其进行排序。
     *
     * @param contrNo 合同号，用于查询相关的期供信息。
     * @return 返回一个按期供号排序的期供信息列表。如果查询结果为空，则返回空列表。
     */
    public List<ClsTerm> findSortedTermByContrNo(String contrNo) {
        // 根据合同号查询所有的期供信息
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.loanAcctNo.eq(contrNo)).fetch();

        // 如果查询结果不为空，则对期供信息列表按期供号进行排序
        if (!CollectionUtils.isEmpty(termList)) {
            termList.sort(Comparator.comparing(ClsTerm::getId));
            termList.sort(Comparator.comparing(ClsTerm::getTermNo));
        }

        return termList;
    }


    /**
     * 按合同号和账期查询所有期供
     *
     * @param contrNo 合同号
     * @param stmtNos 账期号列表
     * @return
     */
    public List<ClsTerm> findStmtTerms(String contrNo, List<String> stmtNos) {
        return new JPAQueryFactory(em)
                .selectFrom(qTerm)
                .where(qTerm.loanAcctNo.eq(contrNo), qTerm.stmtNo.in(stmtNos))
                .fetch();
    }

    /**
     * 按借据号集合查询所有期供
     *
     * @param billNoList
     * @return
     */
    public List<ClsTerm> findTermByBillNoList(List<String> billNoList) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.billNo.in(billNoList)).orderBy(qTerm.termNo.asc().nullsFirst()).fetch();
        logger.trace("findTermByBillNo, size={}", termList.size());
        return termList;
    }

    /**
     * 按借据号集合查询所有期供
     *
     * @param billNoList
     * @return
     */
    public Map<String, Map<Integer, ClsTerm>> findTermByBillNos(List<String> billNoList) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.billNo.in(billNoList)).fetch();
        logger.trace("findTermByBillNo, size={}", termList.size());
        Map<String, Map<Integer, ClsTerm>> termMaps = new HashMap<>(KcNumberUtils.preventDilatation(termList.size()));
        for (ClsTerm clsTerm : termList) {
            if (termMaps.get(clsTerm.getBillNo()) == null) {
                Map<Integer, ClsTerm> map = new HashMap<>();
                map.put(clsTerm.getTermNo(), clsTerm);
                termMaps.put(clsTerm.getBillNo(), map);
            } else {
                if (termMaps.get(clsTerm.getBillNo()).get(clsTerm.getTermNo()) == null) {
                    termMaps.get(clsTerm.getBillNo()).put(clsTerm.getTermNo(), clsTerm);
                }
            }
        }
        return termMaps;
    }


    /**
     * 按合同号和账期查询所有期供
     *
     * @param contrNo 合同号
     * @param stmtNo  账期
     * @return
     */
    public List<ClsTerm> findTermByContrNoAndStmtNo(String contrNo, String stmtNo) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.loanAcctNo.eq(contrNo), qTerm.stmtNo.eq(stmtNo)).fetch();
        logger.trace("findTermByContrNoAndStmtNo, size={}", termList.size());
        return termList;
    }


    /**
     * 按合同号和还款日期查询所有期供
     *
     * @param contrNo    合同号
     * @param pmtDueDate 还款日期
     * @return
     */
    public List<ClsTerm> findTermByContrNoAndPmtDate(String contrNo, Date pmtDueDate) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.loanAcctNo.eq(contrNo), qTerm.pmtDueDate.eq(pmtDueDate)).fetch();
        logger.trace("findTermByContrNoAndPmtDate, size={}", termList.size());
        return termList;
    }

    /**
     * 按客户唯一标识和账期查询所有期供
     *
     * @param uid
     * @param stmtNo
     * @return
     */
    public List<ClsTerm> findTermByUidAndStmtNo(String uid, String stmtNo) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.uid.eq(uid), qTerm.stmtNo.eq(stmtNo)).fetch();
        logger.trace("findTermByContrNoAndStmtNo, size={}", termList.size());
        return termList;
    }

    /**
     * 查询账单下未结清订单
     * 排期出让和预出让分期
     *
     * @param uid
     * @param stmtNos
     * @return
     */
    public List<ClsTerm> findUnSettleTermByUidAndStmtNo(String uid, List<String> stmtNos) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm)
                .where(qTerm.uid.eq(uid), qTerm.stmtNo.in(stmtNos), qTerm.termStatus.in(Lists.newArrayList(TermStatus.U, TermStatus.X, TermStatus.O)))
                .fetch();
        if (!CollectionUtils.isEmpty(termList)) {
            List<String> termIds = termList.stream().map(ClsTerm::getTermId).distinct().collect(Collectors.toList());
            List<String> uids = termList.stream().map(ClsTerm::getUid).distinct().collect(Collectors.toList());
            List<ClsTermTag> clsTermTags = this.findClsTermTagByTermIds(uids, termIds);
            Map<String, List<ClsTermTag>> termTagGroup = clsTermTags.stream().collect(Collectors.groupingBy(ClsTermTag::getTermId));
            return termList.stream().filter(clsTerm -> !this.checkTermSold(clsTerm.getTermId(), termTagGroup)).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    /**
     * 查询账单下未结清订单
     * 排期出让和预出让分期
     *
     * @param uid
     * @return
     */
    public List<ClsTerm> findUnSettleTermByUid(String uid) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm)
                .where(qTerm.uid.eq(uid), qTerm.termStatus.in(Lists.newArrayList(TermStatus.U, TermStatus.X, TermStatus.O)))
                .fetch();
        if (!CollectionUtils.isEmpty(termList)) {
            List<String> termIds = termList.stream().map(ClsTerm::getTermId).distinct().collect(Collectors.toList());
            List<String> uids = termList.stream().map(ClsTerm::getUid).distinct().collect(Collectors.toList());
            List<ClsTermTag> clsTermTags = this.findClsTermTagByTermIds(uids, termIds);
            Map<String, List<ClsTermTag>> termTagGroup = clsTermTags.stream().collect(Collectors.groupingBy(ClsTermTag::getTermId));
            return termList.stream().filter(clsTerm -> !this.checkTermSold(clsTerm.getTermId(), termTagGroup)).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }

    /**
     * 判断分期是否打了出让标和预出让标
     *
     * @param termId
     * @param termTagGroup
     * @return
     */
    public boolean checkTermSold(String termId, Map<String, List<ClsTermTag>> termTagGroup) {
        if (!CollectionUtils.isEmpty(termTagGroup) && termTagGroup.containsKey(termId)) {
            final List<ClsTermTag> clsTermTags = termTagGroup.get(termId);
            return clsTermTags.stream()
                    .anyMatch(clsTermTag -> TagType.PRE_SOLD.name().equals(clsTermTag.getProcessTagType()) || TagType.SOLD.name().equals(clsTermTag.getHandleTagType()));
        }
        return false;
    }

    /**
     * 根据借据号和余额类型查询指定BNP
     *
     * @param billNo
     * @param loanFeeCd
     * @return
     * @author chenpengyu 13526652680
     * 2017年3月24日 下午1:57:04
     */
    public ClsTermFee findTermFeeByBillNo(String billNo, Integer termNo, String loanFeeCd) {
        ClsTermFee fee = new JPAQueryFactory(em).selectFrom(qTermFee).where(qTermFee.billNo.eq(billNo), qTermFee.termNo.eq(termNo), qTermFee.loanFeeCd.eq(loanFeeCd)).fetchOne();
        logger.trace("findTermFeeByBillNo, size={}", fee == null ? "0" : "1");
        return fee;
    }

    /**
     * 根据借据号查询所有BNP
     *
     * @author chenpengyu 13526652680
     * 2017年3月24日 下午1:57:04
     */
    public List<ClsTermFee> findTermFeeListByBillNo(String billNo) {
        List<ClsTermFee> feeList = new JPAQueryFactory(em).selectFrom(qTermFee).where(qTermFee.billNo.eq(billNo)).orderBy(qTermFee.termNo.asc()).fetch();
        logger.trace("findTermFeeListByBillNo, size={}", feeList.size());
        return feeList;
    }

    /**
     * 按借据号查询已到期的期供 包括完成、逾期、代偿、核销
     *
     * @param billNo
     * @return
     */
    public List<ClsTerm> findDueTerm(String billNo) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.billNo.eq(billNo), qTerm.termStatus.ne(TermStatus.U)).orderBy(qTerm.termNo.asc().nullsFirst()).fetch();
        logger.trace("findOverDueTermByBillNo, size={}", termList.size());
        return termList;
    }

    /**
     * 按借据号查询转出期供
     *
     * @param billNo
     * @return
     */
    public ClsTerm findXfrOutTermByBillNo(String billNo) {
        ClsTerm term = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.billNo.eq(billNo), qTerm.termType.eq(TermType.J)).fetchOne();
        logger.trace("findXfrOutTermByBillNo, size={}", term == null ? "0" : "1");
        return term;
    }

    /**
     * 按借据号查询给定期供费用
     *
     * @param billNo
     * @param termNo
     * @return
     */
    public Map<String, ClsTermFee> findCurrTermFeeByBillNo(String billNo, Integer termNo) {
        List<ClsTermFee> termFeeList = new JPAQueryFactory(em).selectFrom(qTermFee).where(qTermFee.billNo.eq(billNo), qTermFee.termNo.eq(termNo)).fetch();
        logger.trace("queryCurrTermFeeByBillNo, size={}", termFeeList.size());

        Map<String, ClsTermFee> termFeeMap = Maps.uniqueIndex(termFeeList, new Function<ClsTermFee, String>() {
            @Override
            public String apply(ClsTermFee termFee) {
                return termFee.getTermNo() + termFee.getLoanFeeCd();
            }
        });
        return termFeeMap;
    }

    /**
     * 根据bill和期数范围查询费用
     *
     * @param billNo
     * @return
     */
    public Map<String, ClsTermFee> findTermFeeByBillNo(String billNo) {
        List<ClsTermFee> termFeeList = new JPAQueryFactory(em).selectFrom(qTermFee)
                .where(qTermFee.billNo.eq(billNo))
                .orderBy(qTermFee.termNo.asc(), qTermFee.loanFeeCd.asc())
                .fetch();

        Map<String, ClsTermFee> termFeeMap = Maps.newLinkedHashMap();
        StringBuilder sb = new StringBuilder(20);
        for (ClsTermFee termFee : termFeeList) {
            sb.setLength(0);
            termFeeMap.put(sb.append(termFee.getTermNo()).append(Constants.TERM_FEE_SPLIT).append(termFee.getLoanFeeCd()).toString(), termFee);
        }
        return termFeeMap;
    }


    /**
     * 根据合同号和账期查询费用
     *
     * @param contrNo 合同号
     * @param stmtNo  账期
     * @return
     */
    public Map<String, ClsTermFee> findTermFeeByContrNoAndStmtNo(String contrNo, String stmtNo) {
        List<ClsTermFee> termFeeList = new JPAQueryFactory(em).selectFrom(qTermFee)
                .where(qTermFee.loanAcctNo.eq(contrNo), qTermFee.stmtNo.eq(stmtNo))
                .orderBy(qTermFee.termNo.asc(), qTermFee.loanFeeCd.asc())
                .fetch();

        Map<String, ClsTermFee> termFeeMap = Maps.newLinkedHashMap();
        StringBuilder sb = new StringBuilder(20);
        for (ClsTermFee termFee : termFeeList) {
            sb.setLength(0);
            termFeeMap.put(sb.append(termFee.getTermNo()).append(Constants.TERM_FEE_SPLIT).append(termFee.getLoanFeeCd()).toString(), termFee);
        }
        return termFeeMap;
    }

    /**
     * 根据合同号查询loan列表
     *
     * @param contrNo
     * @return
     */
    public List<ClsLoan> findLoanByContrNo(String contrNo) {
        List<ClsLoan> list = new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.loanAcctNo.eq(contrNo)).fetch();
        logger.trace("findLoanByContrNo, size={}", list.size());
        return list;
    }

    /**
     * 根据ids查询loan列表
     *
     * @param ids
     * @return
     */
    public List<ClsLoan> findLoansByIds(List<Long> ids) {
        List<ClsLoan> list = new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.id.in(ids)).fetch();
        logger.trace("findLoanByContrNo, size={}", list.size());
        return list;
    }

    /**
     * 根据uid查询loan列表
     *
     * @param uid
     * @return
     */
    public List<ClsLoan> findLoanByUid(String uid) {
        List<ClsLoan> list = new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.uid.eq(uid)).fetch();
        return list;
    }

    /**
     * 根据uid查询loan列表
     *
     * @param uids
     * @return
     */
    public List<ClsLoan> findLoanByUids(List<String> uids) {
        List<ClsLoan> list = new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.uid.in(uids)).fetch();
        return list;
    }

    /**
     * 根据合同号查询未到期loan列表
     *
     * @param contrNo
     * @param processDate
     * @return
     */
    public List<ClsLoan> findLoanByContrNo(String contrNo, Date processDate) {
        List<ClsLoan> list = new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.loanAcctNo.eq(contrNo), qLoan.expireDate.goe(processDate)).fetch();
        logger.trace("findLoanByContrNo, size={}", list.size());
        return list;
    }

    /**
     * 根据合同号查询未结清的loan
     * TODO 不能仅仅判断S 余老板说先这样写
     *
     * @param contrNo
     * @return
     * @author chenpengyu 13526652680
     * 2017年5月15日 下午12:02:01
     */
    public List<ClsLoan> findUnSettleLoanByContrNo(String contrNo) {
        List<ClsLoan> list = new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.loanAcctNo.eq(contrNo), qLoan.loanStatus.ne(LoanStatus.S)).fetch();
        logger.trace("findUnSettleLoanByContrNo, size={}", list.size());
        return list;
    }

    /**
     * 根据loanRegId查loanReg
     *
     * @param loanRegId
     * @return
     * @author chenpengyu 13526652680
     * 2017年5月3日 下午4:56:47
     */
    public ClsLoanReg findLoanRegByRegId(String loanRegId) {
        ClsLoanReg loanReg = new JPAQueryFactory(em).selectFrom(qLoanReg).where(qLoanReg.loanRegId.eq(loanRegId)).fetchOne();
        logger.trace("findLoanRegByRegId, size:[{}]", loanReg == null ? "0" : "1");
        return loanReg;
    }

    /**
     * 根据支付订单号查询
     *
     * @param orderId
     * @return
     */
    public ClsLoanReg findLoanRegByOrderId(String orderId) {
        ClsLoanReg loanReg = new JPAQueryFactory(em).selectFrom(qLoanReg).where(qLoanReg.orderId.eq(orderId)).fetchOne();
        logger.trace("findLoanRegByOrderId, size={}", loanReg == null ? "0" : "1");
        return loanReg;
    }

    /**
     * 根据外部订单号查询
     *
     * @param exBizOrderId
     * @return
     */
    public ClsLoanReg findLoanRegByExBizOrderId(String exBizOrderId) {
        ClsLoanReg loanReg = new JPAQueryFactory(em).selectFrom(qLoanReg).where(qLoanReg.exBizOrderId.eq(exBizOrderId)).fetchOne();
        logger.trace("findLoanRegByExBizOrderId, size={}", loanReg == null ? "0" : "1");
        return loanReg;
    }

    public ClsLoanReg findLoanReg(String exBizOrderId, LoanAction action) {
        ClsLoanReg reg = new JPAQueryFactory(em).selectFrom(qLoanReg).where(qLoanReg.exBizOrderId.eq(exBizOrderId), qLoanReg.loanAction.eq(action)).fetchOne();
        logger.trace("findLoanRegByBillNo, size={}", reg == null ? "0" : "1");
        return reg;
    }

    /**
     * 判断cls_loan_reg中是否存在该借据号
     *
     * @param billNo
     */
    public void queryLoanReg(String billNo) {
        String orderNo = new JPAQueryFactory(em).selectFrom(qLoanReg).select(qLoanReg.billNo).where(qLoanReg.billNo.eq(billNo)).fetchFirst();
        if (!Objects.isNull(orderNo)) {
            RespCode.E_001.exception("借据号[biiNo]" + orderNo + "已存在，请勿重复发起");
        }
    }

    public ClsLoanReg findLoanReg(String billNo, LoanAction action, LoanRegStatus loanRegStatus) {
        ClsLoanReg reg = new JPAQueryFactory(em).selectFrom(qLoanReg).where(qLoanReg.billNo.eq(billNo), qLoanReg.loanAction.eq(action), qLoanReg.loanRegStatus.eq(loanRegStatus)).fetchOne();
        logger.trace("findLoanRegByActionAndStatus, size={}", reg == null ? "0" : "1");
        return reg;
    }

    /**
     * 根据外部订单号查询
     *
     * @return
     */
    public List<ClsLoanReg> findLoanRegLendingOnJourney(String contrNo) {
        List<ClsLoanReg> loanRegs = new JPAQueryFactory(em).selectFrom(qLoanReg)
                .where(qLoanReg.loanAcctNo.eq(contrNo),
                        qLoanReg.loanAction.eq(LoanAction.A),
                        qLoanReg.loanRegStatus.in(LoanRegStatus.U, LoanRegStatus.P, LoanRegStatus.F)).fetch();
        logger.trace("findLoanRegLendingOnJourney, size={}", loanRegs.size());
        return loanRegs;
    }


    /**
     * 根据借据号查询
     *
     * @return
     */
    public List<ClsLoanReg> findLoanRegAdvSettleOffline(String billNo, Date postDate) {
        List<ClsLoanReg> loanRegs = new JPAQueryFactory(em).selectFrom(qLoanReg)
                .where(qLoanReg.actionDate.eq(postDate),
                        qLoanReg.billNo.eq(billNo),
                        qLoanReg.orderId.isNull(),
                        qLoanReg.loanAction.eq(LoanAction.S),
                        qLoanReg.loanRegStatus.eq(LoanRegStatus.S)).fetch();
        logger.trace("findLoanRegAdvSettleOffline, size={}", loanRegs.size());
        return loanRegs;
    }

    /**
     * 根据billno查询在途的loanReg
     *
     * @param billNo
     * @return
     */
    public List<ClsLoanReg> findLoanRegOnJourney(String billNo) {
        List<ClsLoanReg> loanRegs = new JPAQueryFactory(em).selectFrom(qLoanReg)
                .where(qLoanReg.billNo.eq(billNo),
                        qLoanReg.loanRegStatus.in(LoanRegStatus.U, LoanRegStatus.P)).fetch();
        logger.trace("findLoanRegOnJourney, size={}", loanRegs.size());
        return loanRegs;
    }

    /**
     * 根据合同和借据号查 LoanReg
     *
     * @param billNo
     * @return
     * @author chenpengyu 13526652680
     * 2017年4月28日 下午4:28:59
     */
    public ClsLoanReg findLoanReg(String contrNo, String billNo, LoanAction action) {
        ClsLoanReg reg = new JPAQueryFactory(em).selectFrom(qLoanReg).where(qLoanReg.loanAcctNo.eq(contrNo), qLoanReg.billNo.eq(billNo), qLoanReg.loanAction.eq(action)).orderBy(qTerm.termNo.asc()).fetchOne();
        logger.trace("findLoanRegByBillNo, size={}", reg == null ? "0" : "1");
        return reg;
    }

    /**
     * 根据借据号查询借据定价
     *
     * @param billNo
     * @return
     */
    public ClsLoanDef findLoanDef(String billNo) {
        ClsLoanDef entity = new JPAQueryFactory(em).selectFrom(qLoanDef).where(qLoanDef.billNo.eq(billNo)).fetchOne();
        logger.trace("findLoanDef, size={}", entity == null ? "0" : "1");
        return entity;
    }

    /**
     * 根据借据注册id查询借据定价
     *
     * @param loanRegId
     * @return
     */
    public ClsLoanDef findLoanDefByLoanRegId(String loanRegId) {
        ClsLoanDef entity = new JPAQueryFactory(em).selectFrom(qLoanDef).where(qLoanDef.loanRegId.eq(loanRegId)).fetchOne();
        logger.trace("findLoanDefByLoanRegId, size={}", entity == null ? "0" : "1");
        return entity;
    }

    /**
     * 根据借据号+费用代码查询借据费用定价
     *
     * @param billNo
     * @param loanFeeCd
     * @return
     */
    public ClsLoanFeeDef findLoanFeeDef(String billNo, String loanFeeCd) {
        ClsLoanFeeDef entity = new JPAQueryFactory(em).selectFrom(qLoanFeeDef).where(qLoanFeeDef.billNo.eq(billNo), qLoanFeeDef.loanFeeCd.eq(loanFeeCd)).fetchOne();
        logger.trace("findLoanFeeDef, size={}", entity == null ? "0" : "1");
        return entity;
    }

    /**
     * 根据借据号查询费用定价列表
     *
     * @param billNo
     * @return
     */
    public List<ClsLoanFeeDef> findLoanFeeDefList(String billNo) {
        List<ClsLoanFeeDef> list = new JPAQueryFactory(em).selectFrom(qLoanFeeDef).where(qLoanFeeDef.billNo.eq(billNo)).fetch();
        logger.trace("findLoanFeeDefList, size={}", list == null ? "0" : "1");
        return list;
    }

    /**
     * 根据借据注册id查询费用定价列表
     *
     * @param loanRegId
     * @return
     */
    public List<ClsLoanFeeDef> findLoanFeeDefListByLoanRegId(String loanRegId) {
        List<ClsLoanFeeDef> list = new JPAQueryFactory(em).selectFrom(qLoanFeeDef).where(qLoanFeeDef.loanRegId.eq(loanRegId)).fetch();
        logger.trace("findLoanFeeDefListByLoanRegId, size={}", list == null ? "0" : "1");
        return list;
    }

    /**
     * 根据合同号查询所有转入期供 并转成Map - key = billNo
     *
     * @return
     * @author chenpengyu 13526652680
     * 2017年3月24日 下午1:47:23
     */
    public Map<String, List<ClsTerm>> findXfrinTermMapByContrNo(String contrNo) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.loanAcctNo.eq(contrNo), qTerm.termType.in(TermType.L, TermType.Q)).orderBy(qTerm.termNo.asc()).fetch();
        logger.trace("findTermMapByContrNbr, size={}", termList.size());
        Map<String, List<ClsTerm>> res = new HashMap<String, List<ClsTerm>>();

        for (ClsTerm term : termList) {
            String key = term.getBillNo();
            List<ClsTerm> list = res.get(key);
            if (list == null) {
                List<ClsTerm> newList = new ArrayList<ClsTerm>();
                newList.add(term);
                res.put(key, newList);
            } else {
                list.add(term);
                res.put(key, list);
            }
        }
        return res;
    }

    /**
     * 根据合同号查询所有BNP并转成Map - key = billNo + term;
     *
     * @param contrNo
     * @return
     * @author chenpengyu 13526652680
     * 2017年3月24日 下午1:57:04
     */
    public Map<String, List<ClsTermFee>> findTermFeeMapByContrNo(String contrNo) {
        List<ClsTermFee> feeList = new JPAQueryFactory(em).selectFrom(qTermFee).where(qTermFee.loanAcctNo.eq(contrNo)).orderBy(qTermFee.termNo.asc()).fetch();
        logger.trace("findTermFeeMapByContrNbr, size={}", feeList.size());
        Map<String, List<ClsTermFee>> res = new HashMap<String, List<ClsTermFee>>();

        for (ClsTermFee fee : feeList) {
            String key = fee.getBillNo() + fee.getTermNo().toString();
            List<ClsTermFee> list = res.get(key);
            if (list == null) {
                List<ClsTermFee> newList = new ArrayList<ClsTermFee>();
                newList.add(fee);
                res.put(key, newList);
            } else {
                list.add(fee);
                res.put(key, list);
            }
        }
        return res;
    }

    /**
     * 根据合同号查询所有loanFeeDef并转成Map - key = billNo;
     *
     * @param contrNo
     * @return
     */
    public Map<String, List<ClsLoanFeeDef>> findLoanFeeDefByContrNo(String contrNo) {
        List<ClsLoanFeeDef> loanFeeDefList = new JPAQueryFactory(em).selectFrom(qLoanFeeDef).where(qLoanFeeDef.loanAcctNo.eq(contrNo)).fetch();
        Map<String, List<ClsLoanFeeDef>> resp = new HashMap<String, List<ClsLoanFeeDef>>();
        for (ClsLoanFeeDef loanFeeDef : loanFeeDefList) {
            List<ClsLoanFeeDef> tmp = resp.get(loanFeeDef.getBillNo());
            if (tmp == null) {
                tmp = new ArrayList<>();
            }
            tmp.add(loanFeeDef);
            resp.put(loanFeeDef.getBillNo(), tmp);
        }
        return resp;
    }

    /**
     * 根据借据号查询自定义费Map
     *
     * @param billNo
     * @return
     */
    public Map<String, ClsTermFee> findTermFeeMapByBillNo(String billNo) {
        List<ClsTermFee> feeList = new JPAQueryFactory(em).selectFrom(qTermFee).where(qTermFee.billNo.eq(billNo)).orderBy(qTermFee.termNo.asc()).fetch();
        logger.trace("findTermFeeMapByBillNo, size={}", feeList.size());
        Map<String, ClsTermFee> termFeeMap = new HashMap<String, ClsTermFee>();
        for (ClsTermFee fee : feeList) {
            String key = new StringBuilder().append(fee.getTermNo()).append(Constants.TERM_FEE_SPLIT).append(fee.getLoanFeeCd()).toString();
            termFeeMap.put(key, fee);
        }
        return termFeeMap;
    }

    /**
     * 加载调账reg
     *
     * @return
     * @author chenpengyu 13526652680
     * 2017年5月4日 下午3:42:54
     */
    public ClsTxnAdjReg loadTxnAdjReg(String txnRegId) {
        ClsTxnAdjReg txnReg = new JPAQueryFactory(em).selectFrom(qTxnAdjReg).where(qTxnAdjReg.txnAdjId.eq(txnRegId)).fetchOne();
        logger.trace("loadTxnAdjReg, size:[{}]", txnReg == null ? "0" : "1");
        return txnReg;
    }

    /**
     * 加载调账reg根据ID
     *
     * @return
     * @author chenpengyu 13526652680
     * 2017年5月4日 下午3:42:54
     */
    public ClsTxnAdjReg loadTxnAdjRegById(Long id) {
        ClsTxnAdjReg txnReg = new JPAQueryFactory(em).selectFrom(qTxnAdjReg).where(qTxnAdjReg.id.eq(id)).fetchOne();
        logger.trace("loadTxnAdjReg, size:[{}]", txnReg == null ? "0" : "1");
        return txnReg;
    }

    /**
     * 加载未还的期数，最大到maxTermNo
     * 不查询随借随还转出、溢缴款、趸交期
     *
     * @param billNo
     * @param maxTermNo
     * @return
     */
    public List<ClsTerm> findTermUnpaid(String billNo, int maxTermNo) {
        List<ClsTerm> list = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.billNo.eq(billNo), qTerm.termNo.loe(maxTermNo), qTerm.termStatus.ne(TermStatus.S), qTerm.termStatus.ne(TermStatus.C), qTerm.termType.notIn(TermType.D, TermType.J, TermType.P)).fetch();
        logger.trace("findTermUnpaid, size={}", list.size());
        return list;
    }

    /**
     * 根据借据号和期数查询fee
     */
    public ClsTermFee findTermFeeByBillNoAndTermNo(String billNo, Integer termNo) {
        ClsTermFee fee = new JPAQueryFactory(em).selectFrom(qTermFee).where(qTermFee.billNo.eq(billNo), qTermFee.termNo.eq(termNo), qTermFee.jpaVersion.eq(0)).fetchOne();
        return fee;
    }

    /**
     * 根据Uid查询所有转入期供 并转成Map - key = billNo
     *
     * @return
     * @author chenpengyu 13526652680
     * 2017年3月24日 下午1:47:23
     */
    public Map<String, List<ClsTerm>> findXfrinTermMapByUid(String uid) {
//		List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.uid.eq(uid), qTerm.termType.in(TermType.L, TermType.Q)).orderBy(qTerm.termNo.asc()).fetch();
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.uid.eq(uid)).orderBy(qTerm.termNo.asc()).fetch();
        logger.trace("findTermMapByContrNbr, size={}", termList.size());
        Map<String, List<ClsTerm>> res = new HashMap<String, List<ClsTerm>>();

        for (ClsTerm term : termList) {
            String key = term.getBillNo();
            List<ClsTerm> list = res.get(key);
            if (list == null) {
                List<ClsTerm> newList = new ArrayList<ClsTerm>();
                newList.add(term);
                res.put(key, newList);
            } else {
                list.add(term);
                res.put(key, list);
            }
        }
        return res;
    }

    /**
     * 根据Uid查询所有BNP并转成Map - key = billNo + term;
     *
     * @param uid
     * @return
     * @author chenpengyu 13526652680
     * 2017年3月24日 下午1:57:04
     */
    public Map<String, List<ClsTermFee>> findTermFeeMapByUid(String uid) {
        List<ClsTermFee> feeList = new JPAQueryFactory(em).selectFrom(qTermFee).where(qTermFee.uid.eq(uid)).orderBy(qTermFee.termNo.asc()).fetch();
        logger.trace("findTermFeeMapByContrNbr, size={}", feeList.size());
        Map<String, List<ClsTermFee>> res = new HashMap<String, List<ClsTermFee>>();

        for (ClsTermFee fee : feeList) {
            String key = fee.getBillNo() + fee.getTermNo().toString();
            List<ClsTermFee> list = res.get(key);
            if (list == null) {
                List<ClsTermFee> newList = new ArrayList<ClsTermFee>();
                newList.add(fee);
                res.put(key, newList);
            } else {
                list.add(fee);
                res.put(key, list);
            }
        }
        return res;
    }

    /**
     * 根据uid查询所有loanFeeDef并转成Map - key = billNo;
     *
     * @param uid
     * @return
     */
    public Map<String, List<ClsLoanFeeDef>> findLoanFeeDefByUid(String uid) {
        List<ClsLoanFeeDef> loanFeeDefList = new JPAQueryFactory(em).selectFrom(qLoanFeeDef).where(qLoanFeeDef.uid.eq(uid)).fetch();
        Map<String, List<ClsLoanFeeDef>> resp = new HashMap<String, List<ClsLoanFeeDef>>();
        for (ClsLoanFeeDef loanFeeDef : loanFeeDefList) {
            List<ClsLoanFeeDef> tmp = resp.get(loanFeeDef.getBillNo());
            if (tmp == null) {
                tmp = new ArrayList<>();
            }
            tmp.add(loanFeeDef);
            resp.put(loanFeeDef.getBillNo(), tmp);
        }
        return resp;
    }

    /**
     * 通过合同号加载所有的账单
     *
     * @param contrNo
     * @return
     */
    public List<ClsStmt> findStmtByContrNo(String contrNo) {
        List<ClsStmt> list = new JPAQueryFactory(em).selectFrom(qClsStmt).where(qClsStmt.loanAcctNo.eq(contrNo)).fetch();
        logger.trace("findStmtByContrNo, size={}", list.size());
        return list;
    }

    /**
     * 通过合同号加载所有的账单
     *
     * @param contrNos
     * @return
     */
    public List<ClsStmt> findStmtByContrNos(List<String> contrNos) {
        List<ClsStmt> list = new JPAQueryFactory(em).selectFrom(qClsStmt).where(qClsStmt.loanAcctNo.in(contrNos)).fetch();
        logger.trace("findStmtByContrNo, size={}", list.size());
        return list;
    }

    /**
     * 通过uid加载所有的账单
     *
     * @param uid
     * @return
     */
    public List<ClsStmt> findStmtByUid(String uid) {
        return new JPAQueryFactory(em).selectFrom(qClsStmt).where(qClsStmt.uid.eq(uid)).fetch();
    }

    /**
     * 通过合同号加载所有的账单
     *
     * @param contrNo
     * @return
     */
    public Map<Date, ClsStmt> findStmtsByContrNo(String contrNo) {
        List<ClsStmt> list = new JPAQueryFactory(em).selectFrom(qClsStmt).where(qClsStmt.loanAcctNo.eq(contrNo)).fetch();
        logger.trace("findStmtByContrNo, size={}", list.size());
        Map<Date, ClsStmt> map = new HashMap<>();
        if (!CollectionUtils.isEmpty(list)) {
            for (ClsStmt clsStmt : list) {
                map.put(clsStmt.getPmtDueDate(), clsStmt);
            }
        }
        return map;
    }

    /**
     * 通过合同号加载所有的账单
     *
     * @param contrNo
     * @return
     */
    public Map<String, ClsStmt> findStmtMapByContrNo(String contrNo) {
        List<ClsStmt> list = new JPAQueryFactory(em).selectFrom(qClsStmt).where(qClsStmt.loanAcctNo.eq(contrNo)).fetch();
        logger.trace("findStmtByContrNo, size={}", list.size());
        Map<String, ClsStmt> map = new HashMap<>();
        if (!CollectionUtils.isEmpty(list)) {
            for (ClsStmt clsStmt : list) {
                map.put(clsStmt.getStmtNo(), clsStmt);
            }
        }
        return map;
    }

    /**
     * 根据Uid查询所有转入期供 并转成Map - key = billNo
     * 改为内存排序
     * @param billNos 订单号
     * @param uids 用户uid
     * @return 分期列表
     * @author chenpengyu 13526652680
     * 2017年3月24日 下午1:47:23
     */
    public Map<String, List<ClsTerm>> findXfrinTermMapByBillNos(List<String> billNos, List<String> uids) {
        List<ClsTerm> termList = clsTermQueryService.groupQueryClsTerms(billNos,uids);
        if (!CollectionUtils.isEmpty(termList)) {
            termList.sort(Comparator.comparing(ClsTerm::getTermNo));
        }

        Map<String, List<ClsTerm>> res = new HashMap<String, List<ClsTerm>>(KcNumberUtils.preventDilatation(billNos.size()));

        for (ClsTerm term : termList) {
            String key = term.getBillNo();
            List<ClsTerm> list = res.get(key);
            if (list == null) {
                List<ClsTerm> newList = new ArrayList<ClsTerm>();
                newList.add(term);
                res.put(key, newList);
            } else {
                list.add(term);
                res.put(key, list);
            }
        }
        return res;
    }

    /**
     * 根据billNos查询所有ClsLoanReg并转成Map - key = billNo;
     *
     * @param billNos
     * @return
     */
    public Map<String, ClsLoanReg> findClsLoanRegByBillNos(List<String> billNos) {
        List<ClsLoanReg> clsLoanRegList = new JPAQueryFactory(em).selectFrom(qLoanReg).where(qLoanReg.billNo.in(billNos), qLoanReg.loanAction.eq(LoanAction.A)).fetch();
        Map<String, ClsLoanReg> resp = new HashMap<String, ClsLoanReg>();
        for (ClsLoanReg loanReg : clsLoanRegList) {
            resp.put(loanReg.getBillNo(), loanReg);
        }
        return resp;
    }

    /**
     * 根据loanAcctNos查询
     * 并转成map- key:loanAcctNo
     *
     * @param loanAcctNos
     * @return
     */
    public Map<String, ClsLoanAcct> findClsLoanAcctByNo(List<String> loanAcctNos) {
        List<ClsLoanAcct> clsLoanAccts = new JPAQueryFactory(em).selectFrom(qClsContract).where(qClsContract.loanAcctNo.in(loanAcctNos)).fetch();
        if (!CollectionUtils.isEmpty(clsLoanAccts)) {
            return clsLoanAccts.stream().collect(Collectors.toMap(ClsLoanAcct::getLoanAcctNo, clsLoanAcct -> clsLoanAcct));
        }
        return new HashMap<>();
    }

    /**
     * 根据billNos查询所有ClsLoanTag并转成Map - key = billNo;
     *
     * @param billNos
     * @return
     */
    public Map<String, ClsLoanTag> findClsLoanTagByBillNos(List<String> billNos) {
        List<ClsLoanTag> clsLoanTagList = new JPAQueryFactory(em).selectFrom(qClsLoanTag).where(qClsLoanTag.billNo.in(billNos)).fetch();
        Map<String, ClsLoanTag> resp = new HashMap<String, ClsLoanTag>();
        for (ClsLoanTag loanTag : clsLoanTagList) {
            resp.put(loanTag.getBillNo(), loanTag);
        }
        return resp;
    }

    /**
     * 查询订单标签列表
     *
     * @param billNo
     * @return
     */
    public List<ClsLoanTag> findClsLoanTag(String billNo) {
        List<ClsLoanTag> clsLoanTagList = new JPAQueryFactory(em).selectFrom(qClsLoanTag).where(qClsLoanTag.billNo.eq(billNo)).fetch();
        return CollectionUtils.isEmpty(clsLoanTagList) ? Lists.newArrayList() : clsLoanTagList;
    }

    /**
     * 查询订单标签列表
     *
     * @param billNos 订单号列表
     * @return
     */
    public List<ClsLoanTag> findClsLoanTags(List<String> billNos) {
        List<ClsLoanTag> clsLoanTagList = new JPAQueryFactory(em).selectFrom(qClsLoanTag).where(qClsLoanTag.billNo.in(billNos)).fetch();
        return CollectionUtils.isEmpty(clsLoanTagList) ? Lists.newArrayList() : clsLoanTagList;
    }

    /**
     * 根据billNo查询ClsLoanTag
     *
     * @param billNo
     * @return
     */
    public ClsLoanTag findClsLoanTagByBillNo(String billNo, String processTagType, String handleTagType) {
        BooleanExpression expression = qClsLoanTag.billNo.eq(billNo);
        if (!StringUtils.isEmpty(processTagType)) {
            expression = expression.and(qClsLoanTag.processTagType.eq(processTagType));
        }
        if (!StringUtils.isEmpty(handleTagType)) {
            expression = expression.and(qClsLoanTag.handleTagType.eq(handleTagType));
        }
        List<ClsLoanTag> clsLoanTags = new JPAQueryFactory(em).selectFrom(qClsLoanTag).
                where(expression).fetch();
        return CollectionUtils.isEmpty(clsLoanTags) ? null : clsLoanTags.get(0);
    }

    /**
     * 根据billNo和标签查询ClsLoanTag
     *
     * @param billNo  订单号
     * @param tagType 标签
     * @return
     */
    public ClsLoanTag findClsLoanTag(String billNo, TagType tagType) {
        BooleanExpression expression = qClsLoanTag.billNo.eq(billNo);
        if (TagKind.P.equals(tagType.getTagKind())) {
            expression = expression.and(qClsLoanTag.processTagType.eq(tagType.name()));
        } else if (TagKind.H.equals(tagType.getTagKind())) {
            expression = expression.and(qClsLoanTag.handleTagType.eq(tagType.name()));
        } else {
            return null;
        }
        List<ClsLoanTag> clsLoanTags = new JPAQueryFactory(em).selectFrom(qClsLoanTag).
                where(expression).fetch();
        return CollectionUtils.isEmpty(clsLoanTags) ? null : clsLoanTags.get(0);
    }

    /**
     * 根据billNo和标签查询ClsLoanTag
     *
     * @param billNo   订单号
     * @param tagTypes 标签列表
     * @return
     */
    public ClsLoanTag findClsLoanTag(String billNo, List<TagType> tagTypes) {
        if (CollectionUtils.isEmpty(tagTypes)) {
            return null;
        }
        BooleanExpression expression = qClsLoanTag.billNo.eq(billNo);
        final Map<TagKind, List<TagType>> tagKindMap = tagTypes.stream().collect(Collectors.groupingBy(TagType::getTagKind));
        for (Map.Entry<TagKind, List<TagType>> entry : tagKindMap.entrySet()) {
            if (TagKind.P.equals(entry.getKey())) {
                expression = expression.and(qClsLoanTag.processTagType.in(entry.getValue().stream().map(Enum::name).collect(Collectors.toList())));
            }
            if (TagKind.H.equals(entry.getKey())) {
                expression = expression.and(qClsLoanTag.handleTagType.in(entry.getValue().stream().map(Enum::name).collect(Collectors.toList())));
            }
        }
        List<ClsLoanTag> clsLoanTags = new JPAQueryFactory(em).selectFrom(qClsLoanTag).
                where(expression).fetch();
        return CollectionUtils.isEmpty(clsLoanTags) ? null : clsLoanTags.get(0);
    }

    /**
     * 根据termIds查询所有ClsTermTag并转成Map - key = termId;
     *
     * @param billNos
     * @return
     */
    public Map<String, ClsTermTag> findClsTermTagByBillNos(List<String> billNos) {
        List<ClsTermTag> clsTermTagList = new JPAQueryFactory(em).selectFrom(qClsTermTag).where(qClsTermTag.billNo.in(billNos)).fetch();
        Map<String, ClsTermTag> resp = new HashMap<String, ClsTermTag>();
        for (ClsTermTag termTag : clsTermTagList) {
            String key = termTag.getBillNo() + termTag.getTermId().toString();
            resp.put(key, termTag);
        }
        return resp;
    }

    /**
     * 根据termIds查询所有ClsTermTag
     *
     * @param uids    uid列表
     * @param termIds termId列表
     * @return ClsTermTag列表
     */
    public List<ClsTermTag> findClsTermTagByTermIds(List<String> uids, List<String> termIds) {
        List<ClsTermTag> clsTermTagList = new JPAQueryFactory(em)
                .selectFrom(qClsTermTag)
                .where(qClsTermTag.uid.in(uids), qClsTermTag.termId.in(termIds))
                .fetch();
        return ObjectUtils.defaultIfNull(clsTermTagList, Lists.newArrayList());
    }

    /**
     * 根据billNos查询所有loanFeeDef并转成Map - key = billNo;
     *
     * @param billNos
     * @return
     */
    public Map<String, List<ClsLoanFeeDef>> findLoanFeeDefByBillNos(List<String> billNos) {
        List<ClsLoanFeeDef> loanFeeDefList = new JPAQueryFactory(em).selectFrom(qLoanFeeDef).where(qLoanFeeDef.billNo.in(billNos)).fetch();
        Map<String, List<ClsLoanFeeDef>> resp = new HashMap<String, List<ClsLoanFeeDef>>();
        for (ClsLoanFeeDef loanFeeDef : loanFeeDefList) {
            List<ClsLoanFeeDef> tmp = resp.get(loanFeeDef.getBillNo());
            if (tmp == null) {
                tmp = new ArrayList<>();
            }
            tmp.add(loanFeeDef);
            resp.put(loanFeeDef.getBillNo(), tmp);
        }
        return resp;
    }


    /**
     * 根据LoanReg查询所有Loan状态为F对应的ClsOrder并转成Map - key = billNo;
     *
     * @param clsLoanRegs
     * @return
     */
    public Map<String, ClsOrder> findOrderMapByLoanReg(List<ClsLoanReg> clsLoanRegs) {
        Map<String, ClsOrder> resp = new HashMap<String, ClsOrder>();
        List<ClsLoanReg> clsLoanRegF = clsLoanRegs.stream().filter(clsLoanReg -> clsLoanReg.getLoanRegStatus() == LoanRegStatus.F).collect(Collectors.toList());
        List<String> billNoList = clsLoanRegF.stream().map(clsLoanReg -> clsLoanReg.getBillNo()).collect(Collectors.toList());
        List<ClsOrder> clsOrders = orderManager.queryOrderByBillNos(billNoList);
        if (!Objects.isNull(clsOrders)) {
            clsOrders.forEach(clsOrder -> {
                resp.put(clsOrder.getBillNo(), clsOrder);
            });
        }
        return resp;
    }


    /**
     * 根据LoanReg查询所有loanDef并转成Map - key = billNo;
     *
     * @param clsLoanRegs
     * @return
     */
    public Map<String, ClsLoanDef> findloanDefMapByLoanReg(List<ClsLoanReg> clsLoanRegs) {
        Map<String, ClsLoanDef> resp = new HashMap<String, ClsLoanDef>();
        List<String> loanRegIdList = clsLoanRegs.stream().map(clsLoanReg -> clsLoanReg.getLoanRegId()).collect(Collectors.toList());
        List<ClsLoanDef> clsLoanDefList = new JPAQueryFactory(em).selectFrom(qLoanDef).where(qLoanDef.loanRegId.in(loanRegIdList)).fetch();
        if (!Objects.isNull(clsLoanDefList)) {
            clsLoanDefList.forEach(clsLoanDef -> {
                resp.put(clsLoanDef.getBillNo(), clsLoanDef);
            });
        }
        return resp;
    }

    /**
     * 根据LoanReg查询所有loanDef并转成Map - key = billNo;
     *
     * @return
     */
    public Map<String, ClsLoanDef> findloanDefMapByLoanReg(Set<String> uids, List<ClsLoanReg> clsLoanRegs) {
        Map<String, ClsLoanDef> resp = new HashMap<>();
        List<String> loanRegIdList = clsLoanRegs.stream().map(ClsLoanReg::getLoanRegId).collect(Collectors.toList());
        List<ClsLoanDef> clsLoanDefList = new JPAQueryFactory(em).selectFrom(qLoanDef).where(qLoanDef.uid.in(uids).and(qLoanDef.loanRegId.in(loanRegIdList))).fetch();
        if (!Objects.isNull(clsLoanDefList)) {
            clsLoanDefList.forEach(clsLoanDef -> resp.put(clsLoanDef.getBillNo(), clsLoanDef));
        }
        return resp;
    }

    /**
     * 根据Uid查询所有BNP并转成Map - key = billNo + term;
     *
     * @param billNos
     * @return
     * @author chenpengyu 13526652680
     * 2017年3月24日 下午1:57:04
     */
    public Map<String, List<ClsTermFee>> findTermFeeMapByBillNos(List<String> billNos) {
        List<ClsTermFee> feeList = new JPAQueryFactory(em).selectFrom(qTermFee).where(qTermFee.billNo.in(billNos)).orderBy(qTermFee.termNo.asc()).fetch();
        logger.trace("findTermFeeMapByContrNbr, size={}", feeList.size());
        Map<String, List<ClsTermFee>> res = new HashMap<String, List<ClsTermFee>>();

        for (ClsTermFee fee : feeList) {
            String key = fee.getBillNo() + fee.getTermNo().toString();
            List<ClsTermFee> list = res.get(key);
            if (list == null) {
                List<ClsTermFee> newList = new ArrayList<ClsTermFee>();
                newList.add(fee);
                res.put(key, newList);
            } else {
                list.add(fee);
                res.put(key, list);
            }
        }
        return res;
    }

    /**
     * 根据多个合同号查询所有期供
     *
     * @param contrNos
     * @return
     */
    public List<ClsTerm> findTermByContrNos(Set<String> contrNos) {
        return new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.loanAcctNo.in(contrNos)).fetch();
    }

    /**
     * 根据多个合同号查询所有在贷期供
     *
     * @param contrNos
     * @return
     */
    public List<ClsTerm> findLendingTermByContrNos(Set<String> contrNos) {
        return new JPAQueryFactory(em).selectFrom(qTerm)
                .where(qTerm.loanAcctNo.in(contrNos), qTerm.termStatus.in(Lists.newArrayList(TermStatus.U, TermStatus.X, TermStatus.O))).fetch();
    }

    /**
     * 获取clsLedgerSeq
     *
     * @param billNos
     * @return
     */
    public Map<String, ClsLedgerSeq> findledgerSeqsByBillNos(List<String> billNos) {
        JPAQuery<ClsLedgerSeq> query0 = new JPAQuery<ClsLedgerSeq>(em);
        List<ClsLedgerSeq> seqs = query0.select(qClsLedgerSeq).from(qClsLedgerSeq)
                .where(qClsLedgerSeq.billNo.in(billNos)).fetch();
        Map<String, ClsLedgerSeq> map = new HashMap<>(KcNumberUtils.preventDilatation(billNos.size()));
        if (!CollectionUtils.isEmpty(seqs)) {
            for (ClsLedgerSeq clsLedgerSeq : seqs) {
                map.put(clsLedgerSeq.getBillNo(), clsLedgerSeq);
            }
        }
        return map;
    }

    /**
     * 获取clsLedgerSeq
     *
     * @param billNo
     * @return
     */
    public ClsLedgerSeq findledgerSeqByBillNo(String billNo) {
        JPAQuery<ClsLedgerSeq> query0 = new JPAQuery<ClsLedgerSeq>(em);
        return query0.select(qClsLedgerSeq).from(qClsLedgerSeq)
                .where(qClsLedgerSeq.billNo.eq(billNo)).fetchFirst();
    }

    /**
     * 根据billNos查询所有ClsLoanExt并转成Map - key = billNo;
     *
     * @param billNos
     * @return
     */
    public Map<String, ClsLoanExt> findClsLoanExtByBillNos(List<String> billNos) {
        List<ClsLoanExt> clsLoanExtList = new JPAQueryFactory(em).selectFrom(qClsLoanExt).where(qClsLoanExt.billNo.in(billNos)).fetch();
        Map<String, ClsLoanExt> resp = new HashMap<String, ClsLoanExt>();
        for (ClsLoanExt loanExt : clsLoanExtList) {
            resp.put(loanExt.getBillNo(), loanExt);
        }
        return resp;
    }

    /**
     * 根据billNo查询ClsLoanExt
     *
     * @param billNo 借据号
     * @return ClsLoanExt
     */
    public ClsLoanExt findClsLoanExtByBillNo(String billNo) {
        return new JPAQueryFactory(em).selectFrom(qClsLoanExt).where(qClsLoanExt.billNo.eq(billNo)).fetchFirst();
    }

    /**
     * 根据billNos查询所有ClsLoanMonitor并转成Map - key = billNo;
     *
     * @param billNos
     * @param extKey
     * @return
     */
    public Map<String, ClsLoanMonitor> findClsLoanMonitorByBillNos(List<String> billNos, String extKey) {
        Map<String, ClsLoanMonitor> resp = new HashMap<>();
        try {
            List<ClsLoanMonitor> clsLoanMonitorList = new JPAQueryFactory(em).selectFrom(qClsLoanMonitor)
                    .where(qClsLoanMonitor.billNo.in(billNos), qClsLoanMonitor.extKey.eq(extKey)).fetch();
            String clsLoanMonitorListLog = JSON.toJSONString(clsLoanMonitorList);
            logger.info("findClsLoanMonitorByBillNos clsLoanMonitorList:{}", clsLoanMonitorListLog);
            for (ClsLoanMonitor loanMonitor : clsLoanMonitorList) {
                resp.put(loanMonitor.getBillNo(), loanMonitor);
            }
        } catch (Exception ex) {
            logger.warn("findClsLoanMonitorByBillNos ex:{}", ex.getMessage());
        }
        return resp;
    }

    /**
     * 保存clsLoanExt信息
     *
     * @param clsLoanExt
     */
    public void saveClsLoanExt(ClsLoanExt clsLoanExt) {
        rClsLoanExt.save(clsLoanExt);
    }

    /**
     * 按借据号查询大地保险需要更新的所有期供
     *
     * @param billNo
     * @return
     */
    public List<ClsTerm> findTermByBillNoDDBX(String billNo) {
        List<ClsTerm> termList = new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.billNo.eq(billNo)).fetch();
        logger.trace("findTermByBillNo, size={}", termList.size());
        return termList;
    }

    /**
     * 根据借据号和期供状态查询期供列表
     *
     * @param billNos
     * @param termStatus
     * @return
     */
    public List<ClsTerm> findTermByBillNoAndStatus(List<String> billNos, List<TermStatus> termStatus) {
        return new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.billNo.in(billNos).and(qTerm.termStatus.in(termStatus))).fetch();
    }

    /**
     * 根据借据号和期供状态查询期供列表
     *
     * @param billNos
     * @param termIds
     * @return
     */
    public List<ClsTerm> findTermByBillNoAndTermId(List<String> billNos, List<String> termIds) {
        return new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.billNo.in(billNos).and(qTerm.termId.in(termIds))).fetch();
    }

    /**
     * 根据期供号查询期供列表
     *
     * @param termIds
     * @return
     */
    public List<ClsTerm> findTermByTermId(List<String> termIds) {
        return new JPAQueryFactory(em).selectFrom(qTerm).where(qTerm.termId.in(termIds)).fetch();
    }

    /**
     * 根据期供号查询期供列表
     *
     * @param termNos
     * @return
     */
    public List<ClsTerm> findTermByTermNo(String billNo, List<Integer> termNos) {
        return new JPAQueryFactory(em).selectFrom(qTerm)
                .where(qTerm.billNo.eq(billNo), qTerm.termNo.in(termNos))
                .fetch();
    }

    /**
     * 根据termIds查询所有ClsTermExt并转成Map - key = termId;
     *
     * @param billNos
     * @return
     */
    public Map<String, ClsTermExt> findClsTermExtByBillNos(List<String> billNos) {
        List<ClsTermExt> clsTermExts = new JPAQueryFactory(em).selectFrom(qClsTermExt).where(qClsTermExt.billNo.in(billNos)).fetch();
        Map<String, ClsTermExt> clsTermExtMap = Maps.newHashMap();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(clsTermExts)) {
            for (ClsTermExt clsTermExt : clsTermExts) {
                String key = clsTermExt.getBillNo() + clsTermExt.getTermId();
                clsTermExtMap.put(key, clsTermExt);
            }
        }
        return clsTermExtMap;
    }

    /**
     * 根据订单下查询所有ClsTermExt
     *
     * @param billNo 订单号
     * @return
     */
    public List<ClsTermExt> findClsTermExtByBillNo(String billNo) {
        final List<ClsTermExt> clsTermExtList = new JPAQueryFactory(em).selectFrom(qClsTermExt).where(qClsTermExt.billNo.eq(billNo)).fetch();
        return CollectionUtils.isEmpty(clsTermExtList) ? Lists.newArrayList() : clsTermExtList;
    }

    /**
     * 根据订单下查询所有ClsTermExt
     *
     * @param billNo  订单号
     * @param termIds 分期号列表
     * @return
     */
    public List<ClsTermExt> findClsTermExtByBillNo(String billNo, List<String> termIds) {
        final List<ClsTermExt> clsTermExtList = new JPAQueryFactory(em).selectFrom(qClsTermExt)
                .where(qClsTermExt.billNo.eq(billNo), qClsTermExt.termId.in(termIds))
                .fetch();
        return CollectionUtils.isEmpty(clsTermExtList) ? Lists.newArrayList() : clsTermExtList;
    }

    /**
     * 按借据号集合查询所有期供
     *
     * @param billNoList
     * @return
     */
    public Map<String, Map<String, ClsTermExt>> findTermExtByBillNos(List<String> billNoList) {
        List<ClsTermExt> clsTermExts = new JPAQueryFactory(em).selectFrom(qClsTermExt).where(qClsTermExt.billNo.in(billNoList)).fetch();

        Map<String, Map<String, ClsTermExt>> termMaps = new HashMap<>();
        if (CollectionUtils.isEmpty(clsTermExts)) {
            return termMaps;
        }
        for (ClsTermExt clsTermExt : clsTermExts) {
            if (termMaps.get(clsTermExt.getBillNo()) == null) {
                Map<String, ClsTermExt> map = new HashMap<>();
                map.put(clsTermExt.getTermId(), clsTermExt);
                termMaps.put(clsTermExt.getBillNo(), map);
            } else {
                if (termMaps.get(clsTermExt.getBillNo()).get(clsTermExt.getTermId()) == null) {
                    termMaps.get(clsTermExt.getBillNo()).put(clsTermExt.getTermId(), clsTermExt);
                }
            }
        }
        return termMaps;
    }

    /**
     * 查询用户账户维度下在借本金
     *
     * @param uid          用户
     * @param businessType 业务类型
     * @return 在借本金
     */
    public BigDecimal queryAccountLendingPrin(String uid, String businessType) {
        List<ClsLoan> clsLoans = new JPAQueryFactory(em).selectFrom(qLoan)
                .where(qLoan.uid.eq(uid),
                        qLoan.businessType.eq(businessType),
                        qLoan.loanStatus.in(Lists.newArrayList(LoanStatus.N, LoanStatus.O, LoanStatus.T)))
                .fetch();
        final BigDecimal termLendingPrin = this.queryTermLendingPrin(uid, clsLoans);
        final List<ClsLoanReg> clsLoanRegs = new JPAQueryFactory(em).selectFrom(qLoanReg)
                .where(qLoanReg.uid.eq(uid),
                        qLoanReg.businessType.eq(businessType),
                        qLoanReg.loanRegStatus.eq(LoanRegStatus.P))
                .fetch();
        final BigDecimal loanThirdPayingPrin = this.queryLoanThirdPayingPrin(clsLoanRegs);
        return MathUtil.add(termLendingPrin, loanThirdPayingPrin);
    }

    /**
     * 查询用户产品维度下在借本金
     *
     * @param uid       用户
     * @param productCd 产品编码
     * @return 在借本金
     */
    public BigDecimal queryProductLendingPrin(String uid, String productCd) {
        List<ClsLoan> clsLoans = new JPAQueryFactory(em).selectFrom(qLoan)
                .where(qLoan.uid.eq(uid),
                        qLoan.productCd.eq(productCd),
                        qLoan.loanStatus.in(Lists.newArrayList(LoanStatus.N, LoanStatus.O, LoanStatus.T)))
                .fetch();
        final BigDecimal termLendingPrin = this.queryTermLendingPrin(uid, clsLoans);
        final List<ClsLoanReg> clsLoanRegs = new JPAQueryFactory(em).selectFrom(qLoanReg)
                .where(qLoanReg.uid.eq(uid),
                        qLoanReg.productCd.eq(productCd),
                        qLoanReg.loanRegStatus.eq(LoanRegStatus.P))
                .fetch();
        final BigDecimal loanThirdPayingPrin = this.queryLoanThirdPayingPrin(clsLoanRegs);
        return MathUtil.add(termLendingPrin, loanThirdPayingPrin);
    }

    /**
     * 查询用户维度下在借本金
     *
     * @param uid 用户
     * @return 在借本金
     */
    public BigDecimal queryLendingPrin(String uid) {
        List<ClsLoan> clsLoans = new JPAQueryFactory(em).selectFrom(qLoan)
                .where(qLoan.uid.eq(uid),
                        qLoan.loanStatus.in(Lists.newArrayList(LoanStatus.N, LoanStatus.O, LoanStatus.T)))
                .fetch();
        final BigDecimal termLendingPrin = this.queryTermLendingPrin(uid, clsLoans);
        final List<ClsLoanReg> clsLoanRegs = new JPAQueryFactory(em).selectFrom(qLoanReg)
                .where(qLoanReg.uid.eq(uid),
                        qLoanReg.loanRegStatus.eq(LoanRegStatus.P))
                .fetch();
        final BigDecimal loanThirdPayingPrin = this.queryLoanThirdPayingPrin(clsLoanRegs);
        return MathUtil.add(termLendingPrin, loanThirdPayingPrin);
    }

    /**
     * 查询用户放款中的在贷本金
     *
     * @param clsLoanRegs
     * @return
     */
    private BigDecimal queryLoanThirdPayingPrin(List<ClsLoanReg> clsLoanRegs) {
        if (!CollectionUtils.isEmpty(clsLoanRegs)) {
            return clsLoanRegs.stream()
                    .map(ClsLoanReg::getLoanPrin)
                    .reduce(MathUtil::add)
                    .orElse(BigDecimal.ZERO);
        }
        return BigDecimal.ZERO;
    }

    /**
     * 查询分期在借本金
     *
     * @param uid      用户
     * @param clsLoans 订单
     * @return 在借本金
     */
    private BigDecimal queryTermLendingPrin(String uid, List<ClsLoan> clsLoans) {
        if (!CollectionUtils.isEmpty(clsLoans)) {
            List<String> billNos = clsLoans.stream().map(ClsLoan::getBillNo).distinct().collect(Collectors.toList());
            List<ClsTerm> clsTerms = new JPAQueryFactory(em).selectFrom(qTerm)
                    .where(qTerm.uid.eq(uid),
                            qTerm.billNo.in(billNos),
                            qTerm.termStatus.in(Lists.newArrayList(TermStatus.U, TermStatus.X, TermStatus.O)))
                    .fetch();
            if (!CollectionUtils.isEmpty(clsTerms)) {
                return clsTerms.stream().map(ClsTerm::getUnpaidPrin).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
            }
        }
        return BigDecimal.ZERO;
    }

    /**
     * 查询逾期状态by渠道
     *
     * @param uid
     * @param channel
     * @return
     */
    public String getUserOerDueStatusByChanel(String uid, String channel) {
        return new JPAQueryFactory(em)
                .select(qLoan.overDueStage.max()).from(qLoan)
                .where(qLoan.uid.eq(uid), qLoan.channel.eq(channel))
                .fetchOne();
    }

    /**
     * 查询逾期状态by业务类型
     *
     * @param uid
     * @param businessType
     * @return
     */
    public String getOerDueStatusByBusinessType(String uid, String businessType) {
        return new JPAQueryFactory(em)
                .select(qLoan.overDueStage.max()).from(qLoan)
                .where(qLoan.uid.eq(uid), qLoan.businessType.eq(businessType))
                .fetchOne();
    }
}
