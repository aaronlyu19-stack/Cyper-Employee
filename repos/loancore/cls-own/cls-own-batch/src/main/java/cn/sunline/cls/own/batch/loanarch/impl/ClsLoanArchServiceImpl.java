package cn.sunline.cls.own.batch.loanarch.impl;

import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.sunline.cls.base.facility.arch.exception.TermArchException;
import cn.sunline.cls.base.facility.bo.TermArchConfig;
import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.util.UidGrayUtil;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.server.repos.RLoanArchData;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.loanarch.ClsLoanArchService;
import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import cn.sunline.cls.own.batch.loanarch.constant.ArchHandlerFlag;
import cn.sunline.cls.own.batch.loanarch.constant.ArchTermFlag;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 结清订单分期计划归档相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
@Service
public class ClsLoanArchServiceImpl implements ClsLoanArchService {

    public Logger log = LoggerFactory.getLogger(getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private RClsLoan rClsLoan;
    @Autowired
    private RClsTerm rClsTerm;
    @Autowired
    private RLoanArchData rLoanArchData;
    @Autowired
    private ClsTermArchContext clsTermArchContext;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private UnifiedParameterFacility facility;

    @Override
    public void archLoan(LoanArchData loanArchData) {
        baseTxService.accept(loanArchData, (LoanArchData archData) -> {
            try {
                if (!inGray(archData)) {
                    archData.setArchHandlerFlag(ArchHandlerFlag.I.toString());
                    archData.setComment("uid not in gray");
                    rLoanArchData.save(archData);
                    return;
                }
                String billNo = archData.getBillNo();
                String archTable = archData.getArchTable();
                // 获取借据和分期信息
                ClsLoan loan = getArchLoan(billNo, archTable);
                List<ClsTerm> clsTerms = getArchTerm(billNo, loan);
                // 拷贝分期到归档表并更新订单归档标记
                clsTermArchContext.archTerm(archTable, clsTerms);
                loan.setArchTable(archTable);
                rClsLoan.save(loan);
                archData.setArchHandlerFlag(ArchHandlerFlag.Y.toString());
                rLoanArchData.save(archData);
            } catch (TermArchException e) {
                log.warn("archLoan error", e);
                archData.setArchHandlerFlag(ArchHandlerFlag.F.toString());
                archData.setComment(e.getMessage());
                rLoanArchData.save(archData);
            }
        });
    }

    @Override
    public void archTerm(LoanArchData loanArchData) {
        baseTxService.accept(loanArchData, (LoanArchData archData) -> {
            try {
                if (!inGray(archData)) {
                    archData.setArchTermFlag(ArchTermFlag.I.toString());
                    archData.setComment("uid not in gray");
                    rLoanArchData.save(archData);
                    return;
                }
                String billNo = archData.getBillNo();
                String archTable = archData.getArchTable();
                // 校验订单和分期是否已归档
                checkArchedLoan(billNo, archTable);
                checkArchedTerms(billNo, archTable);
                QClsTerm qClsTerm = QClsTerm.clsTerm;
                new JPAQueryFactory(clsEm).delete(qClsTerm).where(qClsTerm.billNo.eq(billNo)).execute();
                archData.setArchTermFlag(ArchTermFlag.Y.toString());
                rLoanArchData.save(archData);
            } catch (Exception e) {
                log.warn("archTerm error", e);
                archData.setArchTermFlag(ArchTermFlag.F.toString());
                archData.setComment(e.getMessage());
                rLoanArchData.save(archData);
            }
        });
    }

    @Override
    public void archTermRevert(ClsLoan loan) {
        baseTxService.accept(loan, (ClsLoan clsLoan) -> {
            String billNo = clsLoan.getBillNo();
            String archTable = clsLoan.getArchTable();
            if (StringUtils.isAnyBlank(billNo, archTable)) {
                log.warn("archTermRevert error course empty param by billNo {} and archTable {}", billNo, archTable);
                return;
            }
            List<ClsTerm> clsTerms = clsTermArchContext.queryArchClsTerm(archTable, billNo);
            if (CollectionUtils.isEmpty(clsTerms)) {
                log.warn("archTermRevert error course not find clsTerm by {}, {}", billNo, archTable);
                return;
            }
            clsTermArchContext.archTermRevert(archTable, billNo);
            for (ClsTerm clsTerm : clsTerms) {
                clsTerm.setId(null);
            }
            rClsTerm.saveAll(clsTerms);
            clsLoan.setArchTable(null);
            rClsLoan.save(clsLoan);
        });
    }

    /**
     * 获取需要归档分期并校验
     * 非空校验
     * 分期未结清不归档(非出让 )
     *
     * @param billNo
     */
    private List<ClsTerm> getArchTerm(String billNo, ClsLoan loan) {
        QClsTerm qClsTerm = QClsTerm.clsTerm;
        List<ClsTerm> clsTerms = new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
                .where(qClsTerm.billNo.eq(billNo)).fetch();
        if (CollectionUtils.isEmpty(clsTerms)) {
            throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoan error by terms is null", billNo));
        }
        if (!LoanStatus.E.equals(loan.getLoanStatus())) {
            // 分期未结清不归档
            List<ClsTerm> unSettleTerms = clsTerms.stream().filter(clsTerm -> !clsTerm.getTermStatus().isEnd()).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(unSettleTerms)) {
                throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                        String.format("%s archLoan error by not support by un_settle term", billNo));
            }
        }
        return clsTerms;
    }

    /**
     * 获取需要归档订单并校验
     * 非空校验
     * 已归档订单不能再归档
     * 订单制不归档
     * 订单未结清不归档
     *
     * @param billNo
     * @param archTable
     */
    private ClsLoan getArchLoan(String billNo, String archTable) {
        QClsLoan qClsLoan = QClsLoan.clsLoan;
        ClsLoan loan = new JPAQueryFactory(clsEm).select(qClsLoan).from(qClsLoan)
                .where(qClsLoan.billNo.eq(billNo)).fetchOne();
        if (loan == null) {
            throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoan error by cant loan is null", billNo));
        }
        // 已归档订单不能再归档
        if (StringUtils.isNotBlank(loan.getArchTable())) {
            throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoan error by cant loan has arch", billNo));
        }
        // 账单制不归档
        ProductGroup productGroup = facility.retrieveParameterObject(loan.getProductGroupCd(),
                ProductGroup.class);
        if (ProductGroupType.Z.equals(productGroup.productGroupType)) {
            throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoan error by not support ep arch", billNo));
        }
        // 校验订单状态
        if (!loan.getLoanStatus().isEnd()) {
            throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoan error by not support  un_settle loan", billNo));
        }
        return loan;
    }

    /**
     * 校验已归档订单
     * 非空校验
     * 订单已归档
     * 订单记录归档表名匹配
     *
     * @param billNo
     * @param archTable
     */
    private void checkArchedLoan(String billNo, String archTable) {
        QClsLoan qClsLoan = QClsLoan.clsLoan;
        ClsLoan loan = new JPAQueryFactory(clsEm).select(qClsLoan).from(qClsLoan)
                .where(qClsLoan.billNo.eq(billNo)).fetchOne();
        if (loan == null) {
            throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archLoan error by cant loan is null", billNo));
        }
        // 订单已归档
        if (StringUtils.isBlank(loan.getArchTable())) {
            throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archTerm error by loan not arch", billNo));
        }
        // 订单记录归档表名不匹配
        if (!loan.getArchTable().equals(archTable)) {
            throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archTerm error by archTable %s not match loan", billNo, archTable));
        }
    }

    /**
     * 校验已归档分期
     * 非空校验
     *
     * @param billNo
     * @param archTable
     */
    private void checkArchedTerms(String billNo, String archTable) {
        List<ClsTerm> clsTerms = clsTermArchContext.queryArchClsTerm(archTable, billNo);
        if (CollectionUtils.isEmpty(clsTerms)) {
            throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archTerm error by ArchedTerms is null", billNo));
        }
    }

    /**
     * 判断LoanArchData是否在灰度中
     *
     * @param archData
     * @return
     */
    private boolean inGray(LoanArchData archData) {
        TermArchConfig termArchConfig = loanCoreAppConfig.getTermArchConfig();
        return UidGrayUtil.grayV2(termArchConfig.getArchGrayUidPrefix(), archData.getUid());
    }
}
