package cn.sunline.cls.own.facility.query.impl;

import cn.sunline.cls.base.facility.hbase.table.ClsTermArchInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.own.facility.query.BaseLoanInfoQueryService;
import cn.sunline.cls.own.facility.query.bo.ClsLoanInfo;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.own.facility.query.req.LoanInfoQueryReq;
import cn.sunline.cls.own.facility.query.resp.LoanInfoQueryResp;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.dbs.KD;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.sunline.cls.own.facility.query.resp.LoanInfoQueryResp.*;

/**
 * <pre>
 * 查询合同详情
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/11
 */
@Service
public class ClsLoanAcctQueryService extends BaseLoanInfoQueryService {

    @Autowired
    private UnifiedParameterFacility facility;

    @Override
    public boolean range(QueryRange range) {
        return QueryRange.C.equals(range);
    }

    @Override
    public LoanInfoQueryResp fetchData(LoanInfoQueryReq req) {
        List<ClsLoanAcct> loanContracts = this.fetchLoanContract(req);
        List<String> loanAcctNos = loanContracts.stream().map(ClsLoanAcct::getLoanAcctNo).distinct().collect(Collectors.toList());
        List<ClsLoanAcct> archLoanContracts = this.fetchArchLoanContract(req);
        archLoanContracts.stream().filter(c -> !loanAcctNos.contains(c.getLoanAcctNo())).forEach(loanContracts::add);
        List<ClsLoanInfo> clsLoanInfos = loanContracts.stream()
                .map(clsLoanAcct -> {
                    ClsLoanInfo clsLoanInfo = new ClsLoanInfo();
                    clsLoanInfo.setLoanAcctNo(clsLoanAcct.getLoanAcctNo());
                    clsLoanInfo.setClsLoanAcct(clsLoanAcct);
                    return clsLoanInfo;
                }).collect(Collectors.toList());
        return LoanInfoQueryResp.builder().clsLoanInfos(clsLoanInfos).build();
    }

    /**
     * 根据条件查询合同
     *
     * @param req
     * @return
     */
    private List<ClsLoanAcct> fetchLoanContract(LoanInfoQueryReq req) {
        BooleanBuilder bb = new BooleanBuilder();
        bb.and(qClsContract.uid.eq(req.getUid()));
        if (StringUtils.isNotBlank((req.getChannel()))) {
            bb.and(qClsContract.channel.eq(req.getChannel()));
        }
        if (CollectionUtils.isNotEmpty(req.getBusinessTypes())) {
            List<String> productGroupCds = req.getBusinessTypes().stream()
                    .map(this::queryProductGroupCd)
                    .filter(CollectionUtils::isNotEmpty)
                    .flatMap(Collection::parallelStream)
                    .distinct()
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(productGroupCds)) {
                if (CollectionUtils.isEmpty(req.getProductGroupCd())) {
                    req.setProductGroupCd(productGroupCds);
                } else {
                    req.getProductGroupCd().addAll(productGroupCds);
                }
            }
        }
        if (req.getProductGroupCd() != null && !req.getProductGroupCd().isEmpty()) {
            bb.and(qClsContract.productGroupCd.in(req.getProductGroupCd()));
        }
        List<ClsLoanAcct> clsLoanAccts = KD.jpaQueryFactory(clsEm).select(qClsContract).from(qClsContract).where(bb).fetch();
        return CollectionUtils.isEmpty(clsLoanAccts) ? Lists.newArrayList() : clsLoanAccts;
    }

    /**
     * 获取归档合同
     *
     * @param req
     * @return
     */
    public List<ClsLoanAcct> fetchArchLoanContract(LoanInfoQueryReq req) {
        String uid = req.getUid();
        if (super.isArchUser(uid)) {
            List<String> productGroupCds = req.getProductGroupCd();
            if (CollectionUtils.isNotEmpty(productGroupCds)) {
                long count = productGroupCds.stream()
                        .filter(productGroupCd -> {
                            ProductGroup productGroup = facility.retrieveParameterObject(productGroupCd, ProductGroup.class);
                            return productGroup == null || ProductGroupType.D.equals(productGroup.getProductGroupType());
                        })
                        .distinct().count();
                if (count <= 0) {
                    return Lists.newArrayList();
                }
            }
            List<ClsTermArchInfo> clsTermArchInfos = hbaseService.getByColumn(ClsTermArchInfo.FAMILY, ClsTermArchInfo.UID_COULUM, uid, loanCoreAppConfig.getHbaseConfig().getDefaultUidQuerySize(), ClsTermArchInfo.class);
            if (CollectionUtils.isNotEmpty(clsTermArchInfos)) {
                Map<String, List<ClsTermArchInfo>> clsTermArchInfoMap = clsTermArchInfos.stream().collect(Collectors.groupingBy(ClsTermArchInfo::getBillNo));
                List<ClsTermArchInfo> clsTermArchInfoGroups = clsTermArchInfoMap.values().stream()
                        .filter(CollectionUtils::isNotEmpty).map(it -> it.get(0)).collect(Collectors.toList());
                return clsTermArchInfoGroups.stream()
                        .filter(info -> StringUtils.isBlank((req.getChannel())) || req.getChannel().equals(info.getClsLoanAcct().getChannel()))
                        .filter(info -> CollectionUtils.isEmpty(req.getProductGroupCd()) || req.getProductGroupCd().contains(info.getClsLoanAcct().getProductGroupCd()))
                        .map(ClsTermArchInfo::getClsLoanAcct)
                        .collect(Collectors.toList());
            }
        }
        return Lists.newArrayList();
    }
}
