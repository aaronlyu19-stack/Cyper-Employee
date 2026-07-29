package cn.caijiajia.loancore.component.service.query;

import cn.caijiajia.loancore.common.req.LendLoanQueryReq;
import cn.caijiajia.loancore.common.req.customer.CustomerLoanInfoQueryReq;
import cn.caijiajia.loancore.common.req.customer.CustomerLoanTagQueryReq;
import cn.caijiajia.loancore.common.req.customer.CustomerSubLoanInfoQueryReq;
import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.LoanItem;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.resp.customer.CustomerLoanItem;
import cn.caijiajia.loancore.common.resp.customer.CustomerLoanTagItem;
import cn.caijiajia.loancore.common.resp.customer.CustomerSubLoanInfoQueryResp;
import cn.caijiajia.loancore.common.resp.customer.CustomerSubLoanItem;
import cn.caijiajia.loancore.common.type.GuaranteeModelEnum;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanTagBo;
import cn.caijiajia.loancore.component.bo.common.SubLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.mapper.CustomerLoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.zhx.*;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanTagConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubTermPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.dto.LoanQueryDTO;
import com.google.common.collect.Maps;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <pre>
 * 订单相关查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/23
 */
@Component
public class LoanQueryService {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private ZHXTermDaoImpl zhxTermDao;
    @Autowired
    private ZHXLoanDaoImpl zhxLoanDao;
    @Autowired
    private ZHXSubLoanDaoImpl zhxSubLoanDao;
    @Autowired
    private ZHXSubTermDaoImpl zhxSubTermDao;
    @Autowired
    private CustomerLoanQueryMapper loanQueryMapper;
    @Autowired
    private ZHXTermFundDaoImpl zhxTermFundDao;
    @Autowired
    private ReportQueryService reportQueryService;

    @Value("${loan.repository.mode:STANDARD}")
    @Getter
    private String repositoryMode;

    /**
     * 资方借据查询
     *
     * @param req 查询请求体
     * @return 资方借据分页结果
     */
    public PaginationResp<CustomerLoanItem> loanInfoQuery(CustomerLoanInfoQueryReq req) {
        List<String> reportBillNos = reportQueryService.queryReportOrder(req.getUid(), null);
        if (CollectionUtils.isEmpty(reportBillNos)) {
            return new PaginationResp<>(req.getCurrentPage(), req.getPageSize(), 0L, 0, null);
        }
        if (CollectionUtils.isEmpty(req.getBillNoList())) {
            req.setBillNoList(reportBillNos);
        } else {
            List<String> filterBillNos = req.getBillNoList().stream().filter(reportBillNos::contains)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(filterBillNos)) {
                return new PaginationResp<>(req.getCurrentPage(), req.getPageSize(), 0L, 0, null);
            }
            req.setBillNoList(filterBillNos);
        }
        List<String> termIds = zhxTermFundDao.findTermIds(req);
        if (CollectionUtils.isEmpty(termIds)) {
            return new PaginationResp<>(req.getCurrentPage(), req.getPageSize(), 0L, 0, null);
        }
        PaginationResp<ClsTermPo> termPoPaginationResp = zhxTermDao.findTermPos(req, termIds);

        List<ClsTermPo> pos = termPoPaginationResp.getData();
        if (CollectionUtils.isEmpty(pos)) {
            return new PaginationResp<>(req.getCurrentPage(), req.getPageSize(), termPoPaginationResp.getTotal(), termPoPaginationResp.getPages(), null);
        }
        List<String> customerBillNos = pos.stream().map(ClsTermPo::getBillNo).collect(Collectors.toList());
        List<ClsLoanPo> loanFundPos = zhxLoanDao.findLoanListByBillNos(req.getUid(), customerBillNos);
        List<ClsTermPo> termPoList = zhxTermDao.findTermPoList(req.getUid(), customerBillNos, req);
        // ~ 过滤非代偿数据
        termPoList = termPoList.stream().filter(po -> termIds.contains(po.getTermId())).collect(Collectors.toList());

