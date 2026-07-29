package cn.caijiajia.loancore.component.service.query;

import cn.caijiajia.loancore.common.req.fund.FundLoanInfoQueryReq;
import cn.caijiajia.loancore.common.req.fund.FundSubLoanInfoQueryReq;
import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.resp.fund.FundLoanItem;
import cn.caijiajia.loancore.common.resp.fund.FundSubLoanInfoQueryResp;
import cn.caijiajia.loancore.common.resp.fund.FundSubLoanItem;
import cn.caijiajia.loancore.common.type.GuaranteeModelEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.mapper.FundLoanQueryMapper;
import cn.caijiajia.loancore.dal.dao.ILoanFundDao;
import cn.caijiajia.loancore.dal.dao.IOrderFundDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.domain.OrderFundDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXLoanFundDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXSubLoanFundDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXSubTermFundDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXTermFundDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanFundPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanFundPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubTermFundPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermFundPo;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2025/3/26 10:10
 */
@Service
public class FundLoanQueryService {

    @Autowired
    private ZHXTermFundDaoImpl zhxTermFundDao;
    @Autowired
    private ZHXLoanFundDaoImpl zhxLoanFundDao;
    @Autowired
    private ZHXSubLoanFundDaoImpl zhxSubLoanFundDao;
    @Autowired
    private ZHXSubTermFundDaoImpl zhxSubTermFundDao;
    @Autowired
    private FundLoanQueryMapper fundLoanQueryMapper;
    @Autowired
    private ReportQueryService reportQueryService;
    @Autowired
    private DaoFactory daoFactory;

    /**
     * 查询借据-并按订单号分组
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return Map<String, LoanFundDO>
     */
    public Map<String, LoanFundDO> loadLoanDOMap(String uid, List<String> billNoList) {
        final List<LoanFundDO> loanDOList = this.findLoan(uid, billNoList);
        return ClsCollectionUtil.toMap(loanDOList, LoanFundDO::getBillNo);
    }

    /**
     * 查询订单交易记录
     *
     * @param uid               用户id
     * @param origExtBizOrderId 外部交易流水号
     * @param orderId  orderId
     * @return 订单交易记录
     */
    public List<OrderFundDO> findOrderListByOrderId(String uid, String origExtBizOrderId, List<String> orderId) {
        final IOrderFundDao orderFundDao = daoFactory.getDao(IOrderFundDao.class);
        return orderFundDao.findOrderListByOrderId(uid, origExtBizOrderId, orderId);
    }

    /**
     * 查询订单信息,并按订单号分组
     *
     * @param uid        用户id
     * @param billNoList 订单号列表
     * @return Map<String, LoanBO>
     */
    public Map<String, LoanBO> loadLoanMap(String uid, List<String> billNoList) {
        final List<LoanFundDO> loanFundDOList = findLoan(uid, billNoList);
        final List<LoanBO> loanBOList = fundLoanQueryMapper.convertLoan(loanFundDOList);
        return ClsCollectionUtil.toMap(loanBOList, LoanBO::getBillNo);
    }

    /**
     * 查询订单信息,并按订单号分组
     *
     * @param uid             用户id
     * @param repayLoanBOList 订单号列表
     * @return Map<String, LoanBO>
     */
    public Map<String, LoanBO> loadLoanMapByRepay(String uid, List<RepayLoanBO> repayLoanBOList) {
        List<String> billNoList = repayLoanBOList.stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        return this.loadLoanMap(uid, billNoList);
    }

    /**
     * 查询借据
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 借据
     */
    public List<LoanFundDO> findLoan(String uid, List<String> billNoList) {
        final ILoanFundDao loanFundDao = daoFactory.getDao(ILoanFundDao.class);
        return loanFundDao.findLoanList(uid, billNoList);
    }

    /**
     * 查询借据
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 借据
     */
    public LoanFundDO findLoan(String uid, String billNo) {
        final ILoanFundDao loanDao = daoFactory.getDao(ILoanFundDao.class);
        return loanDao.findLoanFund(uid, billNo);
    }

    /**
     * 查询订单交易记录
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 订单交易记录
     */
    public List<OrderFundDO> findOrderByBillNo(String uid, List<String> billNoList) {
        final IOrderFundDao orderFundDao = daoFactory.getDao(IOrderFundDao.class);
        return orderFundDao.findOrderListByBillNo(uid, billNoList);
    }

