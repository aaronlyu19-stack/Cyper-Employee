package cn.sunline.cls.own.batch.datamigrate.arch;

import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.base.facility.arch.mapstruct.LoanInfoWithAssignedIdMapping;
import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.base.facility.hbase.HbaseService;
import cn.sunline.cls.base.facility.hbase.table.ClsTermArchInfo;
import cn.sunline.cls.base.facility.infrastructure.shared.model.ClsLoanWithAssignedId;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.arch.ClsTermQueryService;
import cn.sunline.cls.base.facility.util.LockUtils;
import cn.sunline.cls.infrastructure.server.repos.*;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.datamigrate.DataMigrateTaskService;
import cn.sunline.cls.own.batch.datamigrate.bo.ClsLoanArchData;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateDetailStatus;
import cn.sunline.cls.own.batch.datamigrate.exception.DataMigrateException;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ArchUserStatus;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import com.google.common.collect.Lists;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 订单归档服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/13
 */
@Service
public class LoanArchService {

    public Logger log = LoggerFactory.getLogger(getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private ClsTermQueryService clsTermQueryService;
    @Autowired
    private LoanArchUserService loanArchUserService;
    @Autowired
    private UnifiedParameterFacility facility;
    @Autowired
    private HbaseService hbaseService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;
    @Autowired(required = false)
    private DistributedLock distributedLock;
    @Autowired
    private RClsLoan rClsLoan;
    @Autowired
    private RClsLoanTag rClsLoanTag;
    @Autowired
    private RClsLoanReg rClsLoanReg;
    @Autowired
    private RClsLoanDef rClsLoanDef;
    @Autowired
    private RClsLoanExt rClsLoanExt;
    @Autowired
    private RClsLoanAcct rClsLoanAcct;
    @Autowired
    private RClsTerm rClsTerm;
    @Autowired
    private RClsTermTag rClsTermTag;
    @Autowired
    private RClsTermExt rClsTermExt;

    private QClsLoan qClsLoan = QClsLoan.clsLoan;
    private QClsLoanAcct qClsLoanAcct = QClsLoanAcct.clsLoanAcct;
    private QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
    private QClsLoanDef qClsLoanDef = QClsLoanDef.clsLoanDef;
    private QClsLoanExt qClsLoanExt = QClsLoanExt.clsLoanExt;
    private QClsLoanTag qClsLoanTag = QClsLoanTag.clsLoanTag;
    private QClsTerm qClsTerm = QClsTerm.clsTerm;
    private QClsTermHis0 qClsTermHis0 = QClsTermHis0.clsTermHis0;
    private QClsTermHis1 qClsTermHis1 = QClsTermHis1.clsTermHis1;
    private QClsTermHis2 qClsTermHis2 = QClsTermHis2.clsTermHis2;
    private QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;
    private QClsTermExt qClsTermExt = QClsTermExt.clsTermExt;
    private QClsStmt qClsStmt = QClsStmt.clsStmt;

    private static final String LOCK_KEY_PREFIX = "loancorejob:archUser:";

    /**
     * 归档订单
     *
     * @param dataMigrateDetail
     */
    public void archLoanInfo(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                String uid = detail.getUid();
                String billNo = detail.getBizKey();
                // 获取订单归档数据
                ClsLoanArchData loanArchData = this.getLoanArchData(billNo);
                // 获取分期归档数据
                List<ClsTermArchInfo> clsTermArchInfos = this.getTermArchData(loanArchData);

                // 归档数据
                this.archData(billNo, clsTermArchInfos);

                // 更新归档任务明细状态
                detail.setHandleStatus(DataMigrateDetailStatus.PROCESSING.name());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            } catch (DataMigrateException e) {
                log.warn("archLoanInfo error", e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            }
        });
    }

    /**
     * 归档用户
     *
     * @param dataMigrateDetail
     */
    public void archUser(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                String uid = detail.getUid();
                // 保存归档uid
                this.saveArchUser(uid);

                // 更新归档任务明细状态
                detail.setHandleStatus(DataMigrateDetailStatus.SYNC.name());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            } catch (DataMigrateException e) {
                log.warn("archLoanInfo error", e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            }
        });
    }

    /**
     * 删除归档订单
     *
     * @param dataMigrateDetail
     */
    public void deleteLoanInfo(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                String billNo = detail.getBizKey();
                // 校验订单数据已归档到hbase
                this.checkArchData(billNo);
                ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
                if (loan != null) {
                    // 归档订单数据
                    ProductGroup productGroup = facility.retrieveParameterObject(loan.getProductGroupCd(),
                            ProductGroup.class);
                    if (ProductGroupType.Z.equals(productGroup.productGroupType)) {
                        this.archStmtLoan(billNo, loan.getLoanAcctNo());
                    } else {
                        this.archLoan(billNo, loan.getLoanAcctNo());
                    }
                    // 归档分期数据
                    this.archTerm(billNo);
                }

                // 更新归档任务明细状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            } catch (DataMigrateException e) {
                log.warn("deleteLoanInfo error", e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            }
        });
    }

    /**
     * 回滚已归档订单
     *
     * @param billNo
     */
    public void rollbackLoanInfo(String billNo) {
        baseTxService.accept(billNo, (String orderNo) -> {
            try {
                // 校验订单数据已归档到hbase
                List<ClsTermArchInfo> clsTermArchInfos = this.checkArchedData(orderNo);
                ClsLoan loan = loanInquirer.findLoanByBillNo(orderNo);
                if (loan == null) {
                    // 回滚订单数据
                    ClsTermArchInfo clsTermArchInfo = clsTermArchInfos.get(0);
                    ClsLoan clsLoan = clsTermArchInfo.getClsLoan();
                    ClsLoanTag clsLoanTag = clsTermArchInfo.getClsLoanTag();
                    ClsLoanReg clsLoanReg = clsTermArchInfo.getClsLoanReg();
                    ClsLoanDef clsLoanDef = clsTermArchInfo.getClsLoanDef();
                    ClsLoanAcct clsLoanAcct = clsTermArchInfo.getClsLoanAcct();
                    ClsLoanExt clsLoanExt = clsTermArchInfo.getClsLoanExt();
                    Optional.ofNullable(clsLoan)
                            .map(it -> {
                                ClsLoanWithAssignedId clsLoanWithAssignedId = LoanInfoWithAssignedIdMapping.INSTANCE.toClsLoanWithAssignedId(it);
                                clsLoanWithAssignedId.setArchTable(null);
                                return clsLoanWithAssignedId;
                            }).ifPresent(clsEm::persist);
                    Optional.ofNullable(clsLoanTag).map(LoanInfoWithAssignedIdMapping.INSTANCE::toClsLoanTagWithAssignedId).ifPresent(clsEm::persist);
                    Optional.ofNullable(clsLoanReg).map(LoanInfoWithAssignedIdMapping.INSTANCE::toClsLoanRegWithAssignedId).ifPresent(clsEm::persist);
                    Optional.ofNullable(clsLoanDef).map(LoanInfoWithAssignedIdMapping.INSTANCE::toClsLoanDefWithAssignedId).ifPresent(clsEm::persist);
                    Optional.ofNullable(clsLoanAcct).map(LoanInfoWithAssignedIdMapping.INSTANCE::toClsLoanAcctWithAssignedId).ifPresent(it -> {
                        if (!ProductGroupType.Z.name().equals(it.getProductGroupType())) {
                            clsEm.persist(it);
                        }
                    });
                    Optional.ofNullable(clsLoanExt).map(LoanInfoWithAssignedIdMapping.INSTANCE::toClsLoanExtWithAssignedId).ifPresent(clsEm::persist);
                    // 回滚分期数据
                    clsTermArchInfos.forEach(termArch -> {
                        Optional.ofNullable(termArch.getClsTerm()).map(LoanInfoWithAssignedIdMapping.INSTANCE::toClsTermWithAssignedId).ifPresent(clsEm::persist);
                        Optional.ofNullable(termArch.getClsTermTag()).map(LoanInfoWithAssignedIdMapping.INSTANCE::toClsTermTagWithAssignedId).ifPresent(clsEm::persist);
                        Optional.ofNullable(termArch.getClsTermExt()).map(LoanInfoWithAssignedIdMapping.INSTANCE::toClsTermExtWithAssignedId).ifPresent(clsEm::persist);
                    });
                    // 删除归档订单
                    List<String> termIds = clsTermArchInfos.stream().map(ClsTermArchInfo::getTermId).distinct().collect(Collectors.toList());
                    hbaseService.deleteBatch(ClsTermArchInfo.TABLE_NAME, termIds, ClsTermArchInfo.FAMILY);
                    return;
                }
                log.info("billNo {} not arched", billNo);
            } catch (DataMigrateException e) {
                log.warn("rollbackLoanInfo error", e);
            }
        });
    }


    /**
     * 保存归档uid
     *
     * @param uid
     */
    private void saveArchUser(String uid) {
        String lockKey = LOCK_KEY_PREFIX + uid;
        try {
            LockUtils.tryDistributedLock(distributedLock, lockKey);
            LoanArchUser loanArchUser = loanArchUserService.queryLoanArchUser(uid);
            if (loanArchUser == null) {
                loanArchUser = new LoanArchUser();
                loanArchUser.setUid(uid);
                loanArchUser.setArchStatus(ArchUserStatus.SYNC.name());
                loanArchUserService.saveLoanArchUser(loanArchUser);
            }
        } finally {
            LockUtils.releaseDistributedLock(distributedLock, lockKey);
        }
    }

    /**
     * 校验订单是否已归档
     *
     * @param billNo
     */
    private void checkArchData(String billNo) {
        List<ClsTermArchInfo> archInfos = hbaseService.getByColumn(ClsTermArchInfo.FAMILY, ClsTermArchInfo.BILL_COULUM, billNo, 1000, ClsTermArchInfo.class);
        if (CollectionUtils.isEmpty(archInfos)) {
            throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s delete archLoan error by loan not arch", billNo));
        }
    }

    /**
     * 校验订单是否已归档
     *
     * @param billNo
     */
    private List<ClsTermArchInfo> checkArchedData(String billNo) {
        List<ClsTermArchInfo> archInfos = hbaseService.getByColumn(ClsTermArchInfo.FAMILY, ClsTermArchInfo.BILL_COULUM, billNo, 1000, ClsTermArchInfo.class);
        if (CollectionUtils.isEmpty(archInfos)) {
            throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s delete archLoan error by loan not arch", billNo));
        }
        return archInfos;
    }

    /**
     * 归档数据
     * 先查询是否已归档
     * 没有归档则保存数据
     *
     * @param billNo
     * @param clsTermArchInfos
     */
    private void archData(String billNo, List<ClsTermArchInfo> clsTermArchInfos) {
        List<ClsTermArchInfo> archInfos = hbaseService.getByColumn(ClsTermArchInfo.FAMILY, ClsTermArchInfo.BILL_COULUM, billNo, 1000, ClsTermArchInfo.class);
        if (CollectionUtils.isEmpty(archInfos)) {
            Map<String, ClsTermArchInfo> termArchInfoMap = clsTermArchInfos.stream().collect(Collectors.toMap(ClsTermArchInfo::getTermId, clsTermArchInfo -> clsTermArchInfo));
            try {
                hbaseService.saveBatch(termArchInfoMap);
            } catch (Exception e) {
                log.error("archData save hbase error", e);
                throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                        String.format("%s archData save hbase error by loan", billNo));
            }
        }
    }

    /**
     * 获取分期归档数据
     *
     * @param loanArchData
     * @return
     */
    private List<ClsTermArchInfo> getTermArchData(ClsLoanArchData loanArchData) {
        String billNo = loanArchData.getBillNo();
        ClsLoan loan = loanArchData.getClsLoan();
        // 查询分期数据
        List<ClsTerm> clsTerms = clsTermQueryService.queryTermsByLoans(Lists.newArrayList(loan));
        this.checkTermArchData(billNo, loan, clsTerms);

        List<ClsTermTag> clsTermTags = new JPAQueryFactory(clsEm).selectFrom(qClsTermTag).where(qClsTermTag.billNo.eq(billNo)).fetch();
        Map<String, ClsTermTag> clsTermTagMap = CollectionUtils.isNotEmpty(clsTermTags) ?
                clsTermTags.stream().collect(Collectors.toMap(ClsTermTag::getTermId, clsTermTag -> clsTermTag)) : new HashMap<>();
        List<ClsTermExt> clsTermExts = new JPAQueryFactory(clsEm).selectFrom(qClsTermExt).where(qClsTermExt.uid.eq(loan.getUid()), qClsTermExt.billNo.eq(billNo)).fetch();
        Map<String, ClsTermExt> clsTermExtMap = CollectionUtils.isNotEmpty(clsTermExts) ?
                clsTermExts.stream().collect(Collectors.toMap(ClsTermExt::getTermId, clsTermExt -> clsTermExt)) : new HashMap<>();
        // 完善归档数据
        List<ClsTermArchInfo> termArchDatas = Lists.newArrayList();
        for (ClsTerm clsTerm : clsTerms) {
            ClsTermArchInfo termArchInfo = new ClsTermArchInfo();
            String termId = clsTerm.getTermId();
            termArchInfo.setTermId(termId);
            termArchInfo.setBillNo(clsTerm.getBillNo());
            termArchInfo.setUid(clsTerm.getUid());
            termArchInfo.setCusOrderNo(loan.getCusOrderNo());
            termArchInfo.setClsLoan(loan);
            termArchInfo.setClsTerm(clsTerm);
            termArchInfo.setClsLoanTag(loanArchData.getClsLoanTag());
            termArchInfo.setClsLoanReg(loanArchData.getClsLoanReg());
            termArchInfo.setClsLoanDef(loanArchData.getClsLoanDef());
            termArchInfo.setClsLoanAcct(loanArchData.getClsLoanAcct());
            termArchInfo.setClsLoanExt(loanArchData.getClsLoanExt());
            termArchInfo.setClsTermTag(clsTermTagMap.get(termId));
            termArchInfo.setClsTermExt(clsTermExtMap.get(termId));
            termArchDatas.add(termArchInfo);
        }
        return termArchDatas;
    }

    /**
     * 校验分期归档数据
     * 1. 分期真实存在
     * 2. 必须已结清或出让
     *
     * @param clsTerms
     */
    private void checkTermArchData(String billNo, ClsLoan loan, List<ClsTerm> clsTerms) {
        if (CollectionUtils.isEmpty(clsTerms)) {
            throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoan error by cant term is null", billNo));
        }
        if (!LoanStatus.E.equals(loan.getLoanStatus())) {
            // 分期未结清不归档
            List<ClsTerm> unSettleTerms = clsTerms.stream().filter(clsTerm -> !clsTerm.getTermStatus().isEnd()).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(unSettleTerms)) {
                throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                        String.format("%s archLoan error by not support by un_settle term", billNo));
            }
        }
        // 账期校验,分期对应的账单,如果存在未结清账单,则不能归档
        ProductGroup productGroup = facility.retrieveParameterObject(loan.getProductGroupCd(),
                ProductGroup.class);
        if (ProductGroupType.Z.equals(productGroup.productGroupType)) {
            final List<String> stmtNoList = clsTerms.stream().map(ClsTerm::getStmtNo).distinct().collect(Collectors.toList());
            final List<ClsStmt> clsStmtList = new JPAQueryFactory(clsEm).selectFrom(qClsStmt)
                    .where(qClsStmt.loanAcctNo.eq(loan.getLoanAcctNo()), qClsStmt.stmtNo.in(stmtNoList)).fetch();
            if (CollectionUtils.isEmpty(clsStmtList)) {
                throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                        String.format("%s archLoan error by not find clsStmt", billNo));
            }
            final boolean anyMatch = clsStmtList.stream().anyMatch(clsStmt -> !RepayStatus.S.name().equals(clsStmt.getRepayStatus()));
            if (anyMatch) {
                throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                        String.format("%s archLoan error by not support by un_settle stmt", billNo));
            }
        }
    }

    /**
     * 获取订单归档数据
     *
     * @param billNo
     * @return
     */
    private ClsLoanArchData getLoanArchData(String billNo) {
        ClsLoanArchData clsLoanArchData = new ClsLoanArchData();
        clsLoanArchData.setBillNo(billNo);
        ClsLoan clsLoan = new JPAQueryFactory(clsEm).selectFrom(qClsLoan).where(qClsLoan.billNo.eq(billNo)).fetchFirst();
        this.checkLoanArchData(billNo, clsLoan);
        // 完善订单数据
        ClsLoanAcct clsLoanAcct = new JPAQueryFactory(clsEm).selectFrom(qClsLoanAcct).where(qClsLoanAcct.loanAcctNo.eq(clsLoan.getLoanAcctNo())).fetchFirst();
        ClsLoanReg clsLoanReg = new JPAQueryFactory(clsEm).selectFrom(qClsLoanReg).where(qClsLoanReg.billNo.eq(billNo)).fetchFirst();
        ClsLoanDef clsLoanDef = new JPAQueryFactory(clsEm).selectFrom(qClsLoanDef).where(qClsLoanDef.billNo.eq(billNo)).fetchFirst();
        ClsLoanTag clsLoanTag = new JPAQueryFactory(clsEm).selectFrom(qClsLoanTag).where(qClsLoanTag.billNo.eq(billNo)).fetchFirst();
        ClsLoanExt clsLoanExt = new JPAQueryFactory(clsEm).selectFrom(qClsLoanExt).where(qClsLoanExt.billNo.eq(billNo)).fetchFirst();
        clsLoanArchData.setClsLoan(clsLoan);
        clsLoanArchData.setClsLoanReg(clsLoanReg);
        clsLoanArchData.setClsLoanDef(clsLoanDef);
        clsLoanArchData.setClsLoanAcct(clsLoanAcct);
        clsLoanArchData.setClsLoanTag(clsLoanTag);
        clsLoanArchData.setClsLoanExt(clsLoanExt);
        return clsLoanArchData;
    }

    /**
     * 校验订单归档数据
     * 1. 订单真实存在
     * 2. 不能是账单制
     * 3. 必须已结清
     */
    private void checkLoanArchData(String billNo, ClsLoan loan) {
        if (loan == null) {
            throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoan error by cant loan is null", billNo));
        }
        // 校验订单状态
        if (!loan.getLoanStatus().isEnd()) {
            throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoan error by not support  un_settle loan", billNo));
        }
    }

    /**
     * 删除分期相关源表
     *
     * @param billNo
     */
    private void archTerm(String billNo) {
        new JPAQueryFactory(clsEm).delete(qClsTerm).where(qClsTerm.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsTermHis0).where(qClsTermHis0.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsTermHis1).where(qClsTermHis1.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsTermHis2).where(qClsTermHis2.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsTermTag).where(qClsTermTag.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsTermExt).where(qClsTermExt.billNo.eq(billNo)).execute();
    }


    /**
     * 删除订单相关源表
     *
     * @param billNo
     * @param loanAcctNo
     */
    private void archLoan(String billNo, String loanAcctNo) {
        new JPAQueryFactory(clsEm).delete(qClsLoan).where(qClsLoan.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsLoanAcct).where(qClsLoanAcct.loanAcctNo.eq(loanAcctNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsLoanReg).where(qClsLoanReg.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsLoanDef).where(qClsLoanDef.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsLoanExt).where(qClsLoanExt.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsLoanTag).where(qClsLoanTag.billNo.eq(billNo)).execute();
    }

    /**
     * 删除订单相关源表-账单制不能删除loan_acct表
     *
     * @param billNo
     * @param loanAcctNo
     */
    private void archStmtLoan(String billNo, String loanAcctNo) {
        new JPAQueryFactory(clsEm).delete(qClsLoan).where(qClsLoan.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsLoanReg).where(qClsLoanReg.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsLoanDef).where(qClsLoanDef.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsLoanExt).where(qClsLoanExt.billNo.eq(billNo)).execute();
        new JPAQueryFactory(clsEm).delete(qClsLoanTag).where(qClsLoanTag.billNo.eq(billNo)).execute();
    }
}
