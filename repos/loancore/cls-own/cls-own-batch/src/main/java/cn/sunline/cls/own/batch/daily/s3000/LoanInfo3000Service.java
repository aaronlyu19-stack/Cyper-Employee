package cn.sunline.cls.own.batch.daily.s3000;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.batch.common.BatchWarnerManager;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.common.KC;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.*;

@Service
public class LoanInfo3000Service {
  private Logger logger = LoggerFactory.getLogger(getClass());
  @Autowired
  private BatchStatusFacility batchFacility;

  @Autowired
  private LoanInquirer loanInquirer;

  @Autowired
  private BatchWarnerManager batchWarnerManager;
  @PersistenceContext(unitName = "default")
  protected EntityManager em;

  QClsLoanAcct qContr = QClsLoanAcct.clsLoanAcct;

  public LoanInfo loadItemByKey(String key) {
    LoanInfo info = new LoanInfo();

    // 借据信息
    ClsLoan loan = loanInquirer.findLoanByBillNo(key);

    if(loan==null){
      logger.warn("billNo不存在[{}]", key);
      batchWarnerManager.saveWarning(batchFacility.getBatchDate(), null, "", key, "billNo不存在["+key+"]");
      return null;
    }
    //过滤订单结清场景
    if(loan.getLoanStatus().isEnd()){
      logger.warn("billNo已经结清[{}]", key);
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
//		int currTerm = info.getLoan().getTermNo().intValue();//TODO 大地保险产品loan的当期期数暂时不赋值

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
}