        List<CustomerLoanItem> customerLoanItems = loanQueryMapper.convertCustomerLoanItem(loanFundPos, termPoList);
        Map<String, CustomerLoanItem> customerLoanItemMap = customerLoanItems.stream().collect(Collectors.toMap(CustomerLoanItem::getBillNo, Function.identity()));
        List<CustomerLoanItem> loanItems = pos.stream().map(po -> customerLoanItemMap.get(po.getBillNo()))
                .collect(Collectors.toList());
        return new PaginationResp<>(req.getCurrentPage(), req.getPageSize(), termPoPaginationResp.getTotal(), termPoPaginationResp.getPages(), loanItems);
    }

    /**
     * 资方子借据查询
     *
     * @param req 查询请求体
     * @return 资方子借据分页结果
     */
    public CustomerSubLoanInfoQueryResp subLoanInfoQuery(CustomerSubLoanInfoQueryReq req) {
        CustomerSubLoanInfoQueryResp resp = new CustomerSubLoanInfoQueryResp();
        resp.setUid(req.getUid());
        if (CollectionUtils.isEmpty(req.getGuaranteeModel()) || req.getGuaranteeModel().contains(GuaranteeModelEnum.INDEPENDENT.name())) {
            throw new RuntimeException("暂时只支持查询联合担保");
        }
        List<ClsSubLoanPo> subLoanPoList = zhxSubLoanDao.findSubLoanPoList(req);
        if (CollectionUtils.isEmpty(subLoanPoList)) {
            return BaseResp.newSuccessResp(resp);
        }
        List<String> subBillNos = subLoanPoList.stream()
                .map(ClsSubLoanPo::getSubBillNo).collect(Collectors.toList());
        List<ClsSubTermPo> subTermPos = zhxSubTermDao.findSubTermPoListBySubBillNo(req.getUid(), subBillNos);
        List<CustomerSubLoanItem> customerSubLoanItems = loanQueryMapper.convertCustomerSubLoanItem(subLoanPoList, subTermPos);
        resp.setLoanList(customerSubLoanItems);
        return BaseResp.newSuccessResp(resp);

    }

    /**
     * 对客出让记录查询
     *
     * @param req 请求对象
     * @return 对客出让记录
     */
    public PaginationResp<CustomerLoanTagItem> loanTagQuery(CustomerLoanTagQueryReq req) {
        ILoanTagDao loanTagDao = daoFactory.getDao(ILoanTagDao.class);
        PaginationResp<LoanTagDO> loanTagDos = loanTagDao.findLoanTagDos(req);
        if (loanTagDos == null) {
            return new PaginationResp<>(req.getCurrentPage(), req.getPageSize(), 0L, 0, null);
        }
        return LoanTagConvert.INSTANCE.convertLoanTagPage(loanTagDos);

    }

    /**
     * 查询订单信息,并按订单号分组
     *
     * @param uid        用户id
     * @param billNoList 订单号列表
     * @return 订单信息
     */
    public Map<String, LoanBO> loadLoanMap(String uid, List<String> billNoList) {
        final List<LoanDO> loanDOList = findLoan(uid, billNoList);
        final List<LoanBO> loanBOList = LoanQueryMapper.INSTANCE.convertLoan(loanDOList);
        return ClsCollectionUtil.toMap(loanBOList, LoanBO::getBillNo);
    }

    /**
     * 查询订单信息
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 订单信息
     */
    public LoanBO loadLoanBo(String uid, String billNo) {
        final LoanDO loanDO = findLoan(uid, billNo);
        return LoanQueryMapper.INSTANCE.convertLoan(loanDO);
    }

    /**
     * 查询订单信息,并按订单号分组
     *
     * @param uid             用户id
     * @param repayLoanBOList 订单号列表
     * @return 订单信息
     */
    public Map<String, LoanBO> loadLoanMapByRepay(String uid, List<RepayLoanBO> repayLoanBOList) {
        List<String> billNoList = repayLoanBOList.stream().map(RepayLoanBO::getBillNo).distinct().collect(Collectors.toList());
        return loadLoanMap(uid, billNoList);
    }


    /**
     * 获取订单信息
     *
     * @param uid        用户id
     * @param billNoList 订单号列表
     * @return 订单信息
     */
    public Map<String, LoanDO> loadLoanDOMap(String uid, List<String> billNoList) {
        final List<LoanDO> loanDOList = findLoan(uid, billNoList);
        return ClsCollectionUtil.toMap(loanDOList, LoanDO::getBillNo);
    }

    /**
     * 查询借款成功订单
     */
    public LoanQueryDTO findLentLoanInfo(String uid, List<String> billNos, List<LoanStatus> loanStatusList, String exBizOrderId) {
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(uid), "用户id不能为空");
        // 按条件查询借据记录
        final ILoanDao loanDao = daoFactory.getDao(ILoanDao.class);
        final List<LoanDO> loanDOList = loanDao.findAll(uid, billNos, loanStatusList, exBizOrderId);
        return this.convertLoanQueryDTO(loanDOList, uid);
    }

    /**
     * 获取逾期订单信息
     *
     * @param uid          用户id
     * @param billNos      订单号列表
     * @param exBizOrderId 放款交易流水号
     * @return 逾期订单信息
     */
    public LoanQueryDTO findOverdueLoanInfo(String uid, List<String> billNos, String exBizOrderId) {
        return this.findLentLoanInfo(uid, billNos, LoanStatus.getOverdueStatusList(), exBizOrderId);
    }

    /**
     * 查询在贷订单
     *
     * @param uid          用户id
     * @param billNos      订单号列表
     * @param exBizOrderId 放款交易流水号
     * @return 借据信息
     */
    public LoanQueryDTO findLendingLoanInfo(String uid, List<String> billNos, String exBizOrderId) {
        return this.findLentLoanInfo(uid, billNos, LoanStatus.getLendingStatusList(), exBizOrderId);
    }

    /**
     * 查询借据注册
     *
     * @param uid           用户id
     * @param extBizOrderId 放款交易流水号
     * @return 借据注册
     */
    public LoanRegDO findLoanReg(String uid, String extBizOrderId) {
        final ILoanRegDao loanRegDao = daoFactory.getDao(ILoanRegDao.class);
        return loanRegDao.findByExtBizOrderId(uid, extBizOrderId);
    }

    /**
     * 查询借据
     *
     * @param uid           用户id
     * @param extBizOrderId 放款交易流水号
     * @return 借据注册
     */
    public LoanDO findLoanByUidAndExtBizOrderId(String uid, String extBizOrderId) {
        final ILoanDao loanDao = daoFactory.getDao(ILoanDao.class);
        return loanDao.findLoanByUidAndExtBizOrderId(uid, extBizOrderId);
    }

    /**
     * 查询借据注册(放款场景)
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 借据注册
     */
    public LoanRegDO findAddLoanReg(String uid, String billNo) {
        final ILoanRegDao loanRegDao = daoFactory.getDao(ILoanRegDao.class);
        return loanRegDao.findAddByBillNo(uid, billNo);
    }

    /**
     * 查询借据
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 借据
     */
    public LoanDO findLoan(String uid, String billNo) {
        final ILoanDao loanDao = daoFactory.getDao(ILoanDao.class);
        return loanDao.findLoan(uid, billNo);
    }

    /**
     * 查询借据
     *
     * @param uid        用户id
     * @param mainBillNo 订单号
     * @return 借据
     */
    public List<SubLoanDO> findSubLoanByMainBill(String uid, String mainBillNo) {
        final ISubLoanDao subLoanDao = daoFactory.getDao(ISubLoanDao.class);
        return subLoanDao.findLoanByMainBillNo(uid, mainBillNo);
    }

    /**
     * 查询借据
     *
     * @param uid 用户id
     * @param id  id
     * @return 借据
     */
    public LoanDO findLoan(String uid, Long id) {
        final ILoanDao loanDao = daoFactory.getDao(ILoanDao.class);
        return loanDao.findLoanById(uid, id);
    }

    /**
     * 查询借据
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 借据s
     */
    public List<LoanDO> findLoan(String uid, List<String> billNoList) {
        final ILoanDao loanDao = daoFactory.getDao(ILoanDao.class);
        return loanDao.findLoanList(uid, billNoList);
    }

    /**
     * 子查询借据
     *
     * @param uid        用户id
     * @param subBillNos 子订单号
     * @return 借据
     */
    public List<SubLoanDO> findSubLoanList(String uid, List<String> subBillNos) {
        ISubLoanDao dao = daoFactory.getDao(ISubLoanDao.class);
        return dao.findLoanBySubBillNos(uid, subBillNos);
    }

    /**
     * 查询借据注册(放款场景)
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 借据注册
     */
    public List<LoanRegDO> findLoanReg(String uid, List<String> billNoList, List<String> exBizOrderIdList) {
        final ILoanRegDao loanRegDao = daoFactory.getDao(ILoanRegDao.class);
        return loanRegDao.findAll(uid, billNoList, exBizOrderIdList);
    }

    /**
     * 查询借据注册(放款场景)
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 借据注册
     */
    public List<LoanDefDO> findLoanDef(String uid, List<String> billNoList, List<String> loanRegIdList) {
        final ILoanDefDao loanDefDao = daoFactory.getDao(ILoanDefDao.class);
        return loanDefDao.findAll(uid, billNoList, loanRegIdList);
    }

    /**
     * 查询借据注册(放款场景)
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 借据注册
     */
    public List<LoanTagDO> findLoanTag(String uid, List<String> billNoList) {
        final ILoanTagDao loanTagDao = daoFactory.getDao(ILoanTagDao.class);
        return loanTagDao.findAll(uid, billNoList);
    }

    /**
     * 获取标签
     *
     * @param uid      用户id
     * @param billNo   订单号
     * @param tagTypes 标签类型
     * @return 标签
     */
    public LoanTagDO findLoanTag(String uid, String billNo, List<TagType> tagTypes) {
        final ILoanTagDao loanTagDao = daoFactory.getDao(ILoanTagDao.class);
        return loanTagDao.findLoanTag(uid, billNo, tagTypes);
    }

    /**
     * 查询借据注册(放款场景)
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 借据注册
     */
    public List<LoanExtDO> findLoanExt(String uid, List<String> billNoList) {
        final ILoanExtDao loanExtDao = daoFactory.getDao(ILoanExtDao.class);
        return loanExtDao.findAll(uid, billNoList);
    }

    public LoanExtDO findLoanExt(String uid, String billNo) {
        final ILoanExtDao loanExtDao = daoFactory.getDao(ILoanExtDao.class);
        return loanExtDao.findLoanExt(uid, billNo);
    }

    /**
     * 查询订单交易记录
     *
     * @param uid               用户id
     * @param origExtBizOrderId 外部交易流水号
     * @return 订单交易记录
     */
    public List<OrderDO> findOrderListByOrigOrderId(String uid, String origExtBizOrderId) {
        final IOrderDao orderDao = daoFactory.getDao(IOrderDao.class);
        return orderDao.findOrderListByOrigOrderId(uid, origExtBizOrderId);
    }

    /**
     * 查询订单交易记录
     *
     * @param uid            用户id
     * @param extBizOrderIds 外部交易流水号
     * @return 订单交易记录
     */
    public List<OrderDO> findOrderListByExtBizOrderIds(String uid, List<String> extBizOrderIds) {
        final IOrderDao orderDao = daoFactory.getDao(IOrderDao.class);
        return orderDao.findOrderListByIncomeSerials(uid, extBizOrderIds);
    }

    /**
     * 查询订单交易记录
     *
     * @param uid     用户id
     * @param orderId 交易编号
     * @return 订单交易记录
     */
    public OrderDO findOrder(String uid, String orderId) {
        final IOrderDao orderDao = daoFactory.getDao(IOrderDao.class);
        return orderDao.findOrder(uid, orderId);
    }

    /**
     * 查询订单交易记录
     *
     * @param uid               用户id
     * @param origExtBizOrderId 外部交易流水号
     * @return 订单交易记录
     */
    public Map<String, OrderDO> findOrderMapByOrigOrderId(String uid, String origExtBizOrderId) {
        return findOrderListByOrigOrderId(uid, origExtBizOrderId).stream().collect(Collectors.toMap(OrderDO::getBillNo, v -> v));
    }

    /**
     * 查询订单交易记录
     *
     * @param uid               用户id
     * @param origExtBizOrderId 外部交易流水号
     * @return 订单交易记录
     */
    public List<OrderDO> findOrderListByOrderId(String uid, String origExtBizOrderId, List<String> orderId) {
        final IOrderDao orderDao = daoFactory.getDao(IOrderDao.class);
        return orderDao.findOrderListByOrderId(uid, origExtBizOrderId, orderId);
    }

    /**
     * 查询订单交易记录
     *
     * @param uid        用户id
     * @param billNoList 订单号
     * @return 订单交易记录
     */
    public List<OrderDO> findOrderByBillNo(String uid, List<String> billNoList) {
        final IOrderDao orderDao = daoFactory.getDao(IOrderDao.class);
        return orderDao.findOrderListByBillNo(uid, billNoList);
    }

    /**
     * 查询借据标签
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 借据标签
     */
    public LoanTagBo loadLoanTagBo(String uid, String billNo) {
        LoanTagDO loanTag = findLoanTag(uid, billNo);
        return LoanQueryMapper.INSTANCE.convertLoanTagBo(loanTag);
    }

    /**
     * 查询借据标签
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @param billNoList 订单号
     * @return 借据标签
     */
    public Map<String, LoanTagBo> loadLoanTagBoMap(String uid, List<String> billNoList) {
        List<LoanTagDO> loanTagDOS = findLoanTag(uid, billNoList);
        if (CollectionUtils.isEmpty(loanTagDOS)) {
            return Maps.newHashMap();
        }
        return LoanQueryMapper.INSTANCE.convertLoanTagBo(loanTagDOS).stream()
                .collect(Collectors.toMap(LoanTagBo::getBillNo, Function.identity()));
    }

    /**
     * 查询借据标签
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 借据标签
     */
    public LoanTagDO findLoanTag(String uid, String billNo) {
        final ILoanTagDao loanTagDao = daoFactory.getDao(ILoanTagDao.class);
        return loanTagDao.findLoanTag(uid, billNo);
    }

    /**
     * 构建借据查询返回对象
     *
     * @param loanDOList 借据
     * @param uid        用户id
     * @return 借据查询返回对象
     */
    private LoanQueryDTO convertLoanQueryDTO(List<LoanDO> loanDOList, String uid) {
        if (CollectionUtils.isNotEmpty(loanDOList)) {
            final List<String> billNoList = loanDOList.stream().map(LoanDO::getBillNo).distinct().collect(Collectors.toList());
            final List<LoanTagDO> loanTagDOList = this.findLoanTag(uid, billNoList);
            final List<TermDO> termDOList = termQueryService.findTerm(uid, billNoList);
            ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termDOList), String.format("用户:%s, 借据分期不能为空", uid));
            final List<TermExtDO> termExtDOList = termQueryService.findTermExt(uid, billNoList);
            final List<TermTagDO> termTagDOList = termQueryService.findTermTag(uid, billNoList);
            Map<String, List<SubLoanDO>> subLoanMap = Maps.newHashMap();
            Map<String, List<SubTermDO>> subTermMap = Maps.newHashMap();
            // 联合贷
            List<String> jointBillNos = loanDOList.stream().filter(loanDO -> Indicator.isTrue(loanDO.getIsJointLoan())).map(LoanDO::getBillNo).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(jointBillNos)) {
                List<SubLoanDO> clsSubLoanDOS = findSubLoanDOS(uid, jointBillNos);
                subLoanMap = clsSubLoanDOS.stream().collect(Collectors.groupingBy(SubLoanDO::getMainBillNo));
                List<SubTermDO> subTermDOList = termQueryService.findSubTermByMainBills(uid, jointBillNos);
                subTermMap = subTermDOList.stream().collect(Collectors.groupingBy(SubTermDO::getMainBillNo));
            }
            return this.buildLoanQueryDTO(loanDOList, loanTagDOList, termDOList, termExtDOList, termTagDOList, subLoanMap, subTermMap);
        }
        return null;
    }

    /**
     * 查询子借据
     *
     * @param uid         用户id
     * @param mainBillNos 主借据编号
     * @return 子借据
     */
    public List<SubLoanDO> findSubLoanDOS(String uid, List<String> mainBillNos) {
        ISubLoanDao subLoanDao = daoFactory.getDao(ISubLoanDao.class);
        return subLoanDao.findLoanByMainBillNos(uid, mainBillNos);
    }

    /**
     * 获取子借据
     *
     * @param uid         用户id
     * @param mainBillNos 主借据编号
     * @return 子借据
     */
    public List<SubLoanBO> findSubLoanBOS(String uid, List<String> mainBillNos) {
        List<SubLoanDO> subLoanDOS = findSubLoanDOS(uid, mainBillNos);
        return LoanQueryMapper.INSTANCE.convertSubLoanList(subLoanDOS);
    }

    /**
     * 获取子借据
     *
     * @param uid        用户id
     * @param subBillNos 子借据编号
     * @return 子借据
     */
    public List<SubLoanDO> findLoanBySubBillNos(String uid, List<String> subBillNos) {
        ISubLoanDao subLoanDao = daoFactory.getDao(ISubLoanDao.class);
        return subLoanDao.findLoanBySubBillNos(uid, subBillNos);
    }

    /**
     * 获取子借据
     *
     * @param uid        用户id
     * @param subBillNos 子借据编号
     * @return 子借据
     */
    public Map<String, SubLoanDO> findLoanBySubBillNosMap(String uid, List<String> subBillNos) {
        ISubLoanDao subLoanDao = daoFactory.getDao(ISubLoanDao.class);
        return subLoanDao.findLoanBySubBillNos(uid, subBillNos).stream().collect(Collectors.toMap(SubLoanDO::getSubBillNo, Function.identity()));
    }
    /**
     * 获取子借据
     *
     * @param uid         用户id
     * @param mainBillNos 主借据编号
     * @return 子借据
     */
    public Map<String, List<SubLoanBO>> findSubLoanGroupByMainBills(String uid, List<String> mainBillNos) {
        List<SubLoanBO> clsSubLoanDOS = findSubLoanBOS(uid, mainBillNos);
        return clsSubLoanDOS.stream().collect(Collectors.groupingBy(SubLoanBO::getMainBillNo));
    }

    /**
     * 构建借据查询返回对象
     * loanRegDOList 保存排序,不转换map
     * 其他对象都转换成key是订单号的map
     *
     * @param loanDOList    借据
     * @param loanTagDOList 借据标签
     * @param termDOList    借据分期
     * @param termExtDOList 借据分期扩展
     * @param termTagDOList 借据标签
     * @param subLoanMap    子借据
     * @param subTermMap    子借据分期
     * @return 借据查询返回对象
     */
    private LoanQueryDTO buildLoanQueryDTO(List<LoanDO> loanDOList,  List<LoanTagDO> loanTagDOList, List<TermDO> termDOList, List<TermExtDO> termExtDOList, List<TermTagDO> termTagDOList, Map<String, List<SubLoanDO>> subLoanMap, Map<String, List<SubTermDO>> subTermMap) {
        return new LoanQueryDTO()
                .setLoanTagMap(Optional.ofNullable(loanTagDOList).map(list -> ClsCollectionUtil.toMap(list, LoanTagDO::getBillNo)).orElse(Maps.newHashMap()))
                .setLoanMap(ClsCollectionUtil.toMap(loanDOList, LoanDO::getBillNo))
                .setTermListMap(termDOList.stream().collect(Collectors.groupingBy(TermDO::getBillNo)))
                .setTermExtListMap(CollectionUtils.isNotEmpty(termExtDOList) ? termExtDOList.stream().collect(Collectors.groupingBy(TermExtDO::getBillNo)) : Maps.newHashMap())
                .setTermTagListMap(CollectionUtils.isNotEmpty(termTagDOList) ? termTagDOList.stream().collect(Collectors.groupingBy(TermTagDO::getBillNo)) : Maps.newHashMap())
                .setSubLoanMap(subLoanMap)
                .setSubTermMap(subTermMap)
                ;
    }


    /**
     * 放款借据查询
     *
     * @param req 请求对象
     * @return 借据
     */
    public PaginationResp<LoanItem> lendLoanQuery(LendLoanQueryReq req) {
        PaginationResp<LoanDO> loanDOPage = daoFactory.getDao(ILoanDao.class).findAllByPage(req.getUid(), req.getCurrentPage(), req.getPageSize());
        if (loanDOPage == null || CollectionUtils.isEmpty(loanDOPage.getData())) {
            return new PaginationResp<>(req.getCurrentPage(), req.getPageSize(), 0L, 0, null);
        }
        PaginationResp<LoanItem> resp = LoanQueryMapper.INSTANCE.convertLoanItemPage(loanDOPage);

        if (BooleanUtils.isNotTrue(req.getIncludeTermInfo())) {
            return resp;
        }
        List<LoanItem> loanItems = resp.getData();
        List<TermDO> termDOList = termQueryService.findTerm(req.getUid(), loanItems.stream().map(LoanItem::getBillNo).distinct().collect(Collectors.toList()));
        Map<String, List<TermDO>> termDoByBillNoMap = termDOList.stream().collect(Collectors.groupingBy(TermDO::getBillNo));
        loanItems.forEach(item -> {
            item.setTermList(LoanQueryMapper.INSTANCE.convertTermItems(termDoByBillNoMap.get(item.getBillNo())));
        });
        return resp;
    }

}
