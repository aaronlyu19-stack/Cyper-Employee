package cn.caijiajia.loancore.component.service;

import cn.caijiajia.loancore.common.req.TnqLoanQueryReq;
import cn.caijiajia.loancore.common.req.TnqLoanTermInfo;
import cn.caijiajia.loancore.common.resp.*;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanRegStatus;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.mapper.TermMapper;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.dto.LoanInfoQueryResult;
import cn.caijiajia.loancore.repository.dto.LoanQueryDTO;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <pre>
 * 订单查询相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/18
 */
@Service
public class TnqQueryService {

    @Autowired
    private LoanQueryService loanQueryService;

    /**
     * 放款成功订单查询
     *
     * @param req 查询参数
     * @return 订单查询结果
     */
    public TnqLoanQueryResp tnqLentLoanQuery(TnqLoanQueryReq req) {
        List<LoanStatus> loanStatusList = Optional.ofNullable(req.getLoanStatusList())
                .filter(CollectionUtils::isNotEmpty)
                .map(list -> list.stream()
                        .map(LoanStatus::valueOf)
                        .distinct()
                        .collect(Collectors.toList()))
                .orElse(null);

        Map<String, TnqLoanTermInfo> loanMap = Optional
                .ofNullable(req.getLoanTermInfoList())
                .filter(CollectionUtils::isNotEmpty)
                .map(list -> list.stream()
                        .collect(Collectors.toMap(TnqLoanTermInfo::getBillNo, Function.identity())))
                .orElse(Collections.emptyMap());

        // 查询放款成功借据
        List<LoanItem> loanItems = getLoanItems(
                req.getUid(),
                new ArrayList<>(loanMap.keySet()),
                loanStatusList
        );
        TnqLoanQueryResp tnqLoanQueryResp = new TnqLoanQueryResp()
                .setLoanCount(loanItems.size())
                .setLoanList(loanItems);

        // 过滤分期
        tnqLoanQueryResp.getLoanList().forEach(it ->
                Optional.ofNullable(loanMap.get(it.getBillNo()))
                        .map(TnqLoanTermInfo::getTermNoList)
                        .ifPresent(termNoList -> {
                            List<TermItem> termItems = it.getTermList()
                                    .stream()
                                    .filter(term -> CollectionUtils.isEmpty(termNoList) || termNoList.contains(term.getTermNo()))
                                    .collect(Collectors.toList());
                            it.setTermList(termItems);
                }));
        return BaseResp.newSuccessResp(tnqLoanQueryResp);
    }

    /**
     * 获取订单列表
     *
     * @param uid 用户UID
     * @param billNoList 订单号
     * @param loanStatusList 订单状态
     * @return 订单列表
     */
    public List<LoanItem> getLoanItems(String uid,
                                       List<String> billNoList,
                                       List<LoanStatus> loanStatusList){
        // 查询放款成功订单
        final LoanQueryDTO lentLoanInfo = loanQueryService.findLentLoanInfo(
                uid,
                billNoList,
                loanStatusList,
                null
        );

        LoanInfoQueryResult loanInfoQueryResult = new LoanInfoQueryResult()
                .setTotalCount(Optional.ofNullable(lentLoanInfo)
                        .map(LoanQueryDTO::getLoanMap)
                        .map(Map::size)
                        .orElse(0))
                .setLoanQueryDTO(lentLoanInfo);
        return convertLoanItems(loanInfoQueryResult);
    }

    /**
     * 获取用户注销流程贷款摘要查询
     * 注销流程判断：有在贷订单或有返现金额订单不可注销
     *
     * @param uid 用户UID
     * @return 用户注销流程贷款摘要查询结果
     */
    public UserCancellationCheckResp loanSummaryForCancellation(String uid){
        UserCancellationCheckResp resp = new UserCancellationCheckResp();
        List<LoanItem> loanItems = this.getLoanItems(uid, null, null);
        // 在贷订单
        resp.setActiveLoanDetails(getActiveLoans(loanItems));
        // 返现订单
        resp.setRebateOrders(getRebateLoans(loanItems));
        // 是否可注销
        resp.setCancelable(canUserCancel(resp));
        return BaseResp.newSuccessResp(resp);
    }

    /**
     * 判断用户注销流程是否可注销
     *
     * @param resp 用户注销流程贷款摘要查询结果
     * @return 是否可注销
     */
    private boolean canUserCancel(UserCancellationCheckResp resp) {
        return CollectionUtils.isEmpty(resp.getActiveLoanDetails()) && CollectionUtils.isEmpty(resp.getRebateOrders());
    }

