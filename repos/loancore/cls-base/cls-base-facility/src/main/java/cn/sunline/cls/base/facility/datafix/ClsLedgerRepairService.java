package cn.sunline.cls.base.facility.datafix;

import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.datafix.bo.TermRepairExtend;
import cn.sunline.cls.base.facility.datafix.constants.AdjustStatus;
import cn.sunline.cls.base.facility.datafix.constants.TermFixStatus;
import cn.sunline.cls.base.facility.datafix.mapstruct.TermRepairMapping;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.infrastructure.server.repos.RClsTermFix;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.UUID;

/**
 * <pre>
 * 分期数据修复服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/25
 */
@Service
public class ClsLedgerRepairService {

    public Logger log = LoggerFactory.getLogger(getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private LedgerCommonUtil standingBookCom;
    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private RClsTermFix rClsTermFix;
    @Autowired
    private BaseTxService baseTxService;

    /**
     * 执行数据修复
     *
     * @param clsTermFix
     */
    public void doDataFix(ClsTermFix clsTermFix) {
        String billNo = clsTermFix.getBillNo();
        String termId = clsTermFix.getTermId();
        try {
            baseTxService.accept(clsTermFix, (ClsTermFix termFix) -> {
                QClsTerm qClsTerm = QClsTerm.clsTerm;
                ClsTerm clsTerm = new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
                        .where(qClsTerm.billNo.eq(billNo).and(qClsTerm.termId.eq(termId))).fetchOne();
                QClsLoan qClsLoan = QClsLoan.clsLoan;
                ClsLoan clsLoan = new JPAQueryFactory(clsEm).select(qClsLoan).from(qClsLoan)
                        .where(qClsLoan.billNo.eq(billNo)).fetchOne();
                if (clsTerm == null || clsLoan == null) {
                    log.warn("no need fix term by termId: {} and billNo: {}", termId, billNo);
                    return;
                }
                ClsTerm preClsTerm = new ClsTerm();
                preClsTerm.fillValueFromBO(clsTerm.toBO());
                ClsLoan preClsLoan = new ClsLoan();
                preClsLoan.fillValueFromBO(clsLoan.toBO());
                // 分期扩展数据
                QClsTermExt qClsTermExt = QClsTermExt.clsTermExt;
                ClsTermExt clsTermExt = new JPAQueryFactory(clsEm).select(qClsTermExt).from(qClsTermExt)
                        .where(qClsTermExt.billNo.eq(billNo).and(qClsTermExt.termId.eq(termId))).fetchOne();
                ClsTermExt preTermExt = null;
                if (clsTermExt != null) {
                    preTermExt = new ClsTermExt();
                    preTermExt.fillValueFromBO(clsTermExt.toBO());
                }

                // 设值
                AdjustStatus adjustStatus = AdjustStatus.F;
                LoanInfo loanInfo = null;
                String loanExtraContent = null;
                String extend = clsTermFix.getExtend();
                if (StringUtils.isNotBlank(extend)) {
                    TermRepairExtend termRepairExtend = JSONObject.parseObject(extend, TermRepairExtend.class);
                    this.fillPreData(preClsTerm, preClsLoan, preTermExt, termRepairExtend);
                    this.fillPostData(clsTerm, clsLoan, clsTermExt, termRepairExtend);
                    adjustStatus = ObjectUtils.defaultIfNull(termRepairExtend.getAdjustStatus(), AdjustStatus.F);
                    loanInfo = getLoanInfo(termRepairExtend.getEventId());
                    loanExtraContent = termRepairExtend.getLoanExtraContent();
                }

                //调台账处理
                String loanAdjustId = UUID.randomUUID().toString();
                List<Integer> termNos = Lists.newArrayList();
                AdjustType adjustType = getAdjustType(termFix.getFixType());
                standingBookCom.generateTermLog(preClsTerm, clsTerm, adjustType, loanAdjustId, null, loanAdjustId, preTermExt, clsTermExt);
                termNos.add(clsTerm.getTermNo());
                standingBookCom.generateLoanLogFix(preClsLoan, clsLoan, adjustType, loanAdjustId, loanAdjustId, loanInfo, adjustStatus.name(), loanExtraContent,termNos);
                // 联合贷拆分子借据
                jointLoanService.generateJointLoanSubLoan(loanAdjustId, clsLoan);

                // 更新fixStatus
                clsTermFix.setFixStatus(TermFixStatus.SUCCESS.name());
                rClsTermFix.save(clsTermFix);
            });
        } catch (Exception e) {
            log.error(String.format("doDataFix error by termId %s", termId), e);
            // 更新fixStatus
            clsTermFix.setFixStatus(TermFixStatus.FAIL.name());
            rClsTermFix.save(clsTermFix);
        }
    }

    /**
     * 设值台账前值
     *
     * @param preClsTerm
     * @param preClsLoan
     * @param preTermExt
     * @param termRepairExtend
     */
    private void fillPreData(ClsTerm preClsTerm, ClsLoan preClsLoan, ClsTermExt preTermExt, TermRepairExtend termRepairExtend) {
        if (termRepairExtend != null) {
            if (termRepairExtend.getPreClsTerm() != null) {
                TermRepairMapping.INSTANCE.setPreTermData(termRepairExtend.getPreClsTerm(), preClsTerm);
            }
            if (termRepairExtend.getPreClsTermExt() != null) {
                TermRepairMapping.INSTANCE.setPreTermExtData(termRepairExtend.getPreClsTermExt(), preTermExt);
            }
            if (termRepairExtend.getPreClsLoan() != null) {
                TermRepairMapping.INSTANCE.setPreLoanData(termRepairExtend.getPreClsLoan(), preClsLoan);
            }
        }
    }

    /**
     * 设值台账后值
     *
     * @param clsTerm
     * @param clsLoan
     * @param clsTermExt
     * @param termRepairExtend
     */
    private void fillPostData(ClsTerm clsTerm, ClsLoan clsLoan, ClsTermExt clsTermExt, TermRepairExtend termRepairExtend) {

    }

    /**
     * 设值eventId序号
     *
     * @return
     */
    private LoanInfo getLoanInfo(String evetId) {
        if (StringUtils.isNotBlank(evetId)) {
            LoanInfo info = new LoanInfo();
            ClsLedgerSeq ledgerSeq = new ClsLedgerSeq();
            ledgerSeq.setEventId(evetId);
            info.setLedgerSeq(ledgerSeq);
            return info;
        }
        return null;
    }

    /**
     * 设置AdjustType
     *
     * @return
     */
    private AdjustType getAdjustType(String fixType) {
        return AdjustType.valueOf(fixType);
    }

}
