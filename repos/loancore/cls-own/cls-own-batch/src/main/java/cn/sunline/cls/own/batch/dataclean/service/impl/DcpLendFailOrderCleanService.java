package cn.sunline.cls.own.batch.dataclean.service.impl;

import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.own.batch.dataclean.service.BaseDataCleanService;
import cn.sunline.cls.own.batch.dataclean.vo.DataCleanExternalData;
import cn.sunline.cls.own.batch.dataclean.vo.DcpLendFailOrderCleanContext;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.google.common.collect.Lists;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还享花放款失败订单历史数据清理任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/5/29
 */
@Service
public class DcpLendFailOrderCleanService extends BaseDataCleanService<ClsLoanReg, DcpLendFailOrderCleanContext> {

    /**
     * 初始化日志记录器，使用SLF4J框架记录当前类的日志信息。
     * 这行代码会在类实例化时创建一个Logger对象，该对象与当前类相关联，
     * 用于在类的方法中记录日志，包括调试、信息、警告和错误等日志级别。
     */
    public Logger log = LoggerFactory.getLogger(getClass());

    private QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
    private QClsLoanDef qClsLoanDef = QClsLoanDef.clsLoanDef;
    private QClsOrder qClsOrder = QClsOrder.clsOrder;

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private UnifiedParameterFacility facility;


    /**
     * 查询需要进行数据清理的贷款注册信息。
     *
     * @param dataCleanExternalData 包含数据清理的外部参数数据对象，如起始ID、偏移量、保留时长、分片项和分片总数等。
     * @return 返回一个贷款注册信息列表，如果无数据则返回null。
     */
    @Override
    public List<ClsLoanReg> queryDataClean(DataCleanExternalData dataCleanExternalData) {
        // 从外部数据对象中解析或设置默认值 for 查询参数
        long idStart = Optional.ofNullable(dataCleanExternalData.getIdStart()).orElse(0L);
        final long offset = Optional.ofNullable(dataCleanExternalData.getOffset()).orElse(100000L);
        final Integer retentionDuration = Optional.ofNullable(dataCleanExternalData.getRetentionDuration()).orElse(60);
        final Integer limit = Optional.ofNullable(dataCleanExternalData.getLimit()).orElse(500);
        final Long shardingItem = Optional.ofNullable(dataCleanExternalData.getShardingItem()).map(Integer::longValue).orElse(0L);
        final Long shardingTotal = Optional.ofNullable(dataCleanExternalData.getShardingTotal()).map(Integer::longValue).orElse(1L);

        // 计算数据清理的截止日期
        final Date deadLine = Date.from(LocalDate.now().minusDays(retentionDuration).atStartOfDay(ZoneId.systemDefault()).toInstant());
        // 查询数据库中最大的贷款注册ID
        final long max = Optional.ofNullable(dataCleanExternalData.getIdMax())
                .orElse(Optional.ofNullable(new JPAQueryFactory(clsEm).select(qClsLoanReg.id.max()).from(qClsLoanReg).fetchOne()).orElse(0L));
        // 查询账单制产品组代码
        final List<String> productGroupCds = this.queryProductGroupCds();

        do {
            // 执行查询，并返回符合条件的贷款注册信息列表
            final List<ClsLoanReg> clsLoanRegs = this.queryClsLoanRegList(deadLine, shardingItem, shardingTotal, idStart, offset, limit, productGroupCds);
            // 如果查询结果非空，则返回查询结果
            if (CollectionUtils.isNotEmpty(clsLoanRegs)) {
                return clsLoanRegs;
            }
            // 更新起始ID，为下一次查询做准备
            idStart += offset;
        } while (idStart < max);

        // 如果查询不到任何数据，返回null
        return null;
    }


    /**
     * 将ClsLoanReg对象转换为DcpLendFailOrderCleanContext对象。
     *
     * @param clsLoanReg ClsLoanReg对象，包含贷款注册的相关信息。
     * @return 返回转换后的DcpLendFailOrderCleanContext对象，包含贷款失败订单清理的上下文信息。
     */
    @Override
    public DcpLendFailOrderCleanContext convertContext(ClsLoanReg clsLoanReg) {
        DcpLendFailOrderCleanContext context = new DcpLendFailOrderCleanContext();
        context.setBillNo(clsLoanReg.getBillNo());
        context.setLoanRegId(clsLoanReg.getLoanRegId());
        context.setExBizOrderId(clsLoanReg.getExBizOrderId());
        context.setProductGroupCd(clsLoanReg.getProductGroupCd());
        return context;
    }

