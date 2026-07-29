package cn.sunline.cls.own.batch.tools;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.ddbx.s3000.noClaim.NoClaimItem;
import cn.sunline.cls.param.enums.LoanStatus;
import com.google.common.collect.Maps;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.SneakyThrows;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 大地非理赔测试
 * </pre>
 * Created by wangtaotao on 2021/3/24.
 */
public class DdbxNoClaimTestProcessService {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private PlatformTransactionManager platformTransactionManager;
    private QClsRepayPlanDdbx qClsRepayPlanDdbx = QClsRepayPlanDdbx.clsRepayPlanDdbx;
    private QClsLoan qClsLoan = QClsLoan.clsLoan;

    private List<ItemProcessor<LineItem<NoClaimItem>, ClsLoan>> pNoClaimLoan;

    @SneakyThrows
    @Transactional
    public void doProcess(String billNo) {
        TransactionStatus transaction = platformTransactionManager.getTransaction(new DefaultTransactionDefinition());
        try {
            NoClaimItem claimItem = loadItemByKey(billNo);
            LineItem<NoClaimItem> lineItem = new LineItem<>();
            lineItem.setLineNumber(1L);
            lineItem.setLineObject(claimItem);
            pNoClaimLoan.forEach(it -> {
                try {
                    it.process(lineItem);
                } catch (Exception ex) {
                    throw new CjjServerException(ex);
                }
            });
            em.flush();
            platformTransactionManager.commit(transaction);
        } catch (Exception ex) {
            logger.error("Start process pClaimLoan error.", ex);
            platformTransactionManager.rollback(transaction);
        }
    }

    protected NoClaimItem loadItemByKey(String key) {
        NoClaimItem noClaimItem = new NoClaimItem();
        Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
        Map<Integer, ClsTerm> preTermMap = Maps.newLinkedHashMap();
        List<ClsRepayPlanDdbx> clsRepayPlanDdbxList = new JPAQueryFactory(em).selectFrom(qClsRepayPlanDdbx).where(qClsRepayPlanDdbx.orderId.eq(key)).orderBy(qClsRepayPlanDdbx.bizDate.desc()).fetch();
        ClsLoan clsLoan = new JPAQueryFactory(em).selectFrom(qClsLoan).where(qClsLoan.billNo.eq(key)).fetchFirst();
        if (null == clsLoan) {
            return null;
        }
        if (clsLoan.getLoanStatus().equals(LoanStatus.A) || clsLoan.getLoanStatus().equals(LoanStatus.S)) {
            return null;
        }
        ClsLoan preLoan = new ClsLoan();
        preLoan.fillValueFromBO(clsLoan.toBO());
        List<ClsTerm> clsTermList = loanInquirer.findTermByBillNoDDBX(clsLoan.getBillNo());
        if (CollectionUtils.isEmpty(clsTermList)) {
            return null;
        }
        for (ClsTerm term : clsTermList) {
            termMap.put(term.getTermNo(), term);
            ClsTerm preTerm = new ClsTerm();
            preTerm.fillValueFromBO(term.toBO());
            preTermMap.put(preTerm.getTermNo(), preTerm);
            noClaimItem.setClsRepayPlanDdbxList(clsRepayPlanDdbxList);
            noClaimItem.setClsLoan(clsLoan);
            noClaimItem.setClsTermList(clsTermList);
            noClaimItem.setPreClsLoan(preLoan);
            noClaimItem.setTermMap(termMap);
            noClaimItem.setPreTermMap(preTermMap);
        }
        return noClaimItem;
    }

    public void setpNoClaimLoan(List<ItemProcessor<LineItem<NoClaimItem>, ClsLoan>> pNoClaimLoan) {
        this.pNoClaimLoan = pNoClaimLoan;
    }
}
