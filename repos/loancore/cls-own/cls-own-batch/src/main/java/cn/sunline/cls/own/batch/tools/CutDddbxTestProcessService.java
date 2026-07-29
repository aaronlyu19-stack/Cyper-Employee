package cn.sunline.cls.own.batch.tools;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/01/15 10:04
 */
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.batch.common.BatchWarnerManager;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.daily.s7000.CutMessageItem;
import cn.sunline.cls.own.batch.daily.s7000.MessageItem;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.KC;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 测试环境和单元测试用.
 * 生产环境不能用.
 */
public class CutDddbxTestProcessService {

    private Logger logger = LoggerFactory.getLogger(getClass());
    @PersistenceContext(unitName = "default")
    protected EntityManager em;

    @Autowired
    private PlatformTransactionManager platformTransactionManager;
    @Autowired
    private BatchWarnerManager batchWarnerManager;
    @Autowired
    private BatchStatusFacility batchFacility;
    @Autowired
    private LoanInquirer loanInquirer;

    QClsLoan qClsLoan = QClsLoan.clsLoan;
    QClsLoanAcct qContr = QClsLoanAcct.clsLoanAcct;
    private List<ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>>> delegateddbx;

    @Transactional
    public void ddbxProcess(String billNo) {
        TransactionStatus transaction = platformTransactionManager.getTransaction(new DefaultTransactionDefinition());
        try {
            LineItem<LoanInfo> line = new LineItem<>();
            line.setLineNumber(1L);
            line.setLineObject(ddbxLoadItemByKey(billNo));
            delegateddbx.forEach(it -> {
                try {
                    it.process(line);
                } catch (Exception ex) {
                    // logger.error("Start process daily6000 {} {} error.", DataProcUtils.append(clsLoanIds), it.getClass().getSimpleName());
                    throw new CjjServerException(ex);
                }
            });
            em.flush();
            platformTransactionManager.commit(transaction);
        }catch (Exception ex){
            logger.error("Start process daily6000 {} {} error.", ex);
            platformTransactionManager.rollback(transaction);
        }
    }

    protected MessageItem loadItemByKey(String key) {
        MessageItem item = new MessageItem();
        List<CutMessageItem> cutMessageItem = new ArrayList<>();
        List<Tuple> tuples = new JPAQueryFactory(em)
                .select(qClsLoan.businessType, qClsLoan.overDueStage.max()).from(qClsLoan)
                .where(qClsLoan.uid.eq(key).and(qClsLoan.loanStatus.in(LoanStatus.N, LoanStatus.O, LoanStatus.T)))
                .groupBy(qClsLoan.businessType).fetch();
        for (Tuple tuple : tuples) {
            CutMessageItem cutMessage = new CutMessageItem();
            cutMessage.setUid(key);
            cutMessage.setBusinessType(tuple.get(0, String.class));
            cutMessage.setMaxExceedStatus(tuple.get(1, String.class));
            cutMessageItem.add(cutMessage);
        }
        item.setCutMessageItem(cutMessageItem);
        return item;
    }

    protected LoanInfo ddbxLoadItemByKey(String key) {
        LoanInfo info = new LoanInfo();

        // 借据信息
        ClsLoan loan = loanInquirer.findLoanByBillNo(key);

        if(loan==null){
            logger.warn("billNo不存在[{}]", key);
            batchWarnerManager.saveWarning(batchFacility.getBatchDate(), null, "", key, "billNo不存在["+key+"]");
            return null;
        }
        info.setLoan(loan);
        ClsLoan preLoan = new ClsLoan();
        preLoan.fillValueFromBO(loan.toBO());
        info.setPreClsLoan(preLoan);

        KC.threadLocal.setCurrentOrg(loan.getOrg());



        logger.debug("入账前数据收集");
        logger.debug("org ------------------ " + loan.getOrg());
        logger.debug("contractNo ----------- " + loan.getLoanAcctNo());
        logger.debug("billNo --------------- " + loan.getBillNo());

        info.setBatch(true);
        info.setProcessDate(batchFacility.getBatchDate());

        // 合同信息
        ClsLoanAcct contr = new JPAQueryFactory(em).selectFrom(qContr).where(qContr.loanAcctNo.eq(loan.getLoanAcctNo())).fetchOne();
        info.setContr(contr);
        List<ClsTerm> allTerms = loanInquirer.findTermByBillNo(loan.getBillNo());

        Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
        Map<Integer, ClsTerm> preTermMap = Maps.newLinkedHashMap();
        List<ClsTerm> termList = Lists.newArrayList();
//    int currTerm = info.getLoan().getTermNo().intValue();//TODO 大地保险产品loan的当期期数暂时不赋值

        for(ClsTerm term : allTerms){
            ClsTerm preTerm=new ClsTerm();
            preTerm.fillValueFromBO(term.toBO());
            preTermMap.put(preTerm.getTermNo(), preTerm);

            termMap.put(term.getTermNo(), term);
            if(!term.getTermStatus().isEnd()){
                termList.add(term);
            }

        }

        info.setTermList(termList);//该借据下所有未结清的还款计划
        info.setTermMap(termMap);//该借据下所有的还款计划
        info.setPreTermMap(preTermMap);//获取变化前的所有term

        // 加载完整的termFeeMap
        Map<String, ClsTermFee> termFeeMap = loanInquirer.findTermFeeByBillNo(loan.getBillNo());
        info.setTermFeeMap(termFeeMap);

        // 加载loanFeeDef
        List<ClsLoanFeeDef> loanFeeDefs = loanInquirer.findLoanFeeDefList(loan.getBillNo());
        info.setLoanFeeDefList(loanFeeDefs);

        logger.debug("termList.size -------- " + termList.size());
        logger.debug("termFeeMap.size ------ " + termFeeMap.size());

        return info;
    }

    public List<ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>>> getDelegateddbx() {
        return delegateddbx;
    }

    public void setDelegateddbx(List<ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>>> delegateddbx) {
        this.delegateddbx = delegateddbx;
    }
}