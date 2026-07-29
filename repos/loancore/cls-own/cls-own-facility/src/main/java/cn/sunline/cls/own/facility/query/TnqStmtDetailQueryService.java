package cn.sunline.cls.own.facility.query;

import cn.caijiajia.loancore.common.util.DateUtil;
import cn.sunline.cls.base.facility.aspect.executetime.ExecuteTime;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.TnqConfig;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.UidGrayUtil;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.facility.query.bo.ClsLoanInfo;
import cn.sunline.cls.own.facility.query.bo.ClsTermInfo;
import cn.sunline.cls.own.facility.query.bo.TnqStmtDetailInfo;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.own.facility.query.req.LoanInfoQueryReq;
import cn.sunline.cls.own.facility.query.resp.LoanInfoQueryResp;
import cn.sunline.cls.param.enums.RepayStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <pre>
 * 账单明细查询服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/6/27
 */
@Slf4j
@Service
public class TnqStmtDetailQueryService {

    @Autowired
    private TnqStmtDetailQueryService self;
    @Autowired
    private ClsLoanInfoQueryService clsLoanInfoQueryService;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private TermExtManager termExtManager;
    @Autowired
    private ContrInquirer contrInquirer;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    /**
     * 账单明细查询
     *
     * @param uid             用户id
     * @param contrNo         账单合同号
     * @param repayStatusList 账单状态
     * @param queryArch       是否查询归档信息
     * @return TnqStmtDetailInfo
     */
    public TnqStmtDetailInfo queryTnqStmtDetailInfo(String uid, String contrNo, List<String> repayStatusList, Boolean queryArch, List<String> stmtNoList) {
        // 参数验证
        if (StringUtils.isBlank(uid) && StringUtils.isNotBlank(contrNo)) {
            ClsLoanAcct contr = contrInquirer.findContrByContrNo(contrNo);
            if (contr != null) {
                uid = contr.getUid();
            }
        }
        if (StringUtils.isAllBlank(uid, contrNo)) {
            return null;
        }

        // 不查询归档信息
        if (queryArch != null && !queryArch) {
            return self.queryTnqStmtDetailInfo(uid, contrNo, stmtNoList);
        }

        // 指定账单状态为待还款时,不用查归档信息
        if (CollectionUtils.isNotEmpty(repayStatusList) && !repayStatusList.contains(RepayStatus.S.name())) {
            return self.queryTnqStmtDetailInfo(uid, contrNo, stmtNoList);
        }

        // 账单不包含半年前的,不用查归档信息
        final TnqConfig tnqConfig = loanCoreAppConfig.getTnqConfig();
        if (CollectionUtils.isNotEmpty(stmtNoList) && tnqConfig.getStmtDetailQueryArchDateRange() > 0) {
            final boolean existSixMonthsAgo = stmtNoList.stream().anyMatch(stmtNo -> DateUtil.isMonthsAgo(stmtNo, tnqConfig.getStmtDetailQueryArchDateRange()));
            if (!existSixMonthsAgo) {
                return self.queryTnqStmtDetailInfo(uid, contrNo, stmtNoList);
            }
        }

        // 灰度控制
        boolean shouldQueryArch = BooleanUtils.isTrue(tnqConfig.getStmtDetailQueryArch())
                && UidGrayUtil.grayV2(tnqConfig.getStmtDetailQueryArchUidPrefix(), uid);

        // 查询用户订单和分期相关信息,包含归档信息
        if (shouldQueryArch) {
            return self.queryTnqStmtDetailInfoWithArch(uid, contrNo, stmtNoList);
        }

        // 查询归档信息,但灰度未命中
        return self.queryTnqStmtDetailInfo(uid, contrNo, stmtNoList);
    }

