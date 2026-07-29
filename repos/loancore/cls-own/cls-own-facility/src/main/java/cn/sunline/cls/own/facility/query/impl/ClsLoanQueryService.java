package cn.sunline.cls.own.facility.query.impl;

import cn.sunline.cls.base.facility.hbase.table.ClsTermArchInfo;
import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.facility.query.BaseLoanInfoQueryService;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.own.facility.query.req.LoanInfoQueryReq;
import cn.sunline.cls.own.facility.query.bo.ClsLoanInfo;
import cn.sunline.cls.own.facility.query.bo.ClsTermInfo;
import cn.sunline.cls.own.facility.query.resp.LoanInfoQueryResp;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.LoanStatus;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * <pre>
 * 查询订单数据
 * </pre>
 * Created by wangtaotao on 2022/2/11.
 */
@Service
public class ClsLoanQueryService extends BaseLoanInfoQueryService {

    @Override
    public boolean range(QueryRange range) {
        return QueryRange.L.equals(range) || QueryRange.T.equals(range) || QueryRange.B.equals(range);
    }

    @Override
    public LoanInfoQueryResp fetchData(LoanInfoQueryReq req) {
        List<ClsLoanInfo> clsLoanInfos = Lists.newArrayList();
        // 加载放款失败或放款中订单数据
        List<ClsLoanReg> loanRegs = this.fetchClsLoanReg(req);
        if (CollectionUtils.isNotEmpty(loanRegs)) {
            Set<String> uids = loanRegs.stream().map(ClsLoanReg::getUid).collect(Collectors.toSet());
            List<String> loanAcctNos = loanRegs.stream().map(ClsLoanReg::getLoanAcctNo).distinct().collect(Collectors.toList());
            Map<String, ClsLoanDef> clsLoanDefMap = loanInquirer.findloanDefMapByLoanReg(uids, loanRegs);
            Map<String, ClsLoanAcct> clsLoanAcctMap = loanInquirer.findClsLoanAcctByNo(loanAcctNos);
            Map<String, ClsLoanReg> clsLoanRegMap = loanRegs.stream().collect(Collectors.toMap(ClsLoanReg::getBillNo, clsLoanReg -> clsLoanReg));
            loanRegs.stream().map(ClsLoanReg::getBillNo).distinct().forEach(billNo -> {
                ClsLoanInfo clsLoanInfo = new ClsLoanInfo();
                clsLoanInfo.setBillNo(billNo);
                clsLoanInfo.setLoanAcctNo(MapUtil.getOptional(billNo,clsLoanRegMap).map(ClsLoanReg::getLoanAcctNo).orElse(null));
                clsLoanInfo.setCusOrderNo(clsLoanRegMap.get(billNo).getCusOrderNo());
                clsLoanInfo.setClsLoanReg(clsLoanRegMap.get(billNo));
                clsLoanInfo.setClsLoanDef(clsLoanDefMap.get(billNo));
                clsLoanInfo.setClsLoanAcct(clsLoanAcctMap.get(clsLoanInfo.getLoanAcctNo()));
                clsLoanInfos.add(clsLoanInfo);
            });
        }
        // 加载放款成功订单数据
        QueryRange range = req.getQueryRange();
        List<ClsLoan> clsLoans = this.fetchClsLoan(req);
        if (CollectionUtils.isNotEmpty(clsLoans)) {
            // 加载订单数据
            List<String> billNos = clsLoans.stream().map(ClsLoan::getBillNo).distinct().collect(Collectors.toList());
            List<String> loanAcctNos = clsLoans.stream().map(ClsLoan::getLoanAcctNo).distinct().collect(Collectors.toList());
            Map<String, ClsLoanTag> clsLoanTagMap = loanInquirer.findClsLoanTagByBillNos(billNos);
            Map<String, ClsLoanExt> clsLoanExtMap = loanInquirer.findClsLoanExtByBillNos(billNos);
            Map<String, ClsLoanReg> clsLoanRegMap = loanInquirer.findClsLoanRegByBillNos(billNos);
            Map<String, ClsLoanAcct> clsLoanAcctMap = loanInquirer.findClsLoanAcctByNo(loanAcctNos);
            Map<String, ClsLoan> clsLoanMap = clsLoans.stream().collect(Collectors.toMap(ClsLoan::getBillNo, clsLoan -> clsLoan));
            Map<String, List<ClsTerm>> clsTermMap = Maps.newHashMap();
            Map<String, ClsTermTag> clsTermTagMap = Maps.newHashMap();
            Map<String, ClsTermExt> clsTermExtMap = Maps.newHashMap();
            if (range.queryPlan()) {
                clsTermMap = clsTermQueryService.queryTermMapByBillNos(clsLoans);
                clsTermTagMap = loanInquirer.findClsTermTagByBillNos(billNos);
                clsTermExtMap = loanInquirer.findClsTermExtByBillNos(billNos);
            }
            for (String billNo : billNos) {
                ClsLoanInfo clsLoanInfo = new ClsLoanInfo();
                clsLoanInfo.setBillNo(billNo);
                clsLoanInfo.setLoanAcctNo(MapUtil.getOptional(billNo,clsLoanMap).map(ClsLoan::getLoanAcctNo).orElse(null));
                clsLoanInfo.setCusOrderNo(MapUtil.getOptional(billNo,clsLoanMap).map(ClsLoan::getCusOrderNo).orElse(null));
                clsLoanInfo.setClsLoan(clsLoanMap.get(billNo));
                clsLoanInfo.setClsLoanReg(clsLoanRegMap.get(billNo));
                clsLoanInfo.setClsLoanTag(clsLoanTagMap.get(billNo));
                clsLoanInfo.setClsLoanExt(clsLoanExtMap.get(billNo));
                clsLoanInfo.setClsLoanAcct(clsLoanAcctMap.get(clsLoanInfo.getLoanAcctNo()));
                if (range.queryPlan() && clsTermMap.containsKey(billNo)) {
                    List<ClsTermInfo> clsTermInfos = Lists.newArrayList();
                    List<ClsTerm> clsTerms = clsTermMap.get(billNo);
                    for (ClsTerm clsTerm : clsTerms) {
                        String termId = clsTerm.getTermId();
                        ClsTermInfo clsTermInfo = new ClsTermInfo();
                        clsTermInfo.setTermId(termId);
                        clsTermInfo.setBillNo(billNo);
                        clsTermInfo.setClsTerm(clsTerm);
                        clsTermInfo.setClsTermTag(clsTermTagMap.get(billNo + termId));
                        clsTermInfo.setClsTermExt(clsTermExtMap.get(billNo + termId));
                        clsTermInfos.add(clsTermInfo);
                    }
                    clsLoanInfo.setClsTermInfos(clsTermInfos);
                }
                clsLoanInfos.add(clsLoanInfo);
            }
        }

        // 加载归档订单数据
        List<ClsTermArchInfo> clsTermArchInfos = this.fetchLoanArchData(req, clsLoanInfos);
        List<String> billNosInDb = clsLoanInfos.stream().map(ClsLoanInfo::getBillNo).distinct().collect(Collectors.toList());
        Map<String, List<ClsTermArchInfo>> clsTermArchMap = clsTermArchInfos.stream().filter(arch -> !billNosInDb.contains(arch.getBillNo())).collect(Collectors.groupingBy(ClsTermArchInfo::getBillNo));
        for (Map.Entry<String, List<ClsTermArchInfo>> entry : clsTermArchMap.entrySet()) {
            String billNo = entry.getKey();
            ClsLoan clsLoan = entry.getValue().stream().findFirst().map(ClsTermArchInfo::getClsLoan).orElse(null);
            ClsLoanAcct clsLoanAcct = entry.getValue().stream().findFirst().map(ClsTermArchInfo::getClsLoanAcct).orElse(null);
            ClsLoanReg clsLoanReg = entry.getValue().stream().findFirst().map(ClsTermArchInfo::getClsLoanReg).orElse(null);
            ClsLoanDef clsLoanDef = entry.getValue().stream().findFirst().map(ClsTermArchInfo::getClsLoanDef).orElse(null);
            ClsLoanTag clsLoanTag = entry.getValue().stream().findFirst().map(ClsTermArchInfo::getClsLoanTag).orElse(null);
            ClsLoanExt clsLoanExt = entry.getValue().stream().findFirst().map(ClsTermArchInfo::getClsLoanExt).orElse(null);
            ClsLoanInfo clsLoanInfo = new ClsLoanInfo();
            clsLoanInfo.setBillNo(billNo);
            clsLoanInfo.setLoanAcctNo(Optional.ofNullable(clsLoan).map(ClsLoan::getLoanAcctNo).orElse(null));
            clsLoanInfo.setCusOrderNo(Optional.ofNullable(clsLoan).map(ClsLoan::getCusOrderNo).orElse(null));
            clsLoanInfo.setClsLoan(clsLoan);
            clsLoanInfo.setClsLoanReg(clsLoanReg);
            clsLoanInfo.setClsLoanDef(clsLoanDef);
            clsLoanInfo.setClsLoanAcct(clsLoanAcct);
            clsLoanInfo.setClsLoanTag(clsLoanTag);
            clsLoanInfo.setClsLoanExt(clsLoanExt);
            if (range.queryPlan()) {
                List<ClsTermInfo> clsTermInfos = Lists.newArrayList();
                List<ClsTermArchInfo> termArchInfos = entry.getValue();
                for (ClsTermArchInfo termArchInfo : termArchInfos) {
                    ClsTermInfo clsTermInfo = new ClsTermInfo();
                    clsTermInfo.setTermId(termArchInfo.getTermId());
                    clsTermInfo.setBillNo(termArchInfo.getBillNo());
                    clsTermInfo.setClsTerm(termArchInfo.getClsTerm());
                    clsTermInfo.setClsTermTag(termArchInfo.getClsTermTag());
                    clsTermInfo.setClsTermExt(termArchInfo.getClsTermExt());
                    clsTermInfos.add(clsTermInfo);
                }
                clsLoanInfo.setClsTermInfos(clsTermInfos);
            }
            clsLoanInfo.setIsHbaseSource(true);
            clsLoanInfos.add(clsLoanInfo);
        }
        return LoanInfoQueryResp.builder().loanCount(clsLoanInfos.size()).clsLoanInfos(clsLoanInfos).build();
    }