    /**
     * 处理数据清洗过程，用于清理DcpLendFailOrder的订单数据。
     *
     * @param dcpLendFailOrderCleanContext 包含需要清理的订单信息的上下文对象。
     *                                     该对象应包含贷款注册ID、账单号、外部业务订单ID等关键信息。
     *                                     通过这些信息，定位并删除相应的贷款注册记录、贷款定义记录和订单记录。
     */
    @Override
    public void processDataClean(DcpLendFailOrderCleanContext dcpLendFailOrderCleanContext) {
        baseTxService.accept(dcpLendFailOrderCleanContext, context -> {
            log.info("start dcpLendFailOrderClean billNo {} extBizOrderId {} loanRegId {} productGroupCd {}", context.getBillNo(), context.getExBizOrderId(), context.getLoanRegId(), context.getProductGroupCd());
            // 删除指定贷款注册ID、产品组代码为"DCP_GROUP"、状态为失败的贷款注册记录。
            new JPAQueryFactory(clsEm).delete(qClsLoanReg).where(qClsLoanReg.loanRegId.eq(context.getLoanRegId()),
                    qClsLoanReg.productGroupCd.eq(context.getProductGroupCd()),
                    qClsLoanReg.loanRegStatus.eq(LoanRegStatus.F)
            ).execute();

            // 删除指定贷款注册ID、产品组代码为"DCP_GROUP"的贷款定义记录。
            new JPAQueryFactory(clsEm).delete(qClsLoanDef).where(qClsLoanDef.loanRegId.eq(context.getLoanRegId()),
                    qClsLoanDef.productGroupCd.eq(context.getProductGroupCd())
            ).execute();

            // 删除指定账单号、外部业务订单ID、订单状态为失败、订单类型为退出的订单记录。
            new JPAQueryFactory(clsEm).delete(qClsOrder).where(qClsOrder.billNo.eq(context.getBillNo()),
                    qClsOrder.extBizOrderId.eq(context.getExBizOrderId()),
                    qClsOrder.orderStatus.eq(OrderStatus.F),
                    qClsOrder.orderType.eq(OrderType.WITHDRAW)
            ).execute();
        });
    }

    /**
     * 查询特定条件下的贷款注册列表。
     *
     * @param deadLine        查询截止日期，即更新时间小于等于该日期的记录。
     * @param shardingItem    分片项，用于数据分片查询。
     * @param shardingTotal   分片总数，用于计算分片的取模值。
     * @param idStart         起始ID，查询从该ID开始的数据。
     * @param offset          偏移量，用于分页查询，表示从起始ID往后偏移的记录数。
     * @param limit           查询限制数量，即返回的最大记录数。
     * @param productGroupCds 账单制产品组。
     * @return 返回符合条件的贷款注册记录列表。
     */
    private List<ClsLoanReg> queryClsLoanRegList(Date deadLine, Long shardingItem, Long shardingTotal, Long idStart, Long offset, Integer limit, List<String> productGroupCds) {
        Long idEnd = idStart + offset - 1;
        List<ClsLoanReg> clsLoanRegs = new JPAQueryFactory(clsEm)
                .select(qClsLoanReg).from(qClsLoanReg)
                .where(qClsLoanReg.productGroupCd.in(productGroupCds),
                        qClsLoanReg.loanRegStatus.eq(LoanRegStatus.F),
                        qClsLoanReg.updatedAt.loe(deadLine),
                        qClsLoanReg.id.mod(shardingTotal).eq(shardingItem),
                        qClsLoanReg.id.between(idStart, idEnd)
                )
                .limit(limit)
                .fetch();
        log.info("queryClsLoanRegList idStart {} idEnd {} and Result size {}", idStart, idEnd, CollectionUtils.size(clsLoanRegs));
        return clsLoanRegs;
    }

    /**
     * 查询账单制产品组的编码列表。
     * 该方法不接受任何参数。
     *
     * @return 返回一个包含账单制产品组编码的字符串列表。如果找不到任何账单制产品组，则返回空列表。
     */
    private List<String> queryProductGroupCds() {
        // 获取账单制productGroup
        Map<String, ProductGroup> productGroupMap = facility.retrieveParameterObject(ProductGroup.class);
        if (productGroupMap == null) {
            return Lists.newArrayList();
        }
        return productGroupMap.values().stream()
                .filter(productGroup -> ProductGroupType.Z.equals(productGroup.getProductGroupType()))
                .map(ProductGroup::getProductGroupCd)
                .collect(Collectors.toList());
    }

}
