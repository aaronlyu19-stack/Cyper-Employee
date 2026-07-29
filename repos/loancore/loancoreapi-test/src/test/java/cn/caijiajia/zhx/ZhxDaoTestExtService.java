package cn.caijiajia.zhx;

import cn.caijiajia.DataFileUtil;
import cn.caijiajia.FundLoanCheckData;
import cn.caijiajia.LoanCheckData;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.zhx.*;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.BasePo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ZhxDaoTestExtService {
    @Autowired
    private ZHXLoanDaoImpl zhxLoanDao;
    @Autowired
    private ZHXTermDaoImpl zhxTermDao;
    @Autowired
    private ZHXOrderDaoImpl orderDao;
    @Autowired
    private ZHXLoanLogDaoImpl loanLogDao;
    @Autowired
    private ZHXTermLogDaoImpl termLogDao;
    @Autowired
    private ZHXLedgerSeqDaoImpl ledgerSeqDao;
    @Autowired
    private ZHXLoanCodeImpl zhxLoanCode;
    @Autowired
    private ZHXOrderDaoImpl zhxOrderDao;
    @Autowired
    private ZHXTermExtDaoImpl zhxTermExtDao;
    @Autowired
    private DaoFactory daoFactory;

    @Autowired
    private ZHXOrderFundDaoImpl orderFundDao;
    @Autowired
    private ZHXLoanFundDaoImpl loanFundDao;
    @Autowired
    private ZHXLoanFundLogDaoImpl loanFundLogDao;
    @Autowired
    private ZHXTermFundDaoImpl termFundDao;
    @Autowired
    private ZHXTermFundLogDaoImpl termFundLogDao;
    @Autowired
    private ZHXLoanCodeFundImpl zhxLoanCodeFund;
    @Autowired
    private ZHXLedgerSeqFundDaoImpl zhxLedgerSeqFundDao;
    @Autowired
    private ZHXLoanTagDaoImpl zhxLoanTagDao;
    @Autowired
    private ZHXTermTagDaoImpl zhxTermTagDao;

    @Transactional(rollbackFor = Exception.class)
    public void clearFundLoanData(String uid) {
        List<Long> ids = orderFundDao.findByUid(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            orderFundDao.deleteByPrimaryKeys(ids);
        }

        ids = loanFundDao.findByUid(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            loanFundDao.deleteByPrimaryKeys(ids);
        }

        ids = loanFundLogDao.findByUid(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            loanFundLogDao.deleteByPrimaryKeys(ids);
        }

        ids = termFundDao.findByUid(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            termFundDao.deleteByPrimaryKeys(ids);
        }

        ids = termFundLogDao.findByUid(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            termFundLogDao.deleteByPrimaryKeys(ids);
        }

        ids = zhxLoanCodeFund.findByUid(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxLoanCodeFund.deleteByPrimaryKeys(ids);
        }

        ids = zhxLedgerSeqFundDao.findLedgerSeqFundList(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxLedgerSeqFundDao.deleteByPrimaryKeys(ids);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void cleanLoanData(String uid) {
        List<Long> ids = zhxLoanDao.findLoanListByUid(uid).stream().map(BasePo::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxLoanDao.deleteByPrimaryKeys(ids);
        }

        ids = zhxTermDao.findTermList(uid).stream().map(BaseDO::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxTermDao.deleteByPrimaryKeys(ids);
        }

        ids = orderDao.findOrderList(uid).stream().map(BaseDO::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxTermDao.deleteByPrimaryKeys(ids);
        }

        ids = loanLogDao.findLoanLogList(uid).stream().map(BaseDO::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            loanLogDao.deleteByPrimaryKeys(ids);
        }

        ids = termLogDao.findTermLogList(uid).stream().map(BaseDO::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            termLogDao.deleteByPrimaryKeys(ids);
        }

        ids = ledgerSeqDao.findLedgerSeqList(uid).stream().map(BaseDO::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            ledgerSeqDao.deleteByPrimaryKeys(ids);
        }

        ids = zhxLoanCode.findByUid(uid).stream().map(BaseDO::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxLoanCode.deleteByPrimaryKeys(ids);
        }

        ids = zhxOrderDao.findOrderList(uid).stream().map(BaseDO::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxOrderDao.deleteByPrimaryKeys(ids);
        }
        ids = zhxLoanTagDao.findLoanTagList(uid).stream().map(BaseDO::getId).collect(Collectors.toList());;
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxLoanTagDao.deleteByPrimaryKeys(ids);
        }

        ids = zhxTermTagDao.findTermTagList(uid).stream().map(BaseDO::getId).collect(Collectors.toList());;
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxTermTagDao.deleteByPrimaryKeys(ids);
        }

        ids = zhxTermExtDao.findTermExtList(uid).stream().map(BaseDO::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxTermExtDao.deleteByPrimaryKeys(ids);
        }
    }

    /**
     * 查询数据
     *
     * @param uid uid
     * @return 查询数据
     */
    public LoanCheckData findLoanCheckData(String uid) {
        LoanCheckData checkData = new LoanCheckData();
        ILoanDao dao = daoFactory.getDao(ILoanDao.class);
        List<LoanDO> loanList = dao.findLoanList(uid);
        checkData.loanMap = loanList.stream().collect(Collectors.toMap(LoanDO::getBillNo, e -> e));

        ILoanLogDao loanLogDao = daoFactory.getDao(ILoanLogDao.class);
        List<LoanLogDO> loanLogList = loanLogDao.findLoanLogList(uid);
        checkData.loanLogDOMap = loanLogList.stream().collect(Collectors.groupingBy(LoanLogDO::getAdjustId,Collectors.toMap(LoanLogDO::getBillNo, e -> e)) );

        ITermDao termDao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList = termDao.findTermList(uid);
        checkData.termMap = termList.stream().collect(Collectors.toMap(it -> LoanCheckData.termMapKey(it.getBillNo(), it.getTermNo()), e -> e));

        ITermLogDao ITermLogDao = daoFactory.getDao(ITermLogDao.class);
        List<TermLogDO> termLogList = ITermLogDao.findTermLogList(uid);

        termLogList.stream().forEach(it -> {
            checkData.termLogDOMap.putIfAbsent(it.getAdjustId(), Maps.newHashMap());
            Map<String, TermLogDO> stringClsTermLogEntityMap = checkData.termLogDOMap.get(it.getAdjustId());
            stringClsTermLogEntityMap.put(LoanCheckData.termMapKey(it.getBillNo(), it.getTermNo()), it);
        });

        ILoanCodeDao iLoanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        List<LoanCodeDO> loanCodeDOList = iLoanCodeDao.findByUid(uid);
        loanCodeDOList.stream().forEach(it -> {
            String termKey = LoanCheckData.termMapKey(it.getBillNo(), it.getTermNo());
            checkData.loanCodeMap.putIfAbsent(termKey, Lists.newArrayList());
            checkData.loanCodeMap.get(termKey).add(it);
        });

        return checkData;
    }

    public FundLoanCheckData findFundLoanData(String uid) {
        FundLoanCheckData checkData = new FundLoanCheckData();
        ILoanFundDao dao = daoFactory.getDao(ILoanFundDao.class);
        List<LoanFundDO> loanList = dao.findByUid(uid);
        checkData.loamMap = loanList.stream().collect(Collectors.toMap(LoanFundDO::getBillNo, e -> e));

        ILoanFundLogDao fundLogDao = daoFactory.getDao(ILoanFundLogDao.class);
        List<LoanFundLogDO> loanLogList = fundLogDao.findByUid(uid);
        checkData.loanLogDOMap = loanLogList.stream().collect(Collectors.groupingBy(LoanFundLogDO::getAdjustId,Collectors.toMap(LoanFundLogDO::getBillNo, e -> e)));


        ITermFundDao termDao = daoFactory.getDao(ITermFundDao.class);
        List<TermFundDO> termList = termDao.findByUid(uid);
        checkData.termMap = termList.stream().collect(Collectors.toMap(it -> LoanCheckData.termMapKey(it.getBillNo(), it.getTermNo()), e -> e));

        ITermFundLogDao ITermLogDao = daoFactory.getDao(ITermFundLogDao.class);
        List<TermFundLogDO> termLogList = ITermLogDao.findByUid(uid);

        termLogList.stream().forEach(it -> {
            checkData.termLogDOMap.putIfAbsent(it.getAdjustId(), Maps.newHashMap());
            Map<String, TermFundLogDO> stringClsTermLogEntityMap = checkData.termLogDOMap.get(it.getAdjustId());
            stringClsTermLogEntityMap.put(LoanCheckData.termMapKey(it.getBillNo(), it.getTermNo()), it);
        });

        ILoanCodeFundDao iLoanCodeDao = daoFactory.getDao(ILoanCodeFundDao.class);
        List<LoanCodeFundDO> loanCodeDOList = iLoanCodeDao.findByUid(uid);
        loanCodeDOList.stream().forEach(it -> {
            checkData.loanCodeMap.putIfAbsent(LoanCheckData.termMapKey(it.getBillNo(), it.getTermNo()), Lists.newArrayList());
            checkData.loanCodeMap.get(LoanCheckData.termMapKey(it.getBillNo(), it.getTermNo())).add(it);
        });

        return checkData;
    }

    public void initLoan(String loanPath, String termPath) {
        List<LoanDO> loanBOList = DataFileUtil.readFileList(loanPath, LoanDO.class);
        ILoanDao dao = daoFactory.getDao(ILoanDao.class);
        dao.saveAll(loanBOList);

        List<TermDO> termList = DataFileUtil.readFileList(termPath, TermDO.class);
        ITermDao termDao = daoFactory.getDao(ITermDao.class);
        termDao.saveAll(termList);
        List<TermDO> query = termDao.findTermList(loanBOList.get(0).getUid());
        System.out.println(query.size());

        ILedgerSeqDao seqDao = daoFactory.getDao(ILedgerSeqDao.class);
        loanBOList.stream().forEach(it -> {
            LedgerSeqDO seqDO = new LedgerSeqDO();
            seqDO.setUid(it.getUid());
            seqDO.setBillNo(it.getBillNo());
            seqDO.setEventId(0);
            seqDao.save(seqDO);
        });
    }

    public void initLoanFund(String loanPath, String termPath) {
        List<LoanFundDO> loanBOList = DataFileUtil.readFileList(loanPath, LoanFundDO.class);
        ILoanFundDao dao = daoFactory.getDao(ILoanFundDao.class);
        dao.saveAll(loanBOList);

        List<TermFundDO> termList = DataFileUtil.readFileList(termPath, TermFundDO.class);
        ITermFundDao termDao = daoFactory.getDao(ITermFundDao.class);
        termDao.saveAll(termList);
        List<TermFundDO> query = termDao.findByUid(loanBOList.get(0).getUid());
        System.out.println(query.size());

        ILedgerSeqFundDao seqDao = daoFactory.getDao(ILedgerSeqFundDao.class);
        loanBOList.stream().forEach(it -> {
            LedgerSeqFundDO seqDO = new LedgerSeqFundDO();
            seqDO.setUid(it.getUid());
            seqDO.setBillNo(it.getBillNo());
            seqDO.setEventId(0);
            seqDao.save(seqDO);
        });
    }

}
