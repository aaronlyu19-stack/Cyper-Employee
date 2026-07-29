package cn.sunline.cls.base.facility.query.arch.impl;

import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import cn.sunline.cls.base.facility.common.GrayUtilService;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.TermGroupInquirer;
import cn.sunline.cls.base.facility.query.TermInquirer;
import cn.sunline.cls.base.facility.query.arch.ClsTermQueryService;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.TermStatus;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.sunline.cls.base.facility.common.GrayUtilService.GROUP_QUERY_TERM;

/**
 * <pre>
 * 分期计划查询相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
@Service
public class ClsTermQueryServiceImpl implements ClsTermQueryService {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private ClsTermArchContext clsTermArchContext;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private GrayUtilService grayUtilService;
    @Autowired
    private TermInquirer termInquirer;
    @Autowired
    private TermGroupInquirer termGroupInquirer;

    /**
     * 根据借据查询分期计划
     *
     * @param clsLoans 借据信息
     * @return 分期计划
     */
    @Override
    public Map<String, List<ClsTerm>> queryTermMapByBillNos(List<ClsLoan> clsLoans) {
        List<String> billNos = clsLoans.stream().map(ClsLoan::getBillNo).distinct().collect(Collectors.toList());
        // 根据借据查询借据信息
        if (clsTermArchContext.checkArch(clsLoans)) {
            log.debug(String.format("queryTermMap switch to arch aggr by billNos %s", billNos));
            List<ClsTerm> clsTerms = this.queryTermsByLoans(clsLoans);
            return clsTerms.stream().collect(Collectors.groupingBy(ClsTerm::getBillNo));
        } else {
            List<String> uids = clsLoans.stream().map(ClsLoan::getUid).distinct().collect(Collectors.toList());
            return loanInquirer.findXfrinTermMapByBillNos(billNos, uids);
        }
    }


    /**
     * 根据分期号查询分期计划
     *
     * @param termIds 分期号
     * @return 分期计划
     */
    @Override
    public List<ClsTerm> queryTermsByTermIds(List<String> termIds) {
        if (CollectionUtils.isEmpty(termIds)) {
            return Lists.newArrayList();
        }
        // 优先查cls_term
        List<ClsTerm> clsTerms = groupQueryClsTerms(termIds);
        if (CollectionUtils.isEmpty(clsTerms) || clsTerms.size() != termIds.size()) {
            // 聚合查询所有归档表
            List<String> unArchTermIds = clsTerms.stream().map(ClsTerm::getTermId).collect(Collectors.toList());
            List<String> archedTermIds = termIds.stream().filter(termId -> !unArchTermIds.contains(termId)).collect(Collectors.toList());
            clsTerms.addAll(clsTermArchContext.queryArchClsTermByTermIds(archedTermIds));
        }
        return clsTerms;
    }


    @Override
    public List<ClsTerm> queryTermsByLoans(List<ClsLoan> clsLoans) {
        if (CollectionUtils.isNotEmpty(clsLoans)) {
            List<ClsTerm> termList = Lists.newArrayList();
            List<ClsLoan> unArchLoans = clsLoans.stream().filter(clsLoan -> StringUtils.isBlank(clsLoan.getArchTable())).collect(Collectors.toList());
            List<ClsLoan> archedLoans = clsLoans.stream().filter(clsLoan -> StringUtils.isNotBlank(clsLoan.getArchTable())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(unArchLoans)) {
                List<String> unArchBillNos = unArchLoans.stream().map(ClsLoan::getBillNo).collect(Collectors.toList());
                List<String> uids = unArchLoans.stream().map(ClsLoan::getUid).distinct().collect(Collectors.toList());
                final List<ClsTerm> clsTerms = groupQueryClsTerms(unArchBillNos, uids);
                if (CollectionUtils.isNotEmpty(clsTerms)) {
                    clsTerms.sort(Comparator.comparing(ClsTerm::getTermNo));
                }
                termList.addAll(clsTerms);
            }
            if (CollectionUtils.isNotEmpty(archedLoans)) {
                Map<String, List<ClsLoan>> archedLoansMap = archedLoans.stream().collect(Collectors.groupingBy(ClsLoan::getArchTable));
                archedLoansMap.forEach((archTable, loans) -> {
                    List<String> archedBillNos = loans.stream().map(ClsLoan::getBillNo).collect(Collectors.toList());
                    termList.addAll(clsTermArchContext.queryArchClsTerm(archTable, archedBillNos));
                });
            }
            return termList;
        }
        return Lists.newArrayList();
    }

    /**
     * 分组查询分期计划
     *
     * @param termIds 分期号
     * @return 分期计划
     */
    @Override
    public List<ClsTerm> groupQueryClsTerms(List<String> termIds) {
        long startTime = System.currentTimeMillis();
        if (grayUtilService.isGroupQuery(GROUP_QUERY_TERM, CollectionUtils.isEmpty(termIds) ? 0 : termIds.size())) {
            int splitSize = grayUtilService.getSplitSize(GROUP_QUERY_TERM);
            List<ClsTerm> clsTermList = termGroupInquirer.groupQueryClsTermsByTermIds(termIds, splitSize);
            logCostTime("【GROUP_QUERY_TERM】: 当前查询billNo数量:{},查询结果数量:{},分组查询总耗时为:{}", termIds, clsTermList.size(), startTime);
            return clsTermList;
        }
        List<ClsTerm> clsTermList = termInquirer.queryClsTermByTermIds(termIds);
        logCostTime("【GROUP_QUERY_TERM】: 非分组查询billNo数量:{},查询结果数量:{},分组查询总耗时为:{}", termIds, clsTermList == null ? 0 : clsTermList.size(), startTime);
        return clsTermList;
    }


    /**
     * 分组查询分期计划
     *
     * @param billNos 借据号
     * @param uids    用户uid
     * @return 分期计划
     */
    @Override
    public List<ClsTerm> groupQueryClsTerms(List<String> billNos, List<String> uids) {
        long startTime = System.currentTimeMillis();
        if (grayUtilService.isGroupQuery(uids, GROUP_QUERY_TERM, CollectionUtils.isEmpty(billNos) ? 0 : billNos.size())) {
            int splitSize = grayUtilService.getSplitSize(GROUP_QUERY_TERM);
            List<ClsTerm> clsTermList = termGroupInquirer.groupQueryClsTermsByBillNosAndUids(billNos, uids, splitSize);
            logCostTime("【GROUP_QUERY_TERM】: 当前查询billNo数量:{},查询结果数量:{},分组查询总耗时为:{}", billNos, clsTermList.size(), startTime);
            return clsTermList;
        }
        List<ClsTerm> clsTermList = termInquirer.queryClsTerms(billNos, uids);
        logCostTime("【GROUP_QUERY_TERM】: 非分组查询billNo数量:{},查询结果数量:{},分组查询总耗时为:{}", billNos, clsTermList == null ? 0 : clsTermList.size(), startTime);
        return clsTermList;
    }

    /**
     * 分组查询分期计划
     *
     * @param billNos 借据号
     * @param uid     用户uid
     * @return 分期计划
     */
    @Override
    public List<ClsTerm> groupQueryClsTermsByUidAndBillNosAndTermStatus(String uid, List<String> billNos, List<TermStatus> termStatus) {
        long startTime = System.currentTimeMillis();
        if (grayUtilService.isGroupQuery(Lists.newArrayList(uid), GROUP_QUERY_TERM, CollectionUtils.isEmpty(billNos) ? 0 : billNos.size())) {
            int splitSize = grayUtilService.getSplitSize(GROUP_QUERY_TERM);
            List<ClsTerm> clsTermList = termGroupInquirer.groupQueryClsTermsByUidAndBillNosAndTermStatus(uid, billNos, termStatus, splitSize);
            logCostTime("【GROUP_QUERY_TERM】: 当前查询billNo数量:{},查询结果数量:{},分组查询总耗时为:{}", billNos, clsTermList.size(), startTime);
        }
        List<ClsTerm> clsTermList = termInquirer.queryClsTermsByUidAndBillNosAndTermStatus(uid, billNos, termStatus);
        logCostTime("【GROUP_QUERY_TERM】: 非分组查询billNo数量:{},查询结果数量:{},分组查询总耗时为:{}", billNos, clsTermList == null ? 0 : clsTermList.size(), startTime);
        return clsTermList;
    }

    /**
     * 分组查询分期计划
     *
     * @param billNos 借据号
     * @return 分期计划
     */
    @Override
    public List<ClsTerm> groupQueryClsTermsByBillNos(List<String> billNos) {
        long startTime = System.currentTimeMillis();
        if (grayUtilService.isGroupQuery(GROUP_QUERY_TERM, CollectionUtils.isEmpty(billNos) ? 0 : billNos.size())) {
            int splitSize = grayUtilService.getSplitSize(GROUP_QUERY_TERM);
            List<ClsTerm> clsTermList = termGroupInquirer.groupQueryClsTermsByBillNos(billNos, splitSize);
            logCostTime("【GROUP_QUERY_TERM】: 当前查询billNo数量:{},查询结果数量:{},分组查询总耗时为:{}", billNos, clsTermList.size(), startTime);
            return clsTermList;
        }
        List<ClsTerm> clsTermList = termInquirer.queryClsTermsByBillNos(billNos);
        logCostTime("【GROUP_QUERY_TERM】: 非分组查询billNo数量:{},查询结果数量:{},分组查询总耗时为:{}", billNos, clsTermList == null ? 0 : clsTermList.size(), startTime);
        return clsTermList;
    }


    /**
     * 分组查询分期计划
     *
     * @param billNos 借据号
     * @return 分期计划
     */
    @Override
    public List<ClsTerm> groupQueryClsTermsByBillNosAndTermStatus(List<String> billNos, List<TermStatus> termStatus) {
        long startTime = System.currentTimeMillis();
        if (grayUtilService.isGroupQuery(GROUP_QUERY_TERM, CollectionUtils.isEmpty(billNos) ? 0 : billNos.size())) {
            int splitSize = grayUtilService.getSplitSize(GROUP_QUERY_TERM);
            List<ClsTerm> clsTermList = termGroupInquirer.groupQueryClsTermsByBillNosAndTermStatus(billNos, termStatus, splitSize);
            logCostTime("【GROUP_QUERY_TERM】: 当前查询billNo数量:{},查询结果数量:{},分组查询总耗时为:{}", billNos, clsTermList.size(), startTime);
            return clsTermList;
        }
        List<ClsTerm> clsTermList = termInquirer.queryClsTermsByBillNosAndTermStatus(billNos, termStatus);
        logCostTime("【GROUP_QUERY_TERM】: 非分组查询billNo数量:{},查询结果数量:{},分组查询总耗时为:{}", billNos, clsTermList == null ? 0 : clsTermList.size(), startTime);
        return clsTermList;
    }


    /**
     * 打印耗时
     *
     * @param format      格式化
     * @param selectList  查询条件
     * @param clsTermList 查询结果数量
     * @param startTime   开始时间
     */
    private void logCostTime(String format, List<String> selectList, int clsTermList, long startTime) {
        if (grayUtilService.logCostTime(GROUP_QUERY_TERM)) {
            log.info(format, selectList.size(), clsTermList, System.currentTimeMillis() - startTime);
        }
    }
}
