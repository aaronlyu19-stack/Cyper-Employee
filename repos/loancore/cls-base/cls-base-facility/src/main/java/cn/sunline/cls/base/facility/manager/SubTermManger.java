package cn.sunline.cls.base.facility.manager;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.function.bo.input.SplitData;
import cn.caijiajia.loancore.function.bo.input.SplitSubData;
import cn.caijiajia.loancore.function.fee.split.CalculateSplitFunction;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.DigitalUtils;
import cn.sunline.cls.infrastructure.server.repos.RClsSubTermExt;
import cn.sunline.cls.infrastructure.shared.model.ClsSubLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsSubTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsSubTermExt;
import cn.sunline.cls.infrastructure.shared.model.ClsTermLog;
import cn.sunline.yer.dictionary.api.pp.protocol.SubLoanReq;
import cn.sunline.yer.dictionary.api.pp.protocol.SubTermReq;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SubTermManger {

    @Autowired
    private SerialNumberManager serialNumberManager;
    @Autowired
    private RClsSubTermExt rSubTermExt;
    @Autowired
    private TermExtManager termExtManager;

    /**
     * 初始化子期信息
     *
     * @param clsSubLoans 子借据信息
     * @return 子期信息
     */
    public Map<Integer, List<ClsSubTerm>> initSubTermList(List<ClsSubLoan> clsSubLoans, List<SubLoanReq> subLoanRechargeList) {
        Map<String, SubLoanReq> subLoanReqMap = subLoanRechargeList.stream().collect(Collectors.toMap(SubLoanReq::getSubBillNo, Function.identity()));
        return clsSubLoans.stream().flatMap(clsSubLoan -> {
            List<ClsSubTerm> clsSubTerms = Lists.newArrayList();
            Integer loanTerm = clsSubLoan.getLoanTerm();
            SubLoanReq subLoanReq = subLoanReqMap.get(clsSubLoan.getSubBillNo());
            Map<Integer, SubTermReq> subTermMap = subLoanReq.getSubTermList().stream().collect(Collectors.toMap(SubTermReq::getTermNo, Function.identity()));
            for (int i = 1; i <= loanTerm; i++) {

                ClsSubTerm clsSubTerm = initSubTerm(clsSubLoan, i, subTermMap.get(i).getSubTermId());
                clsSubTerms.add(clsSubTerm);
            }
            return clsSubTerms.stream();
        }).collect(Collectors.groupingBy(ClsSubTerm::getTermNo));

    }

    /**
     * 子分期统计
     *
     * @param clsSubTermsMap 子期信息
     */
    public void startSubTerm(Map<Integer, List<ClsSubTerm>> clsSubTermsMap) {
        clsSubTermsMap.forEach((termNo, clsSubTerms) -> clsSubTerms.forEach(this::startSubTerm));
    }

    /**
     * 子分期扩展统计
     *
     * @param clsSubTermsMap 子期信息
     */
    public void startSubTermExt(Map<Integer, List<ClsSubTermExt>> clsSubTermsMap) {
        if(MapUtils.isEmpty(clsSubTermsMap)){
            return;
        }
        clsSubTermsMap.forEach((termNo, clsSubTerms) -> clsSubTerms.forEach(this::startSubTermExt));
    }

    /**
     * 子分期统计
     *
     * @param clsSubTerm 子分期信息
     */
    public void startSubTerm(ClsSubTerm clsSubTerm) {
        int oriAmount = DigitalUtils.plus(clsSubTerm.getOrigSchdPrin(),
                clsSubTerm.getOrigSchdInt(),
                clsSubTerm.getOrigSchdGuarFee(),
                clsSubTerm.getOrigSchdPen(),
                clsSubTerm.getOrigSchdPreFee());
        clsSubTerm.setOrigSchdAmt(oriAmount);
        int schdAmount = DigitalUtils.plus(clsSubTerm.getSchdTotalPrin(),
                clsSubTerm.getSchdTotalInt(),
                clsSubTerm.getSchdTotalGuarFee(),
                clsSubTerm.getSchdTotalPen(),
                clsSubTerm.getSchdTotalPreFee());
        clsSubTerm.setSchdTotalAmt(schdAmount);
        int coupAmount = DigitalUtils.plus(clsSubTerm.getCoupPrin(),
                clsSubTerm.getCoupInt(),
                clsSubTerm.getCoupGuarFee());
        clsSubTerm.setCoupAmt(coupAmount);
        int adjAmount = DigitalUtils.plus(clsSubTerm.getAdjPrin(),
                clsSubTerm.getAdjInt(),
                clsSubTerm.getAdjGuarFee(),
                clsSubTerm.getAdjPen(),
                clsSubTerm.getAdjPreFee());
        clsSubTerm.setAdjAmt(adjAmount);
        int paidAmount = DigitalUtils.plus(clsSubTerm.getPaidPrin(),
                clsSubTerm.getPaidInt(),
                clsSubTerm.getPaidGuaranteeFee(),
                clsSubTerm.getPaidPen(),
                clsSubTerm.getPaidPreFee());
        clsSubTerm.setPaidAmt(paidAmount);
        int unpaidAmount = DigitalUtils.plus(clsSubTerm.getUnpaidPrin(),
                clsSubTerm.getUnpaidInt(),
                clsSubTerm.getUnpaidGuarFee(),
                clsSubTerm.getUnpaidPen(),
                clsSubTerm.getUnpaidPreFee());
        clsSubTerm.setUnpaidAmt(unpaidAmount);
    }

    /**
     * 子分期统计
     *
     * @param clsSubTermExt 子分期信息
     */
    public void startSubTermExt(ClsSubTermExt clsSubTermExt) {
        int oriAmount = DigitalUtils.plus(clsSubTermExt.getOriginRebatePrin(),
                clsSubTermExt.getOriginRebateInt(),
                clsSubTermExt.getOriginRebateGuarFee(),
                clsSubTermExt.getOriginRebatePreFee()
        );
        clsSubTermExt.setOriginRebateAmt(oriAmount);
        int schdAmount = DigitalUtils.plus(clsSubTermExt.getSchdTotalRebatePrin(),
                clsSubTermExt.getSchdTotalRebateInt(),
                clsSubTermExt.getSchdTotalRebateGuarFee(),
                clsSubTermExt.getSchdTotalRebatePreFee());
        clsSubTermExt.setSchdTotalRebateAmt(schdAmount);
        int rebatedAmount = DigitalUtils.plus(clsSubTermExt.getRebatedPrin(),
                clsSubTermExt.getRebatedInt(),
                clsSubTermExt.getRebatedGuarFee(),
                clsSubTermExt.getRebatedPreFee());
        clsSubTermExt.setRebatedAmt(rebatedAmount);
    }


    /**
     * 初始化子分期信息
     *
     * @param clsSubLoan 子借据信息
     * @param termNo     分期号
     * @return 子分期信息
     */
    public ClsSubTerm initSubTerm(ClsSubLoan clsSubLoan, Integer termNo, String termId) {
        ClsSubTerm clsSubTerm = new ClsSubTerm();
        clsSubTerm.setTermId(StringUtils.isEmpty(termId) ? serialNumberManager.getTermId(clsSubLoan.getSubBillNo(), clsSubLoan.getLoanTerm(), termNo) : termId);
        clsSubTerm.setUid(clsSubLoan.getUid());
        clsSubTerm.setSubBillNo(clsSubLoan.getSubBillNo());
        clsSubTerm.setMainBillNo(clsSubLoan.getMainBillNo());
        clsSubTerm.setTermNo(termNo);
        clsSubTerm.setOrigSchdPrin(0);
        clsSubTerm.setOrigSchdInt(0);
        clsSubTerm.setOrigSchdGuarFee(0);
        clsSubTerm.setOrigSchdPen(0);
        clsSubTerm.setOrigSchdPreFee(0);
        clsSubTerm.setOrigSchdAmt(0);
        clsSubTerm.setSchdTotalPrin(0);
        clsSubTerm.setSchdTotalInt(0);
        clsSubTerm.setSchdTotalGuarFee(0);
        clsSubTerm.setSchdTotalPen(0);
        clsSubTerm.setSchdTotalPreFee(0);
        clsSubTerm.setSchdTotalAmt(0);
        clsSubTerm.setCoupPrin(0);
        clsSubTerm.setCoupInt(0);
        clsSubTerm.setCoupGuarFee(0);
        clsSubTerm.setCoupAmt(0);
        clsSubTerm.setAdjPrin(0);
        clsSubTerm.setAdjInt(0);
        clsSubTerm.setAdjGuarFee(0);
        clsSubTerm.setAdjPen(0);
        clsSubTerm.setAdjPreFee(0);
        clsSubTerm.setAdjAmt(0);
        clsSubTerm.setPaidPrin(0);
        clsSubTerm.setPaidInt(0);
        clsSubTerm.setPaidPen(0);
        clsSubTerm.setPaidGuaranteeFee(0);
        clsSubTerm.setPaidPreFee(0);
        clsSubTerm.setPaidAmt(0);
        clsSubTerm.setUnpaidPrin(0);
        clsSubTerm.setUnpaidInt(0);
        clsSubTerm.setUnpaidGuarFee(0);
        clsSubTerm.setUnpaidPen(0);
        clsSubTerm.setUnpaidPreFee(0);
        clsSubTerm.setUnpaidAmt(0);
        return clsSubTerm;
    }

    /**
     * 根据子期信息更新子期信息
     *
     * @param splitResultList 分期结果信息
     * @param subTermMap      子期信息
     * @return 子期信息
     */
    public Map<Integer, List<ClsSubTerm>> updateClsTermBySplitResults(Map<Integer, Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>>> splitResultList,
                                                                      Map<Integer, List<ClsSubTerm>> subTermMap) {
        return subTermMap.entrySet().stream()
                .filter(entry -> MapUtils.isNotEmpty(splitResultList.get(entry.getKey())))
                .flatMap(entry -> updateClsTermBySplitResult(splitResultList.get(entry.getKey()), entry.getValue()).stream())
                .collect(Collectors.groupingBy(ClsSubTerm::getTermNo));

    }

    /**
     * 根据子期信息更新子期信息
     *
     * @param splitResultList 分期结果信息
     * @param subTermExtMap   子期信息扩展信息
     * @return 子期信息
     */
    public Map<Integer, List<ClsSubTermExt>> updateClsSubTermExtBySplitResults(Map<Integer, Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>>> splitResultList,
                                                                               Map<Integer, List<ClsSubTermExt>> subTermExtMap, List<ClsTermLog> clsTermLogs,
                                                                               Map<Integer, List<ClsSubTerm>> subTermMap) {
        if (subTermExtMap == null) {
            subTermExtMap = Maps.newHashMap();
        }
        for (ClsTermLog clsTermLog : clsTermLogs) {
            if (clsTermLog.getPreSchdTotalRebateAmt() == null && clsTermLog.getPostSchdTotalRebateAmt() == null) {
                continue;
            }
            if(MapUtils.isEmpty(splitResultList.get(clsTermLog.getTermNo()))){
                continue;
            }
            List<ClsSubTermExt> clsSubTermExtList = updateClsTermExtBySplitResult(splitResultList.get(clsTermLog.getTermNo()),
                    subTermExtMap.get(clsTermLog.getTermNo()), subTermMap.get(clsTermLog.getTermNo()), clsTermLog.getAdjustType());
            subTermExtMap.put(clsTermLog.getTermNo(), clsSubTermExtList);
        }
        return subTermExtMap;

    }

    /**
     * 根据子期信息更新子期信息
     *
     * @param splitResultList 分期结果信息
     * @param subTermMap      子期信息
     * @return 子期信息
     */
    private List<ClsSubTerm> updateClsTermBySplitResult(Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>> splitResultList,
                                                        List<ClsSubTerm> subTermMap) {
        return subTermMap.stream()
                .peek(clsSubTerm -> {
                    String subBillNo = clsSubTerm.getSubBillNo();
                    clsSubTerm.setOrigSchdPrin(getPostVal(splitResultList, TermComponentType.PRINCIPAL, AmountSplitType.ORIG, subBillNo));
                    clsSubTerm.setOrigSchdInt(getPostVal(splitResultList, TermComponentType.INTEREST, AmountSplitType.ORIG, subBillNo));
                    clsSubTerm.setOrigSchdGuarFee(getPostVal(splitResultList, TermComponentType.GUARANTEE_FEE, AmountSplitType.ORIG, subBillNo));
                    clsSubTerm.setOrigSchdPen(getPostVal(splitResultList, TermComponentType.PENALTY, AmountSplitType.ORIG, subBillNo));
                    clsSubTerm.setOrigSchdPreFee(getPostVal(splitResultList, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.ORIG, subBillNo));
                    clsSubTerm.setSchdTotalPrin(getPostVal(splitResultList, TermComponentType.PRINCIPAL, AmountSplitType.SCHD, subBillNo));
                    clsSubTerm.setSchdTotalInt(getPostVal(splitResultList, TermComponentType.INTEREST, AmountSplitType.SCHD, subBillNo));
                    clsSubTerm.setSchdTotalGuarFee(getPostVal(splitResultList, TermComponentType.GUARANTEE_FEE, AmountSplitType.SCHD, subBillNo));
                    clsSubTerm.setSchdTotalPen(getPostVal(splitResultList, TermComponentType.PENALTY, AmountSplitType.SCHD, subBillNo));
                    clsSubTerm.setSchdTotalPreFee(getPostVal(splitResultList, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.SCHD, subBillNo));
                    clsSubTerm.setCoupPrin(getPostVal(splitResultList, TermComponentType.PRINCIPAL, AmountSplitType.COUPON, subBillNo));
                    clsSubTerm.setCoupInt(getPostVal(splitResultList, TermComponentType.INTEREST, AmountSplitType.COUPON, subBillNo));
                    clsSubTerm.setCoupGuarFee(getPostVal(splitResultList, TermComponentType.GUARANTEE_FEE, AmountSplitType.COUPON, subBillNo));
                    clsSubTerm.setAdjPrin(getPostVal(splitResultList, TermComponentType.PRINCIPAL, AmountSplitType.ADJUST, subBillNo));
                    clsSubTerm.setAdjInt(getPostVal(splitResultList, TermComponentType.INTEREST, AmountSplitType.ADJUST, subBillNo));
                    clsSubTerm.setAdjGuarFee(getPostVal(splitResultList, TermComponentType.GUARANTEE_FEE, AmountSplitType.ADJUST, subBillNo));
                    clsSubTerm.setAdjPen(getPostVal(splitResultList, TermComponentType.PENALTY, AmountSplitType.ADJUST, subBillNo));
                    clsSubTerm.setAdjPreFee(getPostVal(splitResultList, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.ADJUST, subBillNo));
                    clsSubTerm.setPaidPrin(getPostVal(splitResultList, TermComponentType.PRINCIPAL, AmountSplitType.PAID, subBillNo));
                    clsSubTerm.setPaidInt(getPostVal(splitResultList, TermComponentType.INTEREST, AmountSplitType.PAID, subBillNo));
                    clsSubTerm.setPaidPen(getPostVal(splitResultList, TermComponentType.PENALTY, AmountSplitType.PAID, subBillNo));
                    clsSubTerm.setPaidGuaranteeFee(getPostVal(splitResultList, TermComponentType.GUARANTEE_FEE, AmountSplitType.PAID, subBillNo));
                    clsSubTerm.setPaidPreFee(getPostVal(splitResultList, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.PAID, subBillNo));
                    clsSubTerm.setUnpaidPrin(getPostVal(splitResultList, TermComponentType.PRINCIPAL, AmountSplitType.UNPAID, subBillNo));
                    clsSubTerm.setUnpaidInt(getPostVal(splitResultList, TermComponentType.INTEREST, AmountSplitType.UNPAID, subBillNo));
                    clsSubTerm.setUnpaidGuarFee(getPostVal(splitResultList, TermComponentType.GUARANTEE_FEE, AmountSplitType.UNPAID, subBillNo));
                    clsSubTerm.setUnpaidPen(getPostVal(splitResultList, TermComponentType.PENALTY, AmountSplitType.UNPAID, subBillNo));
                    clsSubTerm.setUnpaidPreFee(getPostVal(splitResultList, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.UNPAID, subBillNo));
                })
                .collect(Collectors.toList());

    }

    /**
     * 根据子期信息更新子期信息
     *
     * @param splitResultList 分期结果信息
     * @param subTermExtMap   子期信息
     * @return 子期信息
     */
    private List<ClsSubTermExt> updateClsTermExtBySplitResult(Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>> splitResultList,
                                                              List<ClsSubTermExt> subTermExtMap,
                                                              List<ClsSubTerm> subTerms,
                                                              AdjustType adjustType) {
        boolean saveFlag = false;
        // ~ 初始化ext
        if (CollectionUtils.isEmpty(subTermExtMap)) {
            subTermExtMap = subTerms.stream().map(this::initSubExt).collect(Collectors.toList());
            saveFlag = true;
        }
        List<ClsSubTermExt> clsSubTermExts = subTermExtMap.stream()
                .peek(clsSubTermExt -> {
                    String subBillNo = clsSubTermExt.getSubBillNo();
                    if(AdjustType.CREATION == adjustType){
                        clsSubTermExt.setOriginRebatePrin(getPostVal(splitResultList, TermComponentType.PRINCIPAL, AmountSplitType.SCHD_REBATE, subBillNo));
                        clsSubTermExt.setOriginRebateInt(getPostVal(splitResultList, TermComponentType.INTEREST, AmountSplitType.SCHD_REBATE, subBillNo));
                        clsSubTermExt.setOriginRebateGuarFee(getPostVal(splitResultList, TermComponentType.GUARANTEE_FEE, AmountSplitType.SCHD_REBATE, subBillNo));
                        clsSubTermExt.setOriginRebatePreFee(getPostVal(splitResultList, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.SCHD_REBATE, subBillNo));
                    }
                    clsSubTermExt.setSchdTotalRebatePrin(getPostVal(splitResultList, TermComponentType.PRINCIPAL, AmountSplitType.SCHD_REBATE, subBillNo));
                    clsSubTermExt.setSchdTotalRebateInt((getPostVal(splitResultList, TermComponentType.INTEREST, AmountSplitType.SCHD_REBATE, subBillNo)));
                    clsSubTermExt.setSchdTotalRebateGuarFee(getPostVal(splitResultList, TermComponentType.GUARANTEE_FEE, AmountSplitType.SCHD_REBATE, subBillNo));
                    clsSubTermExt.setSchdTotalRebatePreFee(getPostVal(splitResultList, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.SCHD_REBATE, subBillNo));
                    clsSubTermExt.setRebatedPrin(getPostVal(splitResultList, TermComponentType.PRINCIPAL, AmountSplitType.REBATE, subBillNo));
                    clsSubTermExt.setRebatedInt(getPostVal(splitResultList, TermComponentType.INTEREST, AmountSplitType.REBATE, subBillNo));
                    clsSubTermExt.setRebatedGuarFee(getPostVal(splitResultList, TermComponentType.GUARANTEE_FEE, AmountSplitType.REBATE, subBillNo));
                    clsSubTermExt.setRebatedPreFee(getPostVal(splitResultList, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.REBATE, subBillNo));
                })
                .collect(Collectors.toList());
        if (saveFlag) {
            rSubTermExt.saveAll(clsSubTermExts);
        }

        return clsSubTermExts;

    }

    /**
     * 初始化子期信息
     *
     * @param clsSubTerm 子期信息
     * @return 子期信息
     */
    private ClsSubTermExt initSubExt(ClsSubTerm clsSubTerm) {
        ClsSubTermExt clsSubTermExt = new ClsSubTermExt();
        clsSubTermExt.setUid(clsSubTerm.getUid());
        clsSubTermExt.setSubBillNo(clsSubTerm.getSubBillNo());
        clsSubTermExt.setMainBillNo(clsSubTerm.getMainBillNo());
        clsSubTermExt.setTermNo(clsSubTerm.getTermNo());
        clsSubTermExt.setTermId(clsSubTerm.getTermId());
        clsSubTermExt.setOriginRebatePrin(0);
        clsSubTermExt.setOriginRebateInt(0);
        clsSubTermExt.setOriginRebateGuarFee(0);
        clsSubTermExt.setOriginRebatePreFee(0);
        clsSubTermExt.setOriginRebateAmt(0);
        clsSubTermExt.setSchdTotalRebatePrin(0);
        clsSubTermExt.setSchdTotalRebateInt(0);
        clsSubTermExt.setSchdTotalRebateGuarFee(0);
        clsSubTermExt.setSchdTotalRebatePreFee(0);
        clsSubTermExt.setSchdTotalRebateAmt(0);
        clsSubTermExt.setRebatedPrin(0);
        clsSubTermExt.setRebatedInt(0);
        clsSubTermExt.setRebatedGuarFee(0);
        clsSubTermExt.setRebatedPreFee(0);
        clsSubTermExt.setRebatedAmt(0);
        return clsSubTermExt;
    }

    /**
     * 获取子期信息变更金额
     *
     * @param splitResultList     分期结果信息
     * @param termComponentType   组件类型
     * @param componentAmountType 金额类型
     * @param subBillNo           子账单号
     * @return 金额
     */
    private static int getPostVal(Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>> splitResultList,
                                  TermComponentType termComponentType, AmountSplitType componentAmountType, String subBillNo) {
        return splitResultList.get(termComponentType).get(componentAmountType).get(subBillNo).getPostVal();
    }


    /**
     * copyClsSubTermMap
     *
     * @param subTermMap 子期信息
     * @return 变更前的子期信息
     */
    public Map<Integer, List<ClsSubTerm>> copyClsSubTermMap(Map<Integer, List<ClsSubTerm>> subTermMap) {
        return subTermMap.values().stream()
                .flatMap(subTerms -> subTerms.stream().map(this::copyClsSubTerm))
                .collect(Collectors.groupingBy(ClsSubTerm::getTermNo));
    }

    /**
     * copyClsSubTermMap
     *
     * @param subTermExtMap 子期信息
     * @return 变更前的子期信息
     */
    public Map<Integer, List<ClsSubTermExt>> copyClsSubTermExtMap(Map<Integer, List<ClsSubTermExt>> subTermExtMap) {
        if(MapUtils.isEmpty(subTermExtMap)){
            return new HashMap<>();
        }
        return subTermExtMap.values().stream()
                .flatMap(subTerms -> subTerms.stream().map(this::copyClsSubTerm))
                .collect(Collectors.groupingBy(ClsSubTermExt::getTermNo));
    }

    /**
     * 按子期供分组
     *
     * @param subTermMap 子期
     * @return 分期分组转
     */
    public Map<String, List<ClsSubTerm>> groupBySubBillNo(Map<Integer, List<ClsSubTerm>> subTermMap) {
        return subTermMap.values()
                .stream()
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(ClsSubTerm::getSubBillNo));
    }

    /**
     * 按子期供分组
     *
     * @param subTermExtMap 子期
     * @return 分期分组转
     */
    public Map<String, List<ClsSubTermExt>> extGroupBySubBillNo(Map<Integer, List<ClsSubTermExt>> subTermExtMap) {
        if (MapUtils.isEmpty(subTermExtMap)) {
            return new HashMap<>();
        }
        return subTermExtMap.values()
                .stream()
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(ClsSubTermExt::getSubBillNo));
    }


    /**
     * copyClsSubLoan
     *
     * @param clsSubTerm 子贷款信息
     * @return 变更前的子贷款信息
     */
    private ClsSubTerm copyClsSubTerm(ClsSubTerm clsSubTerm) {
        ClsSubTerm preSubTerm = new ClsSubTerm();
        preSubTerm.fillValueFromBO(clsSubTerm.toBO());
        return preSubTerm;
    }

    /**
     * copyClsSubLoan
     *
     * @param clsSubTermExt 子贷款信息
     * @return 变更前的子贷款信息
     */
    private ClsSubTermExt copyClsSubTerm(ClsSubTermExt clsSubTermExt) {
        ClsSubTermExt preSubTerm = new ClsSubTermExt();
        preSubTerm.fillValueFromBO(clsSubTermExt.toBO());
        return preSubTerm;
    }

    /**
     * copyClsSubLoan
     *
     * @param clsSubTermExt 子期供扩展信息
     * @return 变更前的子贷款信息
     */
    public ClsSubTermExt copyClsSubTermExt(ClsSubTermExt clsSubTermExt) {
        ClsSubTermExt preSubTerm = new ClsSubTermExt();
        preSubTerm.fillValueFromBO(clsSubTermExt.toBO());
        return preSubTerm;
    }


    /**
     * 联合拆分
     *
     * @param clsTermLogs         账单日志
     * @param subTermMap          子分期Map
     * @param subLoanMap          子借据Map
     * @param subLoanRechargeList 回灌子借据列表
     */
    public Map<Integer, Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>>> jointTermSplit(List<ClsTermLog> clsTermLogs,
                                                                                                            Map<Integer, List<ClsSubTerm>> subTermMap,
                                                                                                            Map<Integer, List<ClsSubTermExt>> subTermExtMap,
                                                                                                            Map<String, ClsSubLoan> subLoanMap,
                                                                                                            Map<Integer, Map<String, SubTermReq>> subLoanRechargeList) {
        Map<Integer, Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>>> splitResultList = Maps.newHashMap();
        clsTermLogs.forEach(clsTermLog -> {
            Map<TermComponentType, Map<AmountSplitType, Map<String, AmountBO>>> splitResultMap = Maps.newHashMap();
            List<ClsSubTerm> subTerms = subTermMap.get(clsTermLog.getTermNo());
            Map<TermComponentType, SplitData> splitDataMap = this.buildSplitDataMap(clsTermLog, subTerms,
                    MapUtils.isEmpty(subTermExtMap) ? null : subTermExtMap.get(clsTermLog.getTermNo()),
                    subLoanMap,
                    MapUtils.isEmpty(subLoanRechargeList) ? null : subLoanRechargeList.get(clsTermLog.getTermNo()));
            splitDataMap.forEach(
                    (key, value) -> {
                        Map<AmountSplitType, Map<String, AmountBO>> splitResult = CalculateSplitFunction.splitTermAmount(value);
                        splitResultMap.put(key, splitResult);
                    }
            );
            splitResultList.put(clsTermLog.getTermNo(), splitResultMap);
        });
        return splitResultList;
    }

    /**
     * 构建子借据金额
     *
     * @param clsTermLog          主分期变更日志
     * @param subTerms            子分期
     * @param subLoanMap          子借据Map
     * @param subLoanRechargeList 回灌信息
     * @return 子借据金额
     */
    private Map<TermComponentType, SplitData> buildSplitDataMap(ClsTermLog clsTermLog,
                                                                List<ClsSubTerm> subTerms,
                                                                List<ClsSubTermExt> subTermExts,
                                                                Map<String, ClsSubLoan> subLoanMap,
                                                                Map<String, SubTermReq> subLoanRechargeList) {
        // ~ 构建主借金额
        Map<TermComponentType, Map<AmountSplitType, AmountBO>> amountMap = getTermComponentAmountChangeMap(clsTermLog);

        // ~ 初始化子借据金额
        Map<String, Map<TermComponentType, Map<AmountSplitType, AmountBO>>> subComponentAmountMap = new HashMap<>();
        Map<String, ClsSubTerm> subTermMap = subTerms.stream()
                .collect(Collectors.toMap(ClsSubTerm::getSubBillNo, Function.identity()));
        Map<String, ClsSubTermExt> subTermExtMap = CollectionUtils.isEmpty(subTermExts)
                ? subTerms.stream().map(this::initSubExt).collect(Collectors.toMap(ClsSubTermExt::getSubBillNo, Function.identity()))
                : subTermExts.stream().collect(Collectors.toMap(ClsSubTermExt::getSubBillNo, Function.identity()));
        subTerms.forEach(subTerm -> {
            Map<TermComponentType, Map<AmountSplitType, AmountBO>> subTermComponentMap = getSubTermComponentAmountChangeMap(subTerm,subTermExtMap.get(subTerm.getSubBillNo()));
            subComponentAmountMap.put(subTerm.getSubBillNo(), subTermComponentMap);
        });
        // ~ 初始化回灌信息
        Map<String, Map<TermComponentType, Map<AmountSplitType, AmountBO>>> rechargeSubComponentAmount = getRechargeSubComponentAmount(subLoanRechargeList);

        Map<TermComponentType, SplitData> splitDataMap = new HashMap<>();
        amountMap.forEach((key, value) -> {
            List<SplitSubData> subDataList = subComponentAmountMap.entrySet().stream()
                    .map(entry -> {
                        Map<AmountSplitType, AmountBO> subTermComponentMap = entry.getValue().get(key);
                        return buildSplitSubData(key, subLoanMap, subTermMap.get(entry.getKey()), subTermComponentMap, rechargeSubComponentAmount.get(entry.getKey()));
                    })
                    .collect(Collectors.toList());
            SplitData splitData = new SplitData(value, subDataList);
            splitDataMap.put(key, splitData);
        });
        return splitDataMap;
    }

    /**
     * 构建回灌 数据
     *
     * @param subLoanRechargeList 构建回灌 数据
     * @return 回灌 数据
     */
    private Map<String, Map<TermComponentType, Map<AmountSplitType, AmountBO>>> getRechargeSubComponentAmount(Map<String, SubTermReq> subLoanRechargeList) {
        if (MapUtils.isEmpty(subLoanRechargeList)) {
            return Maps.newHashMap();
        }
        Map<String, Map<TermComponentType, Map<AmountSplitType, AmountBO>>> subComponentAmountMap = new HashMap<>();
        subLoanRechargeList.forEach(
                (key, value) -> {
                    Map<TermComponentType, Map<AmountSplitType, AmountBO>> componentAmountChangeMap = new HashMap<>();
                    this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.ORIG,
                            0, value.getOrigSchdPrin());
                    this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.ORIG,
                            0, value.getOrigSchdInt());
                    subComponentAmountMap.put(key, componentAmountChangeMap);
                }
        );
        return subComponentAmountMap;

    }

    /**
     * 构建子拆分对象
     *
     * @param termComponentType          子拆分类型
     * @param subLoanMap                 子借据信息
     * @param subTerm                    子分期信息
     * @param subTermComponentMap        子拆分金额
     * @param rechargeSubComponentAmount 子回灌金额
     * @return 子拆分对象
     */
    public static SplitSubData buildSplitSubData(TermComponentType termComponentType,
                                                 Map<String, ClsSubLoan> subLoanMap,
                                                 ClsSubTerm subTerm,
                                                 Map<AmountSplitType, AmountBO> subTermComponentMap,
                                                 Map<TermComponentType, Map<AmountSplitType, AmountBO>> rechargeSubComponentAmount) {
        SplitSubData splitSubData = new SplitSubData();
        ClsSubLoan clsSubLoan = subLoanMap.get(subTerm.getSubBillNo());
        splitSubData.setSplitKey(clsSubLoan.getSubBillNo());
        splitSubData.setLeadFlag(clsSubLoan.getLeadBank());
        splitSubData.setSplitRatio(clsSubLoan.getContributionRatio());
        splitSubData.setSubComponentAmount(subTermComponentMap);
        if (MapUtils.isNotEmpty(rechargeSubComponentAmount) && MapUtils.isNotEmpty(rechargeSubComponentAmount.get(termComponentType))) {
            splitSubData.setRechargeSubComponentAmount(rechargeSubComponentAmount.get(termComponentType));
        }
        return splitSubData;
    }

    /**
     * 获取子分期金额
     *
     * @param clsSubTerm 子分期
     * @return 子分期金额
     */
    private Map<TermComponentType, Map<AmountSplitType, AmountBO>> getSubTermComponentAmountChangeMap(ClsSubTerm clsSubTerm,ClsSubTermExt clsSubTermExt) {
        Map<TermComponentType, Map<AmountSplitType, AmountBO>> componentAmountChangeMap = new HashMap<>();
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.ORIG,
                clsSubTerm.getOrigSchdPrin(), clsSubTerm.getOrigSchdPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.ADJUST,
                clsSubTerm.getAdjPrin(), clsSubTerm.getAdjPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.COUPON,
                clsSubTerm.getCoupPrin(), clsSubTerm.getCoupPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.SCHD,
                clsSubTerm.getSchdTotalPrin(), clsSubTerm.getSchdTotalPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.PAID,
                clsSubTerm.getPaidPrin(), clsSubTerm.getPaidPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.UNPAID,
                clsSubTerm.getUnpaidPrin(), clsSubTerm.getUnpaidPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.ORIG,
                clsSubTerm.getOrigSchdInt(), clsSubTerm.getOrigSchdInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.ADJUST,
                clsSubTerm.getAdjInt(), clsSubTerm.getAdjInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.COUPON,
                clsSubTerm.getCoupInt(), clsSubTerm.getCoupInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.SCHD,
                clsSubTerm.getSchdTotalInt(), clsSubTerm.getSchdTotalInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.PAID,
                clsSubTerm.getPaidInt(), clsSubTerm.getPaidInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.UNPAID,
                clsSubTerm.getUnpaidInt(), clsSubTerm.getUnpaidInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.ORIG,
                clsSubTerm.getOrigSchdGuarFee(), clsSubTerm.getOrigSchdGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.ADJUST,
                clsSubTerm.getAdjGuarFee(), clsSubTerm.getAdjGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.COUPON,
                clsSubTerm.getCoupGuarFee(), clsSubTerm.getCoupGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.SCHD,
                clsSubTerm.getSchdTotalGuarFee(), clsSubTerm.getSchdTotalGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.PAID,
                clsSubTerm.getPaidGuaranteeFee(), clsSubTerm.getPaidGuaranteeFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.UNPAID,
                clsSubTerm.getUnpaidGuarFee(), clsSubTerm.getUnpaidGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.ORIG,
                clsSubTerm.getOrigSchdPen(), clsSubTerm.getOrigSchdPen());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.ADJUST,
                clsSubTerm.getAdjPen(), clsSubTerm.getAdjPen());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.SCHD,
                clsSubTerm.getSchdTotalPen(), clsSubTerm.getSchdTotalPen());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.PAID,
                clsSubTerm.getPaidPen(), clsSubTerm.getPaidPen());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.UNPAID,
                clsSubTerm.getUnpaidPen(), clsSubTerm.getUnpaidPen());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.ORIG,
                clsSubTerm.getOrigSchdPreFee(), clsSubTerm.getOrigSchdPreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.ADJUST,
                clsSubTerm.getAdjPreFee(), clsSubTerm.getAdjPreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.SCHD,
                clsSubTerm.getSchdTotalPreFee(), clsSubTerm.getSchdTotalPreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.PAID,
                clsSubTerm.getPaidPreFee(), clsSubTerm.getPaidPreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.UNPAID,
                clsSubTerm.getUnpaidPreFee(), clsSubTerm.getUnpaidPreFee());

        // ~ 添加返现金额
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.ORI_REBATE,
                clsSubTermExt.getOriginRebatePrin(), clsSubTermExt.getOriginRebatePrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.SCHD_REBATE,
                clsSubTermExt.getSchdTotalRebatePrin(), clsSubTermExt.getSchdTotalRebatePrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.REBATE,
                clsSubTermExt.getRebatedPrin(), clsSubTermExt.getRebatedPrin());

        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.ORI_REBATE,
                clsSubTermExt.getOriginRebateInt(), clsSubTermExt.getOriginRebateInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.SCHD_REBATE,
                clsSubTermExt.getSchdTotalRebateInt(), clsSubTermExt.getSchdTotalRebateInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.REBATE,
                clsSubTermExt.getRebatedInt(), clsSubTermExt.getRebatedInt());

        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.ORI_REBATE,
                clsSubTermExt.getOriginRebateGuarFee(), clsSubTermExt.getOriginRebateGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.SCHD_REBATE,
                clsSubTermExt.getSchdTotalRebateGuarFee(), clsSubTermExt.getSchdTotalRebateGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.REBATE,
                clsSubTermExt.getRebatedGuarFee(), clsSubTermExt.getRebatedGuarFee());

        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.ORI_REBATE,
                clsSubTermExt.getOriginRebatePreFee(), clsSubTermExt.getOriginRebatePreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.SCHD_REBATE,
                clsSubTermExt.getSchdTotalRebatePreFee(), clsSubTermExt.getSchdTotalRebatePreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.REBATE,
                clsSubTermExt.getRebatedPreFee(), clsSubTermExt.getRebatedPreFee());

        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.ORI_REBATE,
                0, 0);
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.SCHD_REBATE,
                0, 0);
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.REBATE,
                0, 0);

        return componentAmountChangeMap;


    }


    /**
     * 获取拆分后的组件金额变化
     *
     * @param clsTermLog 拆分前的组件金额
     * @return 组件金额变化
     */
    private Map<TermComponentType, Map<AmountSplitType, AmountBO>> getTermComponentAmountChangeMap(ClsTermLog clsTermLog) {
        Map<TermComponentType, Map<AmountSplitType, AmountBO>> componentAmountChangeMap = new HashMap<>();
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.ORIG,
                clsTermLog.getPreOrigSchdPrin(), clsTermLog.getPostOrigSchdPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.ADJUST,
                clsTermLog.getPreAdjPrin(), clsTermLog.getPostAdjPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.COUPON,
                clsTermLog.getPreCoupPrin(), clsTermLog.getPostCoupPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.SCHD,
                clsTermLog.getPreSchdTotalPrin(), clsTermLog.getPostSchdTotalPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.PAID,
                clsTermLog.getPrePaidPrin(), clsTermLog.getPostPaidPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.UNPAID,
                clsTermLog.getPreUnpaidPrin(), clsTermLog.getPostUnpaidPrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.ORIG,
                clsTermLog.getPreOrigSchdInt(), clsTermLog.getPostOrigSchdInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.ADJUST,
                clsTermLog.getPreAdjInt(), clsTermLog.getPostAdjInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.COUPON,
                clsTermLog.getPreCoupInt(), clsTermLog.getPostCoupInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.SCHD,
                clsTermLog.getPreSchdTotalInt(), clsTermLog.getPostSchdTotalInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.PAID,
                clsTermLog.getPrePaidInt(), clsTermLog.getPostPaidInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.ORIG,
                clsTermLog.getPreOrigSchdGuarFee(), clsTermLog.getPostOrigSchdGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.ADJUST,
                clsTermLog.getPreAdjGuarFee(), clsTermLog.getPostAdjGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.COUPON,
                clsTermLog.getPreCoupGuarFee(), clsTermLog.getPostCoupGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.SCHD,
                clsTermLog.getPreSchdTotalGuarFee(), clsTermLog.getPostSchdTotalGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.PAID,
                clsTermLog.getPrePaidGuarFee(), clsTermLog.getPostPaidGuaranteeFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.UNPAID,
                clsTermLog.getPreUnpaidGuarFee(), clsTermLog.getPostUnpaidGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.UNPAID,
                clsTermLog.getPreUnpaidInt(), clsTermLog.getPostUnpaidInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.ORIG,
                clsTermLog.getPreOrigSchdPen(), clsTermLog.getPostOrigSchdPen());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.ADJUST,
                clsTermLog.getPreAdjPen(), clsTermLog.getPostAdjPen());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.COUPON,
                clsTermLog.getPreCoupPen(), clsTermLog.getPostCoupPen());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.SCHD,
                clsTermLog.getPreSchdTotalPen(), clsTermLog.getPostSchdTotalPen());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.PAID,
                clsTermLog.getPrePaidPen(), clsTermLog.getPostPaidPen());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.UNPAID,
                clsTermLog.getPreUnpaidPen(), clsTermLog.getPostUnpaidPen());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.ORIG,
                clsTermLog.getPreOrigSchdPreFee(), clsTermLog.getPostOrigSchdPreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.ADJUST,
                clsTermLog.getPreAdjPreFee(), clsTermLog.getPostAdjPreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.COUPON,
                clsTermLog.getPreCoupPreFee(), clsTermLog.getPostCoupPreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.SCHD,
                clsTermLog.getPreSchdTotalPreFee(), clsTermLog.getPostSchdTotalPreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.PAID,
                clsTermLog.getPrePaidPreFee(), clsTermLog.getPostPaidPreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.UNPAID,
                clsTermLog.getPreUnpaidPreFee(), clsTermLog.getPostUnpaidPreFee());

        // ~ 添加返现金额

        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.SCHD_REBATE,
                clsTermLog.getPreSchdTotalRebatePrin(), clsTermLog.getPostSchdTotalRebatePrin());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PRINCIPAL, AmountSplitType.REBATE,
                clsTermLog.getPreRebatedPrin(), clsTermLog.getPostRebatedPrin());


        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.SCHD_REBATE,
                clsTermLog.getPreSchdTotalRebateInt(), clsTermLog.getPostSchdTotalRebateInt());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.INTEREST, AmountSplitType.REBATE,
                clsTermLog.getPreRebatedInt(), clsTermLog.getPostRebatedInt());


        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.SCHD_REBATE,
                clsTermLog.getPreSchdTotalRebateGuarFee(), clsTermLog.getPostSchdTotalRebateGuarFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.GUARANTEE_FEE, AmountSplitType.REBATE,
                clsTermLog.getPreRebatedGuarFee(), clsTermLog.getPostRebatedGuarFee());


        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.SCHD_REBATE,
                clsTermLog.getPreSchdTotalRebatePreFee(), clsTermLog.getPostSchdTotalRebatePreFee());
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.ADV_SETTLE_FEE, AmountSplitType.REBATE,
                clsTermLog.getPreRebatedPreFee(), clsTermLog.getPostRebatedPreFee());


        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.SCHD_REBATE,
                0, 0);
        this.addComponentAmountChangeMap(componentAmountChangeMap, TermComponentType.PENALTY, AmountSplitType.REBATE,
                0, 0);

        return componentAmountChangeMap;
    }

    /**
     * 添加变更金额
     *
     * @param componentAmountChangeMap 金额变更Map
     * @param componentType            金额成分
     * @param componentAmountType      金额成分类型
     * @param preAmount                变更前金额
     * @param PostAmount               变更后金额
     */
    public void addComponentAmountChangeMap(Map<TermComponentType, Map<AmountSplitType, AmountBO>> componentAmountChangeMap,
                                            TermComponentType componentType, AmountSplitType componentAmountType,
                                            BigDecimal preAmount, BigDecimal PostAmount) {
        AmountBO amountBO = AmountBO.builder()
                .preVal(BigDecimalUtil.null2Zero(preAmount).intValue())
                .postVal(BigDecimalUtil.null2Zero(PostAmount).intValue())
                .build();
        if (MapUtils.isEmpty(componentAmountChangeMap.get(componentType))) {
            componentAmountChangeMap.put(componentType, new HashMap<>());
        }
        if (Objects.isNull(componentAmountChangeMap.get(componentType).get(componentAmountType))) {
            componentAmountChangeMap.get(componentType).put(componentAmountType, amountBO);
        }
    }

    /**
     * 添加变更金额
     *
     * @param componentAmountChangeMap 金额变更Map
     * @param componentType            金额成分
     * @param componentAmountType      金额成分类型
     * @param preAmount                变更前金额
     * @param PostAmount               变更后金额
     */
    public void addComponentAmountChangeMap(Map<TermComponentType, Map<AmountSplitType, AmountBO>> componentAmountChangeMap,
                                            TermComponentType componentType, AmountSplitType componentAmountType,
                                            Integer preAmount, Integer PostAmount) {
        AmountBO amountBO = AmountBO.builder()
                .preVal(DigitalUtils.nullIsZero(preAmount))
                .postVal(DigitalUtils.nullIsZero(PostAmount))
                .build();
        if (MapUtils.isEmpty(componentAmountChangeMap.get(componentType))) {
            componentAmountChangeMap.put(componentType, new HashMap<>());
        }
        if (Objects.isNull(componentAmountChangeMap.get(componentType).get(componentAmountType))) {
            componentAmountChangeMap.get(componentType).put(componentAmountType, amountBO);
        }
    }

}
