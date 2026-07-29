package cn.sunline.cls.own.service.tfm.repayPlans.v2;

import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import cn.sunline.cls.base.facility.context.RepayClsLoanInfo;
import cn.sunline.cls.base.facility.context.RepayInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.StmtInquirer;
import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyResp;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayDetail;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.StringUtils;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 还款锁分期数据校验
 *
 * @author tanghaitao
 */
public class RepayApplyLoadCheckFilter extends AbstractProcessFilter<ClsRepayContext<RepayApplyReq, RepayApplyResp>> {
    private Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private StmtInquirer stmtInquirer;
    @Autowired
    private OrderManager orderManager;
    @Autowired
    private ClsTermArchContext clsTermArchContext;
    @Autowired
    private UnifiedParameterFacility unifiedParameterFacility;


    @Override
    public ExecuteStatus process(ClsRepayContext<RepayApplyReq, RepayApplyResp> context) {
        RepayApplyReq req = context.getReqInfo();
        try {
            // 加载订单产品
            Map<String, Product> productMap = loadOrderProduct(req);

            // 处理账期制兼容场景
            repayStmtCheck(req);

            // 加载账单信息
            List<ClsStmt> repayStmts = loadStmtInfo(req);

            // 构建还款信息
            List<RepayInfo> repayInfos = buildRepayInfos(req, repayStmts, productMap);
            if (CollectionUtils.isEmpty(repayInfos)) {
                RespCode.E_003.exception(String.format("流水号:%s,还款信息错误", req.getOrigExtBizOrderId()));
            }

            context.setRepayInfos(repayInfos);
            context.setRepayStmts(repayStmts);
        } catch (ProcessException e) {
            log.warn("RepayApplyLoadCheckFilter occur ProcessException", e);
            context.getRespInfo().setRespCode(e.getErrorCode());
            context.getRespInfo().setRespDesc(e.getMessage());
            context.getRespInfo().setSuccessInd(SuccessType.N.name());
            context.getRespInfo().setOrigExtBizOrderId(req.getOrigExtBizOrderId());
            return ExecuteStatus.STOP;
        }

        return ExecuteStatus.CONTINUE;
    }