    /**
     * 获取用户在贷订单明细
     *
     * @param loanItems 订单列表
     * @return 用户在贷订单明细
     */
    private List<UserCancellationCheckResp.ActiveLoanDetail> getActiveLoans(List<LoanItem> loanItems) {
        // 在贷订单
        List<LoanItem> activeLoanItems = loanItems
                .stream()
                .filter(loanItem -> Indicator.Y.name().equals(loanItem.getIsLending()))
                .collect(Collectors.toList());
        return LoanQueryMapper.INSTANCE.convertActiveLoanDetails(activeLoanItems);
    }

    /**
     * 获取用户返现订单明细
     *
     * @param loanItems 订单列表
     * @return 用户返现订单明细
     */
    private List<UserCancellationCheckResp.RebateOrder> getRebateLoans(List<LoanItem> loanItems) {
        List<LoanItem> rebateLoanItems = loanItems
                .stream()
                .filter(loanItem -> loanItem.getRepayRefundableAmt() > 0 || loanItem.getRebateRefundableAmt() > 0)
                .collect(Collectors.toList());
        return LoanQueryMapper.INSTANCE.convertRebateOrders(rebateLoanItems);
    }

    /**
     * convertLoanItems
     *
     * @param loanInfoQueryResult loanInfoQueryResult
     * @return List<LoanItem>
     */
    private List<LoanItem> convertLoanItems(LoanInfoQueryResult loanInfoQueryResult) {
        final LoanQueryDTO loanQueryDTO = loanInfoQueryResult.getLoanQueryDTO();
        List<LoanItem> loanItemList = Lists.newArrayList();
        if (loanQueryDTO != null && MapUtils.isNotEmpty(loanQueryDTO.getLoanMap())) {
            // 借据
            Map<String, LoanDO> loanMap = loanQueryDTO.getLoanMap();
            Map<String, LoanTagDO> loanTagMap = loanQueryDTO.getLoanTagMap();
            // 分期
            Map<String, List<TermDO>> termMap = loanQueryDTO.getTermListMap();
            Map<String, List<TermExtDO>> termExtMap = loanQueryDTO.getTermExtListMap();
            Map<String, List<TermTagDO>> termTagMap = loanQueryDTO.getTermTagListMap();
            Map<String, List<SubLoanDO>> subLoanMap = loanQueryDTO.getSubLoanMap();
            Map<String, List<SubTermDO>> subTermMap = loanQueryDTO.getSubTermMap();

            // 转换订单
            loanItemList = loanMap.values()
                    .stream().map(loanDO -> {
                        final String billNo = loanDO.getBillNo();
                        return this.convertSuccessfulLoan(
                                billNo,
                                loanTagMap.get(billNo),
                                loanDO,
                                termMap.get(billNo),
                                termExtMap.get(billNo),
                                termTagMap.get(billNo),
                                subLoanMap.get(billNo),
                                subTermMap.get(billNo)
                        );
                    }).collect(Collectors.toList());
        }
        return loanItemList;
    }