    /**
     * 查询hbase归档数据
     *
     * @param req
     * @param clsLoanInfos
     * @return
     */
    private List<ClsTermArchInfo> fetchLoanArchData(LoanInfoQueryReq req, List<ClsLoanInfo> clsLoanInfos) {
        List<ClsTermArchInfo> clsTermArchInfos = this.fetchHbaseData(req, clsLoanInfos);
        return clsTermArchInfos.stream()
                .filter(arch -> CollectionUtils.isEmpty(req.getBanks()) || req.getBanks().contains(arch.getClsLoan().getBank()))
                .filter(arch -> CollectionUtils.isEmpty(req.getBusinessTypes()) || req.getBusinessTypes().contains(arch.getClsLoan().getBusinessType()))
                .filter(arch -> CollectionUtils.isEmpty(req.getStatuses()) || req.getStatuses().contains(arch.getClsLoan().getLoanStatus().name()))
                .filter(arch -> StringUtils.isBlank(req.getExBizOrderId()) || req.getExBizOrderId().equals(arch.getClsLoan().getExBizOrderId()))
                .filter(arch -> StringUtils.isBlank(req.getChannel()) || req.getChannel().equals(arch.getClsLoan().getChannel()))
                .collect(Collectors.toList());
    }

    /**
     * 查询hbase归档数据
     *
     * @param req
     * @param clsLoanInfos
     * @return
     */
    private List<ClsTermArchInfo> fetchHbaseData(LoanInfoQueryReq req, List<ClsLoanInfo> clsLoanInfos) {
        List<ClsTermArchInfo> clsTermArchInfos = Lists.newArrayList();
        String uid = req.getUid();
        // 用户不在灰度中不查hbase
        if (StringUtils.isNotBlank(uid) && !isArchUser(uid)) {
            return clsTermArchInfos;
        }
        // 没查结清状态不查hbase
        List<LoanStatus> loanStatuses = this.changeTypeLoanStatus(req.getStatuses());
        boolean match = loanStatuses.stream().anyMatch(LoanStatus::isEnd);
        if (CollectionUtils.isNotEmpty(loanStatuses) && !match) {
            return clsTermArchInfos;
        }
        List<String> reqBillNos = req.getBillNos();
        if (CollectionUtils.isNotEmpty(reqBillNos)) {
            List<String> billNosInDb = clsLoanInfos.stream().map(ClsLoanInfo::getBillNo).distinct().collect(Collectors.toList());
            List<String> unFetchBillNos = reqBillNos.stream().filter(b -> !billNosInDb.contains(b)).distinct().collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(unFetchBillNos)) {
                return hbaseService.getByColumns(ClsTermArchInfo.FAMILY, ClsTermArchInfo.BILL_COULUM, unFetchBillNos, loanCoreAppConfig.getHbaseConfig().getDefaultColumnQuerySize(), ClsTermArchInfo.class);
            }
            return clsTermArchInfos;
        }
        List<String> reqCusOrderNos = req.getCusOrderNos();
        if (CollectionUtils.isNotEmpty(reqCusOrderNos)) {
            List<String> cusOrderNosInDb = clsLoanInfos.stream().map(ClsLoanInfo::getCusOrderNo).distinct().collect(Collectors.toList());
            List<String> unFetchCusOrderNos = reqCusOrderNos.stream().filter(b -> !cusOrderNosInDb.contains(b)).distinct().collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(unFetchCusOrderNos)) {
                return hbaseService.getByColumns(ClsTermArchInfo.FAMILY, ClsTermArchInfo.CUS_ORDER_NO_COULUM, unFetchCusOrderNos, loanCoreAppConfig.getHbaseConfig().getDefaultColumnQuerySize(), ClsTermArchInfo.class);
            }
            return clsTermArchInfos;
        }

        if (StringUtils.isNotBlank(uid)) {
            return hbaseService.getByColumn(ClsTermArchInfo.FAMILY, ClsTermArchInfo.UID_COULUM, uid, loanCoreAppConfig.getHbaseConfig().getDefaultUidQuerySize(), ClsTermArchInfo.class);
        }
        return clsTermArchInfos;
    }

    /**
     * 根据条件查询loan
     *
     * @param req
     * @return
     */
    private List<ClsLoan> fetchClsLoan(LoanInfoQueryReq req) {
        BooleanBuilder expression = new BooleanBuilder();
        if (StringUtils.isNotBlank((req.getUid()))) {
            expression.and(qClsLoan.uid.eq(req.getUid()));
        }
        if (CollectionUtils.isNotEmpty(req.getBusinessTypes())) {
            expression.and(qClsLoan.businessType.in(req.getBusinessTypes()));
        }
        if (CollectionUtils.isNotEmpty(req.getBillNos())) {
            expression.and(qClsLoan.billNo.in(req.getBillNos()));
        }
        if (CollectionUtils.isNotEmpty(req.getCusOrderNos())) {
            expression.and(qClsLoan.cusOrderNo.in(req.getCusOrderNos()));
        }
        if (CollectionUtils.isNotEmpty(req.getBanks())) {
            expression.and(qClsLoan.bank.in(req.getBanks()));
        }
        if (StringUtils.isNotBlank((req.getExBizOrderId()))) {
            expression.and(qClsLoan.exBizOrderId.eq(req.getExBizOrderId()));
        }
        if (StringUtils.isNotBlank((req.getChannel()))) {
            expression.and(qClsLoan.channel.eq(req.getChannel()));
        }
        if (CollectionUtils.isNotEmpty(req.getStatuses())) {
            List<LoanStatus> loanStatuses = this.changeTypeLoanStatus(req.getStatuses());
            expression.and(qClsLoan.loanStatus.in(loanStatuses));
        }
        return new JPAQueryFactory(clsEm).select(qClsLoan).from(qClsLoan).where(expression).fetch();
    }

    /**
     * 根据条件查询loanReg
     *
     * @param req
     * @return
     */
    private List<ClsLoanReg> fetchClsLoanReg(LoanInfoQueryReq req) {
        BooleanBuilder expressionLoanReg = new BooleanBuilder();
        if (StringUtils.isNotBlank((req.getUid()))) {
            expressionLoanReg.and(qClsLoanReg.uid.eq(req.getUid()));
        }
        if (CollectionUtils.isNotEmpty(req.getBillNos())) {
            expressionLoanReg.and(qClsLoanReg.billNo.in(req.getBillNos()));
        }
        if (CollectionUtils.isNotEmpty(req.getCusOrderNos())) {
            expressionLoanReg.and(qClsLoanReg.cusOrderNo.in(req.getCusOrderNos()));
        }
        if (CollectionUtils.isNotEmpty(req.getBanks())) {
            expressionLoanReg.and(qClsLoanReg.bank.in(req.getBanks()));
        }
        if (StringUtils.isNotBlank((req.getExBizOrderId()))) {
            expressionLoanReg.and(qClsLoanReg.exBizOrderId.eq(req.getExBizOrderId()));
        }
        if (CollectionUtils.isNotEmpty(req.getBusinessTypes())) {
            expressionLoanReg.and(qClsLoanReg.businessType.in(req.getBusinessTypes()));
        }
        if (StringUtils.isNotBlank((req.getChannel()))) {
            expressionLoanReg.and(qClsLoanReg.channel.eq(req.getChannel()));
        }
        if (CollectionUtils.isNotEmpty(req.getStatuses())) {
            List<LoanRegStatus> loanRegStatuses = this.changeTypeLoanRegStatus(req.getStatuses());
            expressionLoanReg.and(qClsLoanReg.loanRegStatus.in(loanRegStatuses));
        } else {
            //没有查询条件，默认查询LoanReg的F（失败）、P（处理中状态时的数量
            expressionLoanReg.and(qClsLoanReg.loanRegStatus.in(LoanRegStatus.F, LoanRegStatus.P));
        }
        expressionLoanReg.and(qClsLoanReg.loanAction.eq(LoanAction.A));
        return new JPAQueryFactory(clsEm)
                .select(qClsLoanReg).from(qClsLoanReg)
                .where(expressionLoanReg)
                .fetch();
    }


}
