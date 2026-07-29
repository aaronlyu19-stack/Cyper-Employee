package cn.sunline.cls.own.facility.query.impl;

import cn.sunline.cls.base.facility.hbase.table.ClsTermArchInfo;
import cn.sunline.cls.base.service.tnq.contract.TNQContractConstants;
import cn.sunline.cls.own.facility.query.BaseLoanInfoQueryService;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.own.facility.query.req.LoanInfoQueryReq;
import cn.sunline.cls.own.facility.query.resp.LoanInfoQueryResp;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.LoanStatus;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 查询订单数据条数
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/11
 */
@Service
public class ClsLoanCountQueryService extends BaseLoanInfoQueryService {

    @Override
    public boolean range(QueryRange range) {
        return QueryRange.LC.equals(range);
    }

    @Override
    public LoanInfoQueryResp fetchData(LoanInfoQueryReq req) {
        List<String> billNos = this.fetchLoanCount(req);
        if (!TNQContractConstants.QUERY_LOAN_COUNT.equals(req.getExtendField())) {
            List<String> regBillNos = this.fetchClsLoanRegCount(req);
            billNos.addAll(regBillNos);
        }
        List<String> archBillNos = this.fetchArchLoanCount(req, billNos);
        billNos.addAll(archBillNos);
        return LoanInfoQueryResp.builder().loanCount(billNos.stream().distinct().count()).build();
    }

    /**
     * 根据条件查询loanReg
     *
     * @param req
     * @return
     */
    public List<String> fetchClsLoanRegCount(LoanInfoQueryReq req) {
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
        return new JPAQueryFactory(clsEm)
                .select(qClsLoanReg.billNo).from(qClsLoanReg)
                .where(expressionLoanReg)
                .fetch();
    }

    /**
     * 获取订单条数
     *
     * @param req
     * @return
     */
    private List<String> fetchLoanCount(LoanInfoQueryReq req) {
        BooleanBuilder bb = new BooleanBuilder();
        if (StringUtils.isNotBlank(req.getUid())) {
            bb.and(qClsLoan.uid.eq(req.getUid()));
        }
        if (!org.springframework.util.CollectionUtils.isEmpty(req.getBusinessTypes())) {
            bb.and(qClsLoan.businessType.in(req.getBusinessTypes()));
        }
        if (req.getBillNos() != null && !req.getBillNos().isEmpty()) {
            bb.and(qClsLoan.billNo.in(req.getBillNos()));
        }
        if (req.getCusOrderNos() != null && !req.getCusOrderNos().isEmpty()) {
            bb.and(qClsLoan.cusOrderNo.in(req.getCusOrderNos()));
        }
        if (req.getBanks() != null && !req.getBanks().isEmpty()) {
            bb.and(qClsLoan.bank.in(req.getBanks()));
        }
        if (StringUtils.isNotBlank((req.getExBizOrderId()))) {
            bb.and(qClsLoan.exBizOrderId.eq(req.getExBizOrderId()));
        }
        if (!org.springframework.util.CollectionUtils.isEmpty(req.getBusinessTypes())) {
            bb.and(qClsLoan.businessType.in(req.getBusinessTypes()));
        }
        if (StringUtils.isNotBlank((req.getChannel()))) {
            bb.and(qClsLoan.channel.eq(req.getChannel()));
        }
        if (CollectionUtils.isNotEmpty(req.getStatuses())) {
            List<LoanStatus> loanStatuses = this.changeTypeLoanStatus(req.getStatuses());
            bb.and(qClsLoan.loanStatus.in(loanStatuses));
        }
        return new JPAQueryFactory(clsEm).select(qClsLoan.billNo).from(qClsLoan).where(bb).fetch();
    }

    /**
     * 获取订单条数
     *
     * @param req
     * @return
     */
    private List<String> fetchArchLoanCount(LoanInfoQueryReq req, List<String> billNosInDb) {
        String uid = req.getUid();
        if (super.isArchUser(uid)) {
            // 没查结清状态不查hbase
            List<LoanStatus> loanStatuses = this.changeTypeLoanStatus(req.getStatuses());
            boolean match = loanStatuses.stream().anyMatch(LoanStatus::isEnd);
            if (CollectionUtils.isNotEmpty(loanStatuses) && !match) {
                return Lists.newArrayList();
            }
            List<String> reqBillNos = req.getBillNos();
            if (CollectionUtils.isNotEmpty(reqBillNos)) {
                List<String> unFetchBillNos = reqBillNos.stream().filter(b -> !billNosInDb.contains(b)).distinct().collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(unFetchBillNos)) {
                    List<ClsTermArchInfo> clsTermArchInfos = hbaseService.getByColumns(ClsTermArchInfo.FAMILY, ClsTermArchInfo.BILL_COULUM, unFetchBillNos, loanCoreAppConfig.getHbaseConfig().getDefaultColumnQuerySize(), ClsTermArchInfo.class);
                    return filterArchData(req, clsTermArchInfos);
                }
                return Lists.newArrayList();
            }
            List<String> reqCusOrderNos = req.getCusOrderNos();
            if (CollectionUtils.isNotEmpty(reqCusOrderNos)) {
                List<ClsTermArchInfo> clsTermArchInfos = hbaseService.getByColumns(ClsTermArchInfo.FAMILY, ClsTermArchInfo.CUS_ORDER_NO_COULUM, reqCusOrderNos, loanCoreAppConfig.getHbaseConfig().getDefaultColumnQuerySize(), ClsTermArchInfo.class);
                return filterArchData(req, clsTermArchInfos);
            }
            if (StringUtils.isNotBlank(uid)) {
                List<ClsTermArchInfo> clsTermArchInfos = hbaseService.getByColumn(ClsTermArchInfo.FAMILY, ClsTermArchInfo.UID_COULUM, uid, loanCoreAppConfig.getHbaseConfig().getDefaultUidQuerySize(), ClsTermArchInfo.class);
                return filterArchData(req, clsTermArchInfos);
            }
        }
        return Lists.newArrayList();
    }

    private List<String> filterArchData(LoanInfoQueryReq req, List<ClsTermArchInfo> clsTermArchInfos) {
        if (CollectionUtils.isNotEmpty(clsTermArchInfos)) {
            return clsTermArchInfos.stream()
                    .filter(info -> CollectionUtils.isEmpty(req.getBusinessTypes()) || req.getBusinessTypes().contains(info.getClsLoan().getBusinessType()))
                    .filter(info -> CollectionUtils.isEmpty(req.getStatuses()) || req.getStatuses().contains(info.getClsLoan().getLoanStatus().name()))
                    .map(ClsTermArchInfo::getBillNo).distinct().collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }
}