    /**
     * 放款成功订单转换
     *
     * @param billNo        订单号
     * @param loanTagDO     借据标签
     * @param loanDO        借据
     * @param termDOList    分期列表
     * @param termExtDOList 分期扩展列表
     * @param termTagDOList 分期标签列表
     * @param subLoanDOS
     * @param subTermDOS
     * @return 订单响应对象
     */
    private LoanItem convertSuccessfulLoan(String billNo,
                                           LoanTagDO loanTagDO,
                                           LoanDO loanDO,
                                           List<TermDO> termDOList,
                                           List<TermExtDO> termExtDOList,
                                           List<TermTagDO> termTagDOList,
                                           List<SubLoanDO> subLoanDOS,
                                           List<SubTermDO> subTermDOS) {
        ExceptionUtils.checkArgument(loanDO != null, String.format("订单号:%s, 借据不能为空", billNo));
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termDOList), String.format("订单号:%s, 分期不能为空", billNo));
        LoanItem loanItem = LoanQueryMapper.INSTANCE.convertLoanItem(loanDO, loanTagDO);
        // 是否在贷
        loanItem.setIsLending(this.isLending(loanDO, loanTagDO));
        List<TermItem> termItemList = this.convertTerm(termDOList, termExtDOList, termTagDOList);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(termItemList), String.format("订单号:%s, 转换后分期不能为空", billNo));
        // 设置订单金额
        this.setLoanAmount(loanItem, termItemList);
        // 设置相关可退金额
        this.setRefundableAmt(loanItem);
        loanItem.setTermList(termItemList);
        if (CollectionUtils.isNotEmpty(subLoanDOS)) {
            List<SubLoanItem> subLoanItems = subLoanDOS.stream().map(subLoanDO -> {
                List<SubTermDO> subTermDOList = subTermDOS.stream().filter(subTermDO -> subTermDO.getSubBillNo()
                        .equals(subLoanDO.getSubBillNo())).collect(Collectors.toList());
                List<SubTermItem> subTermItems = TermMapper.INSTANCE.convertSubTermItemList(subTermDOList);
                return SubLoanItem.builder()
                        .subBillNo(subLoanDO.getSubBillNo())
                        .loanPrin(subLoanDO.getLoanPrin())
                        .subAssetId(subLoanDO.getAssetId())
                        .contributionRatio(subLoanDO.getContributionRatio())
                        .backUp(Indicator.valueFrom(subLoanDO.getBackUp()))
                        .loanType(subLoanDO.getLoanType())
                        .subTermList(subTermItems).build();

            }).collect(Collectors.toList());
            loanItem.setSubLoanList(subLoanItems);
        }
        return loanItem;
    }

    /**
     * 分期转换
     *
     * @param termDOList    分期列表
     * @param termExtDOList 分期扩展列表
     * @param termTagDOList 分期标签列表
     * @return 分期列表
     */
    private List<TermItem> convertTerm(List<TermDO> termDOList, List<TermExtDO> termExtDOList, List<TermTagDO> termTagDOList) {
        List<TermItem> termItemList = Lists.newArrayList();
        final Map<String, TermExtDO> termExtMap = ClsCollectionUtil.toMap(termExtDOList, TermExtDO::getTermId);
        final Map<String, TermTagDO> termTagMap = ClsCollectionUtil.toMap(termTagDOList, TermTagDO::getTermId);
        for (TermDO termDO : termDOList) {
            final TermExtDO termExtDO = termExtMap.get(termDO.getTermId());
            final TermTagDO termTagDO = termTagMap.get(termDO.getTermId());
            TermItem termItem = LoanQueryMapper.INSTANCE.convertTermItem(termDO, termExtDO, termTagDO);
            termItemList.add(termItem);
        }
        return termItemList;
    }

    /**
     * 返回订单是否在贷标识
     * 非在贷场景
     * 1. 出让\退货\退汇\结清
     *
     * @return
     */
    public String isLending(LoanDO loanDO, LoanTagDO loanTagDO) {
        if (loanDO != null) {
            final LoanStatus loanStatus = loanDO.getLoanStatus();
            if (loanStatus.isEnd()) {
                return Indicator.N.name();
            }
        }
        return Indicator.Y.name();
    }


    /**
     * 设置订单金额相关字段
     *
     * @param loanItem
     * @param termItemList
     */
    private void setLoanAmount(LoanItem loanItem, List<TermItem> termItemList) {
        for (TermItem termItem : termItemList) {
            loanItem.setScheduledAmount(IntegerUtil.sum(loanItem.getScheduledAmount(), termItem.getScheduledAmount()));
            loanItem.setScheduledPrincipal(IntegerUtil.sum(loanItem.getScheduledPrincipal(), termItem.getScheduledPrincipal()));
            loanItem.setScheduledInterest(IntegerUtil.sum(loanItem.getScheduledInterest(), termItem.getScheduledInterest()));
            loanItem.setScheduledGuaranteeFee(IntegerUtil.sum(loanItem.getScheduledGuaranteeFee(), termItem.getScheduledGuaranteeFee()));
            loanItem.setScheduledPen(IntegerUtil.sum(loanItem.getScheduledPen(), termItem.getScheduledPen()));
            loanItem.setScheduledLateFee(IntegerUtil.sum(loanItem.getScheduledLateFee(), termItem.getScheduledLateFee()));
            loanItem.setScheduledPreFee(IntegerUtil.sum(loanItem.getScheduledPreFee(), termItem.getScheduledPreFee()));
            loanItem.setScheduledCompFee(IntegerUtil.sum(loanItem.getScheduledCompFee(), termItem.getScheduledCompFee()));
            loanItem.setAdjustAmount(IntegerUtil.sum(loanItem.getAdjustAmount(), termItem.getAdjustAmount()));
            loanItem.setAdjustPrincipal(IntegerUtil.sum(loanItem.getAdjustPrincipal(), termItem.getAdjustPrincipal()));
            loanItem.setAdjustInterest(IntegerUtil.sum(loanItem.getAdjustInterest(), termItem.getAdjustInterest()));
            loanItem.setAdjustGuaranteeFee(IntegerUtil.sum(loanItem.getAdjustGuaranteeFee(), termItem.getAdjustGuaranteeFee()));
            loanItem.setAdjustPen(IntegerUtil.sum(loanItem.getAdjustPen(), termItem.getAdjustPen()));
            loanItem.setAdjustLateFee(IntegerUtil.sum(loanItem.getAdjustLateFee(), termItem.getAdjustLateFee()));
            loanItem.setAdjustPreFee(IntegerUtil.sum(loanItem.getAdjustPreFee(), termItem.getAdjustPreFee()));
            loanItem.setAdjustCompFee(IntegerUtil.sum(loanItem.getAdjustCompFee(), termItem.getAdjustCompFee()));
            loanItem.setCouponAmount(IntegerUtil.sum(loanItem.getCouponAmount(), termItem.getCouponAmount()));
            loanItem.setCouponPrincipal(IntegerUtil.sum(loanItem.getCouponPrincipal(), termItem.getCouponPrincipal()));
            loanItem.setCouponInterest(IntegerUtil.sum(loanItem.getCouponInterest(), termItem.getCouponInterest()));
            loanItem.setCouponGuaranteeFee(IntegerUtil.sum(loanItem.getCouponGuaranteeFee(), termItem.getCouponGuaranteeFee()));
            loanItem.setPaidAmount(IntegerUtil.sum(loanItem.getPaidAmount(), termItem.getPaidAmount()));
            loanItem.setPaidPrincipal(IntegerUtil.sum(loanItem.getPaidPrincipal(), termItem.getPaidPrincipal()));
            loanItem.setPaidInterest(IntegerUtil.sum(loanItem.getPaidInterest(), termItem.getPaidInterest()));
            loanItem.setPaidGuaranteeFee(IntegerUtil.sum(loanItem.getPaidGuaranteeFee(), termItem.getPaidGuaranteeFee()));
            loanItem.setPaidPen(IntegerUtil.sum(loanItem.getPaidPen(), termItem.getPaidPen()));
            loanItem.setPaidLateFee(IntegerUtil.sum(loanItem.getPaidLateFee(), termItem.getPaidLateFee()));
            loanItem.setPaidPreFee(IntegerUtil.sum(loanItem.getPaidPreFee(), termItem.getPaidPreFee()));
            loanItem.setPaidCompFee(IntegerUtil.sum(loanItem.getPaidCompFee(), termItem.getPaidCompFee()));
            loanItem.setUnpaidAmount(IntegerUtil.sum(loanItem.getUnpaidAmount(), termItem.getUnpaidAmount()));
            loanItem.setUnpaidPrincipal(IntegerUtil.sum(loanItem.getUnpaidPrincipal(), termItem.getUnpaidPrincipal()));
            loanItem.setUnpaidInterest(IntegerUtil.sum(loanItem.getUnpaidInterest(), termItem.getUnpaidInterest()));
            loanItem.setUnpaidGuaranteeFee(IntegerUtil.sum(loanItem.getUnpaidGuaranteeFee(), termItem.getUnpaidGuaranteeFee()));
            loanItem.setUnpaidPen(IntegerUtil.sum(loanItem.getUnpaidPen(), termItem.getUnpaidPen()));
            loanItem.setUnpaidLateFee(IntegerUtil.sum(loanItem.getUnpaidLateFee(), termItem.getUnpaidLateFee()));
            loanItem.setUnpaidPreFee(IntegerUtil.sum(loanItem.getUnpaidPreFee(), termItem.getUnpaidPreFee()));
            loanItem.setUnpaidCompFee(IntegerUtil.sum(loanItem.getUnpaidCompFee(), termItem.getUnpaidCompFee()));
            loanItem.setRebateAmount(IntegerUtil.sum(loanItem.getRebateAmount(), termItem.getRebateAmount()));
            loanItem.setRebatePrincipal(IntegerUtil.sum(loanItem.getRebatePrincipal(), termItem.getRebatePrincipal()));
            loanItem.setRebateInterest(IntegerUtil.sum(loanItem.getRebateInterest(), termItem.getRebateInterest()));
            loanItem.setRebateGuaranteeFee(IntegerUtil.sum(loanItem.getRebateGuaranteeFee(), termItem.getRebateGuaranteeFee()));
            loanItem.setRebatePreFee(IntegerUtil.sum(loanItem.getRebatePreFee(), termItem.getRebatePreFee()));
            loanItem.setRebatedAmount(IntegerUtil.sum(loanItem.getRebatedAmount(), termItem.getRebatedAmount()));
            loanItem.setRebatedPrincipal(IntegerUtil.sum(loanItem.getRebatedPrincipal(), termItem.getRebatedPrincipal()));
            loanItem.setRebatedInterest(IntegerUtil.sum(loanItem.getRebatedInterest(), termItem.getRebatedInterest()));
            loanItem.setRebatedGuaranteeFee(IntegerUtil.sum(loanItem.getRebatedGuaranteeFee(), termItem.getRebatedGuaranteeFee()));
            loanItem.setRebatedPreFee(IntegerUtil.sum(loanItem.getRebatedPreFee(), termItem.getRebatedPreFee()));
        }
    }

    /**
     * 设置相关可退金额
     * 总可退金额 = 已还利息+已还担保费+已还提前结清手续费+已还违约金+已还罚息-客户还款已退金额（补偿退款金额）-还款返现已退金额-优惠返现已退金额
     * 还款返现可退金额 = Min(还款返现应退金额 - 还款返现已退金额,总可退金额)
     * 优惠返现可退金额 = Min(优惠返现应退金额 - 优惠返现已退金额,总可退金额)
     *
     * @param loanItem 借据实体
     */
    private void setRefundableAmt(LoanItem loanItem) {
        final int loanPaidSum = IntegerUtil.sum(loanItem.getPaidInterest(), loanItem.getPaidGuaranteeFee(), loanItem.getPaidPreFee(), loanItem.getPaidLateFee(), loanItem.getPaidPen());
        final int loanRefundSum = IntegerUtil.sum(loanItem.getTotCompensateRefund(), loanItem.getRebatedAmount(), loanItem.getTotRefundAmt());
        // 总可退金额
        int totalRefundableAmt = IntegerUtil.minus(loanPaidSum, loanRefundSum);
        // 还款返现可退金额
        int repayRefundableAmt = IntegerUtil.min(totalRefundableAmt, IntegerUtil.minus(loanItem.getSchRefundAmt(), loanItem.getTotRefundAmt()));
        // 优惠返现可退金额
        int rebateRefundableAmt = IntegerUtil.min(totalRefundableAmt, IntegerUtil.minus(loanItem.getRebateAmount(), loanItem.getRebatedAmount()));
        loanItem.setTotalRefundableAmt(totalRefundableAmt);
        loanItem.setRepayRefundableAmt(repayRefundableAmt);
        loanItem.setRebateRefundableAmt(rebateRefundableAmt);
        if (loanItem.getTotRefundAmt() != null && loanItem.getTotRefundAmt() > 0) {
            loanItem.setRefund(true);
        } else {
            loanItem.setRefund(false);
        }
    }

    /**
     * 构建放款失败或放款中订单
     *
     * @param billNo
     * @param loanRegDO
     * @param loanDefDO
     * @return
     */
    private LoanItem convertUnSuccessfulLoan(String billNo, LoanRegDO loanRegDO, LoanDefDO loanDefDO) {
        LoanItem loanItem = new LoanItem();
        loanItem.setUid(loanRegDO.getUid());
        loanItem.setBillNo(billNo);
        loanItem.setExBizOrderId(loanRegDO.getExBizOrderId());
        loanItem.setProductCd(loanRegDO.getProductCd());
        loanItem.setBank(loanRegDO.getBank());
        loanItem.setAssetId(loanRegDO.getAssetId());
        loanItem.setBusinessType(loanRegDO.getBusinessType());
        loanItem.setBankCardId(loanRegDO.getBankCardId());
        loanItem.setLoanTerm(loanDefDO.getLoanTerm());
        loanItem.setLoanPrin(loanRegDO.getLoanPrin());
        loanItem.setRepayMethod(loanRegDO.getRepayMethod());
        loanItem.setApplyTime(DateUtil.toDate(loanRegDO.getCreatedAt()));
        loanItem.setLoanStatus(loanRegDO.getLoanRegStatus().name());
        loanItem.setRiskIntRate(loanDefDO.getRiskIntRate());
        loanItem.setInterestRate(loanDefDO.getIntRate());
        loanItem.setPenRate(loanDefDO.getPenRate());
        loanItem.setChannel(loanRegDO.getChannel());
        if (LoanRegStatus.P.equals(loanRegDO.getLoanRegStatus())) {
            loanItem.setIsLending(Indicator.Y.name());
        } else {
            loanItem.setIsLending(Indicator.N.name());
        }
        return loanItem;
    }
}
