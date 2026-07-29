package cn.sunline.cls.own.batch.daily.s6000;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.posting.AcctingManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.ddbx.s3000.claim.ClaimItem;
import cn.sunline.cls.own.batch.ddbx.s3000.noClaim.NoClaimItem;
import cn.sunline.cls.param.enums.BalSheet;
import cn.sunline.cls.param.enums.DailySourceEnum;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.KC;
import cn.sunline.storage.StorageSystem;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.nio.ByteBuffer;
import java.util.*;

@Service
public class LoanInfoService {
  private Logger logger = LoggerFactory.getLogger(getClass());
  @Autowired
  private BatchStatusFacility batchFacility;
  @Autowired
  private AcctingManager acctingManager;
  @Autowired
  private LoanInquirer loanInquirer;
  @Autowired
  private ContrInquirer contrInquirer;

  @PersistenceContext(unitName = "default")
  protected EntityManager em;

  @Value("#{env['batchLoadKeyPageSize']?:100000}")
  private long batchLoadKeyPageSize;

  @Value("#{env['batchFileKeysCount']?:100}")
  private int batchFileKeysCount;

  //@Value("#{jobParameters['charset']?:'utf-8'}")
  private String charset = "utf-8";

  //@Value("#{jobParameters['lineBreak']?:'\n'}")
  private String lineBreak = "\n";

  @Autowired
  private LoanCoreAppConfig loanCoreAppConfig;

  /**
   * <p>
   * 文件存储服务
   * </p>
   */
  @Autowired
  StorageSystem storageSystem;

  QClsLoan qLoan = QClsLoan.clsLoan;
  private QClsRepayPlanDdbx qClsRepayPlanDdbx = QClsRepayPlanDdbx.clsRepayPlanDdbx;



  public List<LoanInfo> loadItemByKey(List<Long> keys) {
    List<LoanInfo> infos = new ArrayList<>();
    List<Long> logInfos = new ArrayList<>();
    // 借据信息
    List<ClsLoan> loans = loanInquirer.findLoansByIds(keys);
    List<String> contrNos = new ArrayList<>();
    List<String> billNos = new ArrayList<>();
    for (ClsLoan clsLoan : loans) {
      contrNos.add(clsLoan.getLoanAcctNo());
      billNos.add(clsLoan.getBillNo());
    }
    // 合同信息
    Map<String, ClsLoanAcct> contrMaps = contrInquirer.findAcctByContrNos(contrNos);
    // 期供信息
    Map<String, Map<Integer, ClsTerm>> termMaps = loanInquirer.findTermByBillNos(billNos);
    // 借据台账序列表
    Map<String, ClsLedgerSeq> seqMap = loanInquirer.findledgerSeqsByBillNos(billNos);

    Map<String, ClsLoanExt> loanExtMap = loanInquirer.findClsLoanExtByBillNos(billNos);
    //ClsTermExt 信息
    Map<String, Map<String, ClsTermExt>> clsTermExtMaps = loanInquirer.findTermExtByBillNos(billNos);

    for (ClsLoan loan : loans) {
      KC.threadLocal.setCurrentOrg(loan.getOrg());
      //过滤订单结清场景
      if(loan.getLoanStatus().isEnd()){
        logger.warn("billNo已经结清[{}]", loan.getBillNo());
        continue;
      }
      if (contrMaps.containsKey(loan.getLoanAcctNo())) {
        LoanInfo info = new LoanInfo();
        info.setContr(contrMaps.get(loan.getLoanAcctNo()));

        ClsLoan preLoan = new ClsLoan();
        preLoan.fillValueFromBO(loan.toBO());
        info.setLoan(loan);
        info.setPreClsLoan(preLoan);

        if (logger.isDebugEnabled()) {
          logger.debug("入账前数据收集：org[{}],contractNo[{}],billNo[{}]", loan.getOrg(), loan.getLoanAcctNo(),
              loan.getBillNo());
        }

        info.setBatch(true);
        info.setProcessDate(batchFacility.getBatchDate());
        info.setBizDate(batchFacility.getSystemStatus().getBizDate());

        Map<Integer, ClsTerm> terms = termMaps.get(loan.getBillNo());
        Map<String, ClsTermExt> termExts = (clsTermExtMaps == null? new LinkedHashMap<>() : clsTermExtMaps.get(loan.getBillNo()));
        int size = KcNumberUtils.preventDilatation(terms.size());

        Map<Integer, ClsTerm> termMap = new LinkedHashMap<>(size);
        Map<Integer, ClsTerm> preTermMap = new LinkedHashMap<>(size);
        Map<Integer, BalSheet> balSheetMap = new HashMap<>(size);
        List<ClsTerm> termList = Lists.newArrayList();
        int currTerm = info.getLoan().getTermNo().intValue();

        Map<String, ClsTermExt> termExtMap = new LinkedHashMap<>(size);
        Map<String, ClsTermExt> preTermExtMap = new LinkedHashMap<>(size);

        for (Map.Entry<Integer, ClsTerm> entry : terms.entrySet()) {
          ClsTerm term = entry.getValue();
          balSheetMap.put(term.getTermNo(),
              acctingManager.getBalSheet(term, info.getProcessDate(), info.isBatch()));
          ClsTerm preTerm = new ClsTerm();
          preTerm.fillValueFromBO(term.toBO());
          termMap.put(term.getTermNo(), term);
          preTermMap.put(preTerm.getTermNo(), preTerm);

          //要判断可能不存在
          if(termExts != null && termExts.get(term.getTermId()) != null){
            ClsTermExt termExt = termExts.get(term.getTermId());
            ClsTermExt preTermExt = new ClsTermExt();
            preTermExt.fillValueFromBO(termExt.toBO());
            termExtMap.put(termExt.getTermId(), termExt);
            preTermExtMap.put(preTermExt.getTermId(), preTermExt);
          }


          if (term.getTermType().isXfrOut()) {
            info.setXfrOutTerm(term);
          }

          if (term.getTermNo().intValue() < currTerm || term.equals(info.getXfrOutTerm())
              || (term.getTermNo() == currTerm && term.getTermStatus().isOverDue())) {
            termList.add(term);
          }
        }

        info.setTermList(termList);
        info.setCurrTerm(termMap.get(currTerm));
        info.setTermMap(termMap);
        info.setPreTermMap(preTermMap);
        info.setBalSheetMap(balSheetMap);

        info.setTermFeeMap(new HashMap<>());
        info.setLoanFeeDefList(new ArrayList<ClsLoanFeeDef>());

        // 获取cls_ledger_seq
        info.setLedgerSeq(seqMap.get(loan.getBillNo()));
        info.setClsLoanExt(loanExtMap.get(loan.getBillNo()));
        info.setPreTermExtMap(preTermExtMap);
        info.setTermExtMap(termExtMap);

        infos.add(info);
        logInfos.add(loan.getId());
      }
    }


    return infos;
  }