    /**
     * 加载订单产品
     * 暂不兼容只传账单场景
     *
     * @param req 还款请求
     * @return 产品列表
     */
    private Map<String, Product> loadOrderProduct(RepayApplyReq req) {
        List<RepayDetail> lockLoanList = req.getLockLoanList();
        if (CollectionUtils.isNotEmpty(lockLoanList)) {
            List<String> lockBillNos = lockLoanList.stream().map(RepayDetail::getBillNo).collect(Collectors.toList());
            List<ClsLoan> lockLoans = loanInquirer.findLoanByBillNos(lockBillNos);
            if (CollectionUtils.isNotEmpty(lockLoans)) {
                List<String> productCds = lockLoans.stream().map(ClsLoan::getProductCd).distinct().collect(Collectors.toList());
                Map<String, Product> productMap = productCds.stream()
                        .map(productCd -> unifiedParameterFacility.retrieveParameterObject(productCd, Product.class))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toMap(Product::getProductCd, product -> product));
                // 兼容按订单随借随还
                this.mergeOrderFreePay(lockLoanList, lockLoans, productMap, req.getOrigExtBizOrderId());
                return productMap;
            }
        }
        return Maps.newHashMap();
    }

    /**
     * 兼容按订单随借随还
     * 如果只传订单号未传分期明细，同时产品支持随借随还，加载订单下所有分期
     *  @param lockLoanList 还款锁单列表
     * @param lockLoans    还款锁单订单列表
     * @param productMap   产品列表
     * @param origExtBizOrderId
     */
    private void mergeOrderFreePay(List<RepayDetail> lockLoanList, List<ClsLoan> lockLoans, Map<String, Product> productMap, String origExtBizOrderId) {
        Map<String, ClsLoan> loanMaps = lockLoans.stream().collect(Collectors.toMap(ClsLoan::getBillNo, clsLoan -> clsLoan));
        for (RepayDetail repayDetail : lockLoanList) {
            String billNo = repayDetail.getBillNo();
            List<String> lockTermDetails = repayDetail.getLockTermDetails();
            if (StringUtils.isNotBlank(billNo) && CollectionUtils.isEmpty(lockTermDetails)) {
                ClsLoan clsLoan = loanMaps.get(billNo);
                if (this.supportFreeRepayProduct(clsLoan.getProductCd(), productMap)) {
                    List<ClsTerm> termByBillNo = loanInquirer.findTermByBillNo(billNo);
                    List<String> termIds = termByBillNo.stream().map(ClsTerm::getTermId).collect(Collectors.toList());
                    repayDetail.setLockTermDetails(termIds);
                } else {
                    RespCode.E_003.exception(String.format("流水号:%s,还款分期为空", origExtBizOrderId));
                }
            }
        }
    }

    /**
     * 检查当前产品是否支持随借随还
     *
     * @param productCd  产品码
     * @param productMap 所有产品集合
     * @return
     */
    private Boolean supportFreeRepayProduct(String productCd, Map<String, Product> productMap) {
        if (productMap.containsKey(productCd)) {
            Product product = productMap.get(productCd);
            if (SuccessType.Y.name().equals(product.getSupportAnyRepayInd())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 加载订单信息
     * 1. 入参有订单信息根据订单号查询
     * 2. 入参无订单信息但有账单信息根据账单对应分期查询
     * 3. 以上都无返回空
     * 加载分期信息
     * 1. 入参有订单信息根据分期号查询
     * 2. 入参无订单信息但有账单信息根据账单查询对应未结清分期
     * 3. 以上都无返回空
     * <p>
     * 构建还款信息
     *
     * @param req
     * @param repayStmts
     * @param productMap
     * @return
     */
    private List<RepayInfo> buildRepayInfos(RepayApplyReq req, List<ClsStmt> repayStmts, Map<String, Product> productMap) {
        List<RepayDetail> lockLoanList = req.getLockLoanList();
        List<String> lockStmts = req.getLockStmts();

        // 获取所有锁单分期列表
        List<ClsTerm> lockTerms = this.queryLockTerms(req.getUid(), req.getOrigExtBizOrderId(), lockStmts, lockLoanList, productMap);

        // 获取所有锁单订单列表
        List<ClsLoan> lockLoans = this.queryLockLoans(req.getOrigExtBizOrderId(), lockLoanList, lockTerms);

        List<RepayInfo> repayInfos = Lists.newArrayList();

        if (CollectionUtils.isNotEmpty(repayStmts)) {
            Map<String, List<ClsTerm>> lockTermsMap = lockTerms.stream().collect(Collectors.groupingBy(ClsTerm::getStmtNo));
            for (ClsStmt repayStmt : repayStmts) {
                RepayInfo repayInfo = new RepayInfo();
                repayInfo.setRepayClsStmt(repayStmt);
                List<ClsTerm> clsTerms = lockTermsMap.get(repayStmt.getStmtNo());
                repayInfo.setRepayClsLoanInfos(convertRepayClsLoanInfo(clsTerms, lockLoans));
                repayInfos.add(repayInfo);
            }
        } else {
            RepayInfo repayInfo = new RepayInfo();
            repayInfo.setRepayClsLoanInfos(convertRepayClsLoanInfo(lockTerms, lockLoans));
            repayInfos.add(repayInfo);
        }

        return repayInfos;
    }

    private List<RepayClsLoanInfo> convertRepayClsLoanInfo(List<ClsTerm> clsTerms, List<ClsLoan> lockLoans) {
        List<RepayClsLoanInfo> repayClsLoanInfos = Lists.newArrayList();
        Map<String, ClsLoan> clsLoanMap = lockLoans.stream().collect(Collectors.toMap(ClsLoan::getBillNo, clsLoan -> clsLoan));
        Map<String, List<ClsTerm>> lockTermsMap = clsTerms.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));
        for (Map.Entry<String, List<ClsTerm>> entry : lockTermsMap.entrySet()) {
            RepayClsLoanInfo repayClsLoanInfo = new RepayClsLoanInfo();
            repayClsLoanInfo.setRepayClsLoan(clsLoanMap.get(entry.getKey()));
            repayClsLoanInfo.setRepayClsTerms(entry.getValue());
            repayClsLoanInfos.add(repayClsLoanInfo);
        }
        return repayClsLoanInfos;
    }

    /**
     * 处理账期制兼容场景
     * 1.账期和分期匹配校验
     * 2.当还款方式为订单制但为账单制订单时
     *
     * @param req
     * @return
     */
    private void repayStmtCheck(RepayApplyReq req) {
        List<RepayDetail> lockLoanList = req.getLockLoanList();
        List<String> lockStmts = req.getLockStmts();

        List<String> termWithStmts = null;
        if (CollectionUtils.isNotEmpty(lockLoanList)) {
            List<String> repayBillNos = lockLoanList.stream().map(RepayDetail::getBillNo).distinct().collect(Collectors.toList());
            List<String> repayTermIds = lockLoanList.stream().map(RepayDetail::getLockTermDetails).flatMap(Collection::stream).distinct().collect(Collectors.toList());
            List<ClsTerm> repayClsTerms = loanInquirer.findTermByBillNoAndTermId(repayBillNos, repayTermIds);
            if (CollectionUtils.isEmpty(repayClsTerms) || repayClsTerms.size() != repayTermIds.size()) {
                RespCode.E_003.exception(String.format("流水号:%s,还款分期信息错误", req.getOrigExtBizOrderId()));
            }
            termWithStmts = repayClsTerms.stream().filter(clsTerm -> StringUtils.isNotBlank(clsTerm.getStmtNo())).map(ClsTerm::getStmtNo).distinct().collect(Collectors.toList());
            List<ClsTerm> termWithoutStmts = repayClsTerms.stream().filter(clsTerm -> StringUtils.isBlank(clsTerm.getStmtNo())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(termWithStmts) && CollectionUtils.isNotEmpty(termWithoutStmts)) {
                RespCode.E_003.exception(String.format("流水号:%s,不允许账单制订单制同时还款", req.getOrigExtBizOrderId()));
            }
        }

        // 兼容订单制场景传账单制订单时场景
        if (CollectionUtils.isNotEmpty(termWithStmts)) {
            if (CollectionUtils.isNotEmpty(lockStmts)) {
                boolean anyMatch = termWithStmts.stream().anyMatch(s -> !lockStmts.contains(s));
                if (anyMatch || termWithStmts.size() != lockStmts.size()) {
                    RespCode.E_003.exception(String.format("流水号:%s,还款分期和账期不匹配", req.getOrigExtBizOrderId()));
                }
            } else {
                req.setLockStmts(termWithStmts);
            }
        }
    }

    /**
     * 根据入参还款分期信息查询
     *
     * @param lockLoanList
     * @param productMap
     * @return
     */
    private List<ClsTerm> queryLockTerms(String uid, String origExtBizOrderId, List<String> lockStmts, List<RepayDetail> lockLoanList, Map<String, Product> productMap) {
        List<ClsTerm> lockTerms = Lists.newArrayList();
        List<String> lockTermIds = null;
        if (CollectionUtils.isNotEmpty(lockLoanList)) {
            List<String> lockBillNos = lockLoanList.stream().map(RepayDetail::getBillNo).collect(Collectors.toList());
            lockTermIds = lockLoanList.stream()
                    .map(RepayDetail::getLockTermDetails)
                    .flatMap(Collection::stream)
                    .collect(Collectors.toList());
            lockTerms = loanInquirer.findTermByBillNoAndTermId(lockBillNos, lockTermIds);
        }
        if (CollectionUtils.isNotEmpty(lockStmts) && CollectionUtils.isEmpty(lockTerms)) {
            lockTerms = loanInquirer.findUnSettleTermByUidAndStmtNo(uid, lockStmts);
        }
        this.checkLockTerms(origExtBizOrderId, lockStmts, lockTermIds, lockTerms, productMap);
        return lockTerms;
    }

    /**
     * 根据入参还款订单信息查询
     *
     * @param lockLoanList
     * @return
     */
    private List<ClsLoan> queryLockLoans(String origExtBizOrderId, List<RepayDetail> lockLoanList, List<ClsTerm> lockTerms) {
        List<String> lockBillNos = null;
        if (CollectionUtils.isNotEmpty(lockLoanList)) {
            lockBillNos = lockLoanList.stream().map(RepayDetail::getBillNo).collect(Collectors.toList());
        }
        if (CollectionUtils.isNotEmpty(lockTerms)) {
            lockBillNos = lockTerms.stream().map(ClsTerm::getBillNo).distinct().collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(lockBillNos)) {
            RespCode.E_003.exception(String.format("流水号:%s,锁订单信息错误", origExtBizOrderId));
        }
        List<ClsLoan> lockLoans = loanInquirer.findLoanByBillNos(lockBillNos);
        this.checkLockLoans(origExtBizOrderId, lockBillNos, lockLoans);
        return lockLoans;
    }

    /**
     * 检验还款订单
     * 1. 订单查询结果数量校验
     * 2. 订单归档校验
     * 3. 订单在途校验
     * 4. 订单状态校验
     *
     * @param origExtBizOrderId
     * @param lockBillNos
     * @param lockLoans
     */
    private void checkLockLoans(String origExtBizOrderId, List<String> lockBillNos, List<ClsLoan> lockLoans) {
        if (CollectionUtils.isEmpty(lockLoans) || lockLoans.size() != lockBillNos.size()) {
            RespCode.E_003.exception(String.format("流水号:%s,锁订单信息错误", origExtBizOrderId));
        }
        // 订单归档校验
        clsTermArchContext.checkLoanArch(lockLoans);
        // 在途校验
        List<String> stringList = orderManager.journeyOrder(lockBillNos);
        if (CollectionUtils.isNotEmpty(stringList)) {
            RespCode.E_003.exception(String.format("流水号:%s,存在在途订单:%s", origExtBizOrderId, stringList.toString()));
        }
        boolean anyLoanSettle = lockLoans.stream().anyMatch(clsLoan -> clsLoan.getLoanStatus().isEnd());
        if (anyLoanSettle) {
            RespCode.E_003.exception(String.format("流水号:%s,锁单信息存在已结清订单", origExtBizOrderId));
        }
        Map<String, ClsLoanTag> clsLoanTagByBillNos = loanInquirer.findClsLoanTagByBillNos(lockBillNos);
        boolean anyPreSold = clsLoanTagByBillNos.values().stream().anyMatch(tag -> TagType.PRE_SOLD.name().equals(tag.getProcessTagType()));
        if (anyPreSold) {
            RespCode.E_003.exception(String.format("流水号:%s,锁单信息存在核销订单", origExtBizOrderId));
        }
    }

    /**
     * 检验还款分期
     * 1. 分期查询结果数量校验
     * 2. 当账单信息不为空时,不能锁账单以外的分期
     * 3. 校验分期不能结清
     *
     * @param origExtBizOrderId
     * @param lockStmts
     * @param lockTermIds
     * @param lockTerms
     * @param productMap
     */
    private void checkLockTerms(String origExtBizOrderId, List<String> lockStmts, List<String> lockTermIds, List<ClsTerm> lockTerms, Map<String, Product> productMap) {
        if (CollectionUtils.isEmpty(lockTerms)) {
            RespCode.E_003.exception(String.format("流水号:%s,锁分期信息错误", origExtBizOrderId));
        }
        if (CollectionUtils.isNotEmpty(lockTermIds) && lockTerms.size() != lockTermIds.size()) {
            RespCode.E_003.exception(String.format("流水号:%s,锁分期信息错误", origExtBizOrderId));
        }
        boolean anyMatch = lockTerms.stream().anyMatch(clsTerm -> CollectionUtils.isNotEmpty(lockStmts) && !lockStmts.contains(clsTerm.getStmtNo()));
        if (anyMatch) {
            RespCode.E_003.exception(String.format("流水号:%s,锁分期和账期不匹配", origExtBizOrderId));
        }
        boolean anyTermSettle = lockTerms.stream()
                .filter(clsTerm -> !this.supportFreeRepayProduct(clsTerm.getProductCd(), productMap))
                .anyMatch(clsTerm -> clsTerm.getTermStatus().isEnd());
        if (anyTermSettle) {
            RespCode.E_003.exception(String.format("流水号:%s,LockTermDetails中含有已结清的分期", origExtBizOrderId));
        }
    }

    /**
     * 加载账单信息
     * 1. 入参有账单信息根据账单号查询
     * 账单校验
     * 1. 账单查询结果数量校验
     * 2. 账单状态校验
     *
     * @param req
     * @return
     */
    private List<ClsStmt> loadStmtInfo(RepayApplyReq req) {
        List<String> lockStmts = req.getLockStmts();
        if (CollectionUtils.isNotEmpty(lockStmts)) {
            List<ClsStmt> clsStmts = stmtInquirer.findClsStmtByUidAndStmNo(req.getUid(), lockStmts);
            if (CollectionUtils.isEmpty(clsStmts) || clsStmts.size() != lockStmts.size()) {
                RespCode.E_003.exception(String.format("流水号:%s,锁账单信息错误", req.getOrigExtBizOrderId()));
            }
            boolean anyStmtSettle = clsStmts.stream().anyMatch(clsStmt -> RepayStatus.S.name().equals(clsStmt.getRepayStatus()));
            if (anyStmtSettle) {
                RespCode.E_003.exception(String.format("流水号:%s,账单已结清", req.getOrigExtBizOrderId()));
            }
            return clsStmts;
        }
        return null;
    }

}