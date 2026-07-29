package cn.sunline.cls.own.facility.query;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductGroupItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.hbase.HbaseService;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.arch.ClsTermQueryService;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QLoanArchUser;
import cn.sunline.cls.own.facility.query.constant.QueryRange;
import cn.sunline.cls.own.facility.query.req.LoanInfoQueryReq;
import cn.sunline.cls.own.facility.query.resp.LoanInfoQueryResp;
import cn.sunline.cls.param.enums.*;
import com.google.common.collect.Lists;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 核心数据查询服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/11
 */
public abstract class BaseLoanInfoQueryService {

    public Logger logger = LoggerFactory.getLogger(getClass());

    @PersistenceContext(unitName = "default")
    protected EntityManager clsEm;
    @Autowired
    protected ProductMappingService productMappingService;
    @Autowired
    protected AssetAccountClient assetAccountClient;
    @Autowired
    protected HbaseService hbaseService;
    @Autowired
    protected LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    protected LoanInquirer loanInquirer;
    @Autowired
    protected ClsTermQueryService clsTermQueryService;

    protected QClsLoan qClsLoan = QClsLoan.clsLoan;
    protected QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
    protected QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

    /**
     * 查询范围
     * @return
     */
    public abstract boolean range(QueryRange range);

    /**
     * 获取数据
     * @return
     */
    public abstract LoanInfoQueryResp fetchData(LoanInfoQueryReq req);

    /**
     * 判断uid是否在灰度迁移中
     *
     * @param uid
     * @return
     */
    protected boolean isArchUser(String uid) {
        if (StringUtils.isBlank(uid)) {
            return true;
        }
        QLoanArchUser qLoanArchUser = QLoanArchUser.loanArchUser;
        return CollectionUtils.isNotEmpty(new JPAQueryFactory(clsEm)
                .select(qLoanArchUser).from(qLoanArchUser)
                .where(qLoanArchUser.uid.eq(uid), qLoanArchUser.archStatus.eq(ArchUserStatus.SYNC.name()))
                .fetch());
    }

    /**
     * 将请求体中的部分字段转化为LoanStatus
     *
     * @param statusList
     * @return
     */
    protected List<LoanStatus> changeTypeLoanStatus(List<String> statusList) {
        List<LoanStatus> loanStatuses = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(statusList)) {
            statusList.forEach(s -> {
                if (EnumUtils.isValidEnum(LoanStatus.class, s)) {
                    LoanStatus loanStatus = LoanStatus.valueOf(s);
                    loanStatuses.add(loanStatus);
                }
            });
        }
        return loanStatuses.stream().distinct().collect(Collectors.toList());
    }

    /**
     * 将请求体中的部分字段转化为LoanRegStatus
     *
     * @param statusList
     * @return
     */
    protected List<LoanRegStatus> changeTypeLoanRegStatus(List<String> statusList) {
        List<LoanRegStatus> loanRegStatuses = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(statusList)) {
            statusList.forEach(s -> {
                if (LoanStatusEnum.F.getLoanStatus().equals(s) || LoanStatusEnum.P.getLoanStatus().equals(s)) {
                    LoanRegStatus loanRegStatus = LoanRegStatus.valueOf(s);
                    loanRegStatuses.add(loanRegStatus);
                }
            });
        }
        return loanRegStatuses.stream().distinct().collect(Collectors.toList());
    }

    /**
     * 合同查询兼容产品组
     *
     * @param businessType
     * @return
     */
    protected List<String> queryProductGroupCd(String businessType) {
        List<String> productGroupCds = Lists.newArrayList();
        try {
            PFProductGroupItem pfProductGroupItem = assetAccountClient.queryProductGroupCd(businessType);
            Optional.ofNullable(pfProductGroupItem).ifPresent(productGroupItem -> {
                if (ProductGroupType.D.name().equals(productGroupItem.getProductGroupType())) {
                    try {
                        Optional.ofNullable(productGroupItem.getProductGroupCd()).filter(StringUtils::isNotBlank).ifPresent(productGroupCds::add);
                        Optional<ProductGroupMapping> productGroupMappingOptional = Optional.ofNullable(productMappingService.mapProductGroup(businessType));
                        productGroupMappingOptional.ifPresent(productGroupMapping -> productGroupCds.add(productGroupMapping.getProductGroup()));
                    } catch (Exception e) {
                        logger.warn(String.format("fetch ProductConfig error by %s", businessType), e);
                        productGroupCds.clear();
                    }
                }
            });
        } catch (Exception e) {
            logger.warn(String.format("fetch ProductConfig error by assetAccount %s", businessType), e);
            productGroupCds.clear();
        }
        return productGroupCds;
    }
}