  /**
   * writeKeysFile
   * @param resource
   * @throws Exception
   */
  public void writeKeysFile(cn.sunline.storage.model.Resource resource, DailySourceEnum fromSource) throws Exception {
    logger.info("batchLoadKeyPageSize值为{}", batchLoadKeyPageSize);
    long times = System.currentTimeMillis();
    Long position = 0L;
    Tuple offsetLimit = new JPAQueryFactory(em).select(qLoan.id.min(), qLoan.id.max()).from(qLoan).fetchOne();
    Long min = offsetLimit.get(0, Long.class);
    Long max = offsetLimit.get(1, Long.class);
    Long count = 0L;
    logger.info("开始循环，min{}，max{}",min,max);
    List<String> supportCutDayTag = fetchSupportCutDayTag(fromSource);
    logger.info("fromSource:{},supportCutDayTag:{}", fromSource, supportCutDayTag);
    for (long i = min; i <= max; i +=  batchLoadKeyPageSize) {
      long offsite = i + batchLoadKeyPageSize - 1;
      BooleanExpression expression = qLoan.id.between(i, offsite);//查询条件表达式
      List<Long> keys = new JPAQueryFactory(em).select(qLoan.id).from(qLoan)
              .where(expression, qLoan.setupDate.loe(batchFacility.getBatchDate())
                      , qLoan.loanStatus.in(LoanStatus.N,LoanStatus.O,LoanStatus.T)
                      , qLoan.bank.notIn(loanCoreAppConfig.getDailyJobCfgBo().getNotSupportArcuPenBank())
                      , qLoan.cutDayTag.in(supportCutDayTag)
              )
              .orderBy(qLoan.id.asc()).fetch();
      logger.info("i={},offsite={}keys.size={},CollectionUtils.isEmpty(keys)={}",
              i,offsite,keys.size(),CollectionUtils.isEmpty(keys));
      if (CollectionUtils.isEmpty(keys)) {
        continue;
      }
      count += keys.size();
      logger.info("count={}",count);
      for(List<Long> list : Lists.partition(keys, batchFileKeysCount)){
        // 每次取batchFileKeysCount个作为文件的一行数据
        byte[] bytes = KC.json.serializerNoType(list).getBytes(charset);
        byte[] lineBreakBytes = lineBreak.getBytes(charset);
        position = storageSystem.append(resource, ByteBuffer.wrap(bytes), false, position);
        position = storageSystem.append(resource, ByteBuffer.wrap(lineBreakBytes), false, position);
      }
      position = storageSystem.refresh(resource, position);
    }
    logger.info("R6000LoanInfo writeKeysFile count:[{}] time:[{}]", count, System.currentTimeMillis() - times);
  }