    /**
     * 账单明细查询-聚合HBase和MySQL
     *
     * @param uid        用户id
     * @param contrNo    账单合同号
     * @param stmtNoList 账单号列表
     * @return TnqStmtDetailInfo
     */
    @ExecuteTime(name = "queryTnqStmtDetailInfo_withArch", logKey = "QUERY_STMT_DETAIL_INFO", desc = "账单明细查询-聚合HBase和MySQL")
    public TnqStmtDetailInfo queryTnqStmtDetailInfoWithArch(String uid, String contrNo, List<String> stmtNoList) {
        LoanInfoQueryReq loanInfoQueryReq = new LoanInfoQueryReq();
        loanInfoQueryReq.setUid(uid);
        loanInfoQueryReq.setQueryRange(QueryRange.T);
        LoanInfoQueryResp loanInfoQueryResp = clsLoanInfoQueryService.queryLoanInfo(loanInfoQueryReq);
        if (loanInfoQueryResp != null && CollectionUtils.isNotEmpty(loanInfoQueryResp.getClsLoanInfos())) {
            final List<ClsLoanInfo> clsLoanInfoList = loanInfoQueryResp.getClsLoanInfos();
            TnqStmtDetailInfo detailInfo = new TnqStmtDetailInfo();

            // 先过滤出匹配的 ClsLoanInfo 列表
            final List<ClsLoanInfo> filteredLoanInfos = clsLoanInfoList.stream()
                    .filter(clsLoanInfo -> clsLoanInfo.getClsLoan() != null &&
                            contrNo.equals(clsLoanInfo.getClsLoan().getLoanAcctNo()))
                    .collect(Collectors.toList());

            // 构建订单信息
            final List<ClsLoan> clsLoanList = filteredLoanInfos.stream()
                    .map(ClsLoanInfo::getClsLoan)
                    .distinct()
                    .collect(Collectors.toList());

            // 构建分期信息流
            Stream<ClsTermInfo> clsTermInfoStream = filteredLoanInfos.stream()
                    .map(ClsLoanInfo::getClsTermInfos)
                    .flatMap(Collection::stream);
            if (CollectionUtils.isNotEmpty(stmtNoList)) {
                clsTermInfoStream = clsTermInfoStream.filter(clsTermInfo -> {
                    ClsTerm term = clsTermInfo.getClsTerm();
                    return term != null && stmtNoList.contains(term.getStmtNo());
                });
            }
            final List<ClsTerm> clsTermList = clsTermInfoStream.map(ClsTermInfo::getClsTerm).sorted(Comparator.comparing(ClsTerm::getId)).distinct().collect(Collectors.toList());

            // 构建分期标签信息
            clsTermInfoStream = filteredLoanInfos.stream()
                    .map(ClsLoanInfo::getClsTermInfos)
                    .flatMap(Collection::stream);
            final List<ClsTermTag> clsTermTagList = clsTermInfoStream.map(ClsTermInfo::getClsTermTag).filter(Objects::nonNull).distinct().collect(Collectors.toList());

            // 构建分期扩展信息
            clsTermInfoStream = filteredLoanInfos.stream()
                    .map(ClsLoanInfo::getClsTermInfos)
                    .flatMap(Collection::stream);
            final List<ClsTermExt> clsTermExtList = clsTermInfoStream.map(ClsTermInfo::getClsTermExt).filter(Objects::nonNull).distinct().collect(Collectors.toList());

            detailInfo.setClsLoanList(clsLoanList)
                    .setClsTermList(clsTermList)
                    .setClsTermTagList(clsTermTagList)
                    .setClsTermExtList(clsTermExtList);
            return detailInfo;
        }
        return null;
    }

    /**
     * 账单明细查询-MySQL
     *
     * @param uid        用户id
     * @param contrNo    账单合同号
     * @param stmtNoList 账单号列表
     * @return TnqStmtDetailInfo
     */
    @ExecuteTime(name = "queryTnqStmtDetailInfo", logKey = "QUERY_STMT_DETAIL_INFO", desc = "账单明细查询-MySQL")
    public TnqStmtDetailInfo queryTnqStmtDetailInfo(String uid, String contrNo, List<String> stmtNoList) {
        // 查询订单和分期
        List<ClsLoan> clsLoanList = loanInquirer.findLoanByContrNo(contrNo);
        List<ClsTerm> clsTermList = loanInquirer.findSortedTermByContrNo(contrNo);
        if (CollectionUtils.isNotEmpty(clsTermList)) {
            TnqStmtDetailInfo detailInfo = new TnqStmtDetailInfo();
            detailInfo.setClsLoanList(clsLoanList).setClsTermList(clsTermList);
            if (CollectionUtils.isNotEmpty(stmtNoList)) {
                clsTermList = clsTermList.stream().filter(clsTerm -> stmtNoList.contains(clsTerm.getStmtNo())).collect(Collectors.toList());
            }
            // 查询分期标签和扩展信息
            List<String> uidList = clsTermList.stream().map(ClsTerm::getUid).distinct().collect(Collectors.toList());
            List<String> termIdList = clsTermList.stream().map(ClsTerm::getTermId).distinct().collect(Collectors.toList());
            List<ClsTermTag> clsTermTagList = loanInquirer.findClsTermTagByTermIds(uidList, termIdList);
            List<ClsTermExt> clsTermExtList = termExtManager.findTermExts(uid, termIdList);
            detailInfo.setClsTermTagList(clsTermTagList).setClsTermExtList(clsTermExtList);
            return detailInfo;
        }
        return null;
    }
}
