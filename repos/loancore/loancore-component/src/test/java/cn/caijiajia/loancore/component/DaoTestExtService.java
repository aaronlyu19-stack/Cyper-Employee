package cn.caijiajia.loancore.component;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanCodeEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.*;
import cn.caijiajia.loancore.dal.dao.impl.zhx.*;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsOrderMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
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
public class DaoTestExtService {
    @Autowired
    private LoanRepository loanRepository;
    @Autowired
    private TermRepository termRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private LoanLogRepository loanLogRepository;
    @Autowired
    private TermLogRepository termLogRepository;
    @Autowired
    private LedgerSeqRepository ledgerSeqRepository;
    @Autowired
    private LoanCodeRepository loanCodeRepository;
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

    @Transactional(rollbackFor = Exception.class)
    public void clearLoanData(String uid) {
        loanRepository.deleteByUid(uid);
        termRepository.deleteByUid(uid);
        orderRepository.deleteByUid(uid);
        loanLogRepository.deleteByUid(uid);
        termLogRepository.deleteByUid(uid);
        ledgerSeqRepository.deleteByUid(uid);
        loanCodeRepository.deleteByUid(uid);
        clearRepayForMybatis(uid);
    }

    @Transactional(rollbackFor = Exception.class)
    public void clearFundLoanData(String uid) {
        clearFundLoanDataForMybatis(uid);
    }

    private void clearFundLoanDataForMybatis(String uid) {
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

    /**
     * 清理mybatis
     * @param uid
     */
    private void clearRepayForMybatis(String uid) {
        List<Long> ids = zhxLoanDao.findLoanListByUid(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxLoanDao.deleteByPrimaryKeys(ids);
        }

        ids = zhxTermDao.findTermList(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxTermDao.deleteByPrimaryKeys(ids);
        }

        ids = orderDao.findOrderList(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxTermDao.deleteByPrimaryKeys(ids);
        }

        ids = loanLogDao.findLoanLogList(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            loanLogDao.deleteByPrimaryKeys(ids);
        }

        ids = termLogDao.findTermLogList(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            termLogDao.deleteByPrimaryKeys(ids);
        }

        ids = ledgerSeqDao.findLedgerSeqList(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            ledgerSeqDao.deleteByPrimaryKeys(ids);
        }

        ids = zhxLoanCode.findByUid(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxLoanCode.deleteByPrimaryKeys(ids);
        }

        ids = zhxOrderDao.findOrderList(uid).stream().map(it -> it.getId()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ids)) {
            zhxOrderDao.deleteByPrimaryKeys(ids);
        }
    }

    public LoanCheckData findLoanCheckData(String uid) {
        LoanCheckData checkData = new LoanCheckData();
        ILoanDao dao = daoFactory.getDao(ILoanDao.class);
        List<LoanDO> loanList = dao.findLoanList(uid);
        checkData.loamMap = loanList.stream().collect(Collectors.toMap(LoanDO::getBillNo, e -> e));

        ITermDao termDao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList = termDao.findTermList(uid);
        checkData.termMap = termList.stream().collect(Collectors.toMap(TermDO::getTermId, e -> e));

        ITermLogDao ITermLogDao = daoFactory.getDao(ITermLogDao.class);
        List<TermLogDO> termLogList = ITermLogDao.findTermLogList(uid);

        termLogList.stream().forEach(it -> {
            checkData.termLogDOMap.putIfAbsent(it.getAdjustId(), Maps.newHashMap());
            Map<String, TermLogDO> stringClsTermLogEntityMap = checkData.termLogDOMap.get(it.getAdjustId());
            stringClsTermLogEntityMap.put(it.getTermId(), it);
        });

        ILoanCodeDao iLoanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        List<LoanCodeDO> loanCodeDOList = iLoanCodeDao.findByUid(uid);
        loanCodeDOList.stream().forEach(it -> {
            checkData.loanCodeMap.putIfAbsent(it.getTermId(), Lists.newArrayList());
            checkData.loanCodeMap.get(it.getTermId()).add(it);
        });

        return checkData;
    }

    public FundLoanCheckData findFundLoanData(String uid) {
        FundLoanCheckData checkData = new FundLoanCheckData();
        ILoanFundDao dao = daoFactory.getDao(ILoanFundDao.class);
        List<LoanFundDO> loanList = dao.findByUid(uid);
        checkData.loamMap = loanList.stream().collect(Collectors.toMap(LoanFundDO::getBillNo, e -> e));

        ITermFundDao termDao = daoFactory.getDao(ITermFundDao.class);
        List<TermFundDO> termList = termDao.findByUid(uid);
        checkData.termMap = termList.stream().collect(Collectors.toMap(TermFundDO::getTermId, e -> e));

        ITermFundLogDao ITermLogDao = daoFactory.getDao(ITermFundLogDao.class);
        List<TermFundLogDO> termLogList = ITermLogDao.findByUid(uid);

        termLogList.stream().forEach(it -> {
            checkData.termLogDOMap.putIfAbsent(it.getAdjustId(), Maps.newHashMap());
            Map<String, TermFundLogDO> stringClsTermLogEntityMap = checkData.termLogDOMap.get(it.getAdjustId());
            stringClsTermLogEntityMap.put(it.getTermId(), it);
        });

        ILoanCodeFundDao iLoanCodeDao = daoFactory.getDao(ILoanCodeFundDao.class);
        List<LoanCodeFundDO> loanCodeDOList = iLoanCodeDao.findByUid(uid);
        loanCodeDOList.stream().forEach(it -> {
            checkData.loanCodeMap.putIfAbsent(it.getTermId(), Lists.newArrayList());
            checkData.loanCodeMap.get(it.getTermId()).add(it);
        });

        return checkData;
    }

}