  public ClaimItem ddbxClaimLoadItemByKey(String key) {
    ClaimItem claimItem = new ClaimItem();
    Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
    Map<Integer, ClsTerm> preTermMap = Maps.newLinkedHashMap();
    List<ClsRepayPlanDdbx> clsRepayPlanDdbxList = new JPAQueryFactory(em).selectFrom(qClsRepayPlanDdbx).where(qClsRepayPlanDdbx.orderId.eq(key)).orderBy(qClsRepayPlanDdbx.bizDate.desc()).fetch();
    ClsLoan clsLoan = new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.billNo.eq(key)).fetchFirst();
    if (null == clsLoan) {
      return null;
    }
    if(clsLoan.getLoanStatus().equals(LoanStatus.A)||clsLoan.getLoanStatus().equals(LoanStatus.S)){
      return null;
    }
    ClsLoan preLoan = new ClsLoan();
    preLoan.fillValueFromBO(clsLoan.toBO());
    //根据借据号查询所有term
    List<ClsTerm> allTerms = loanInquirer.findTermByBillNoDDBX(clsLoan.getBillNo());
    if(org.apache.commons.collections.CollectionUtils.isEmpty(allTerms)){
      return null;
    }
    for(ClsTerm term : allTerms){
      termMap.put(term.getTermNo(), term);

      ClsTerm preTerm=new ClsTerm();
      preTerm.fillValueFromBO(term.toBO());
      preTermMap.put(preTerm.getTermNo(), preTerm);
    }
    claimItem.setTermList(allTerms);
    claimItem.setClsLoan(clsLoan);
    claimItem.setPreClsLoan(preLoan);
    claimItem.setClsRepayPlanDdbxList(clsRepayPlanDdbxList);
    claimItem.setTermMap(termMap);
    claimItem.setPreTermMap(preTermMap);
    return claimItem;
  }

  public NoClaimItem ddbxNoClaimLoadItemByKey(String key) {
    NoClaimItem noClaimItem = new NoClaimItem();
    Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
    Map<Integer, ClsTerm> preTermMap = Maps.newLinkedHashMap();
    List<ClsRepayPlanDdbx> clsRepayPlanDdbxList = new JPAQueryFactory(em).selectFrom(qClsRepayPlanDdbx).where(qClsRepayPlanDdbx.orderId.eq(key)).orderBy(qClsRepayPlanDdbx.bizDate.desc()).fetch();
    ClsLoan clsLoan = new JPAQueryFactory(em).selectFrom(qLoan).where(qLoan.billNo.eq(key)).fetchFirst();
    if (null == clsLoan) {
      return null;
    }
    if(clsLoan.getLoanStatus().equals(LoanStatus.A)||clsLoan.getLoanStatus().equals(LoanStatus.S)){
      return null;
    }
    ClsLoan preLoan = new ClsLoan();
    preLoan.fillValueFromBO(clsLoan.toBO());
    List<ClsTerm> clsTermList = loanInquirer.findTermByBillNoDDBX(clsLoan.getBillNo());
    if (org.apache.commons.collections.CollectionUtils.isEmpty(clsTermList)) {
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


  /**
   * 获取支持的日切标示
   * @param fromSource
   * @return
   */
  private List<String> fetchSupportCutDayTag(DailySourceEnum fromSource){
    List<String> supportCutDayTag = new ArrayList<>();
    if(DailySourceEnum.preDailyJob.equals(fromSource)){
      supportCutDayTag = loanCoreAppConfig.getDailyJobCfgBo().getPreDailyJobCutDayTag();
    } else if(DailySourceEnum.dailyJob.equals(fromSource)){
      supportCutDayTag = loanCoreAppConfig.getDailyJobCfgBo().getDailyJobCutDayTag();
    }
    return supportCutDayTag;
  }

}