    /**
     * 查询订单交易记录
     *
     * @param uid               用户id
     * @param origExtBizOrderId 外部交易流水号
     * @return 订单交易记录
     */
    public List<OrderFundDO> findOrderListByOrigOrderId(String uid, String origExtBizOrderId) {
        final IOrderFundDao orderFundDao = daoFactory.getDao(IOrderFundDao.class);
        return orderFundDao.findOrderListByOrigOrderId(uid, origExtBizOrderId);
    }


    /**
     * 资方借据查询
     *
     * @param req 查询请求体
     * @return 资方借据分页结果
     */
    public PaginationResp<FundLoanItem> loanInfoQuery(FundLoanInfoQueryReq req) {
        List<String> reportBillNos = reportQueryService.queryReportOrder(req.getUid(), null);
        if (CollectionUtils.isEmpty(reportBillNos)) {
            return new PaginationResp<>(req.getCurrentPage(), req.getPageSize(), 0L, 0, null);
        }
        PaginationResp<ClsTermFundPo> termFundPos = zhxTermFundDao.findTermFundPosWithReportBillNo(req, reportBillNos);
        List<ClsTermFundPo> fundPos = termFundPos.getData();
        if (CollectionUtils.isEmpty(fundPos)) {
            return new PaginationResp<>(req.getCurrentPage(), req.getPageSize(), termFundPos.getTotal(), termFundPos.getPages(), null);
        }

        List<String> billNos = fundPos.stream().map(ClsTermFundPo::getBillNo).distinct().collect(Collectors.toList());
        List<ClsLoanFundPo> loanFundPos = zhxLoanFundDao.findLoanFundPoListByBillNos(req.getUid(), billNos);
        List<ClsTermFundPo> terms = zhxTermFundDao.findTermFundPos(req, billNos);
        List<FundLoanItem> fundLoanItems = fundLoanQueryMapper.convertFundLoanItem(loanFundPos, terms);
        Map<String, FundLoanItem> fundLoanItemMap = fundLoanItems.stream().collect(Collectors.toMap(FundLoanItem::getBillNo, Function.identity()));
        List<FundLoanItem> items = fundPos.stream().map(po -> fundLoanItemMap.get(po.getBillNo()))
                .collect(Collectors.toList());
        return new PaginationResp<>(req.getCurrentPage(), req.getPageSize(), termFundPos.getTotal(), termFundPos.getPages(), items);
    }

    /**
     * 资方子借据查询
     *
     * @param req 查询请求体
     * @return 资方子借据分页结果
     */
    public FundSubLoanInfoQueryResp subLoanInfoQuery(FundSubLoanInfoQueryReq req) {
        FundSubLoanInfoQueryResp resp = new FundSubLoanInfoQueryResp();
        resp.setUid(req.getUid());
        if (CollectionUtils.isEmpty(req.getGuaranteeModel()) || req.getGuaranteeModel().contains(GuaranteeModelEnum.INDEPENDENT.name())) {
            throw new RuntimeException("暂时只支持查询联合担保");
        }
        List<ClsSubLoanFundPo> subLoanFundPoList = zhxSubLoanFundDao.findSubLoanFundPoList(req);
        if (CollectionUtils.isEmpty(subLoanFundPoList)) {
            return BaseResp.newSuccessResp(resp);
        }
        List<String> subBillNos = subLoanFundPoList.stream()
                .map(ClsSubLoanFundPo::getSubBillNo).collect(Collectors.toList());
        List<ClsSubTermFundPo> subTermFundPos = zhxSubTermFundDao.findSubTermPoListBySubBillNo(req.getUid(), subBillNos);
        List<FundSubLoanItem> fundSubLoanItems = fundLoanQueryMapper.convertFundSubLoanItem(subLoanFundPoList, subTermFundPos);

        resp.setFundSubLoanItems(fundSubLoanItems);
        return BaseResp.newSuccessResp(resp);

    }

    /**
     * 查询借据
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 借据
     */
    public LoanFundDO findLoanFund(String uid, String billNo) {
        final ILoanFundDao loanFundDao = daoFactory.getDao(ILoanFundDao.class);
        return loanFundDao.findLoanFund(uid, billNo);
    }
}
