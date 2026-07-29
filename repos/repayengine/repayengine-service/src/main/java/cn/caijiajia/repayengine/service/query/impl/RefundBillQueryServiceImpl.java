package cn.caijiajia.repayengine.service.query.impl;

import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.repayengine.domain.base.QueryRefundBillDef;
import cn.caijiajia.repayengine.repository.RefundBillRepository;
import cn.caijiajia.repayengine.repository.dto.TDeductBill;
import cn.caijiajia.repayengine.repository.dto.TRefundBill;
import cn.caijiajia.repayengine.repository.query.RefundBillQuery;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.service.query.IRefundBillQueryService;
import cn.caijiajia.repayengine.service.query.cold.ArchiveColdQueryGateway;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;

/**
 * REQ-34526 RE大表治理：提前结清返现单归档查询 Service 实现。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
@Service
public class RefundBillQueryServiceImpl
        extends AbstractArchiveQueryService<QueryRefundBillDef, TRefundBill>
        implements IRefundBillQueryService {

    @Autowired
    private RefundBillRepository repository;

    @Autowired
    private ArchiveColdQueryGateway archiveColdQueryGateway;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public PagingResult<RefundBillVo> findByDef(QueryRefundBillDef def) {
        return findByDef(def, configs.getArchiveQueryConfig());
    }

    /**
     * 按指定归档配置查询退款单记录。
     * 显式配置会传入抽象归档查询流程和冷存网关，支持双读校验单独覆盖冷数据源。
     *
     * @param def 退款单查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 退款单分页结果
     */
    @Override
    public PagingResult<RefundBillVo> findByDef(QueryRefundBillDef def, ArchiveQueryConfig archiveQueryConfig) {
        PagingResult<TRefundBill> raw = query(def, archiveQueryConfig);
        return PagingUtils.typedQueryResult(raw, record -> modelMapper.map(record, RefundBillVo.class));
    }

    @Override
    protected Comparator<TRefundBill> sortComparator() {
        return Comparator.comparing(TRefundBill::getCreateAt, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(TRefundBill::getId, Comparator.nullsLast(Comparator.reverseOrder()));
    }

    /**
     * 获取退款单冷数据缓存反序列化类型。
     *
     * @return 退款单持久化对象类型
     */
    @Override
    protected Class<TRefundBill> elementClass() {
        return TRefundBill.class;
    }

    /**
     * 获取退款单冷热合并去重 key。
     *
     * @param record 退款单记录
     * @return 退款单主键 id
     */
    @Override
    protected Object deduplicateKey(TRefundBill record) {
        return record == null ? null : record.getId();
    }

    @Override
    protected QueryContext extractContext(QueryRefundBillDef def) {
        return QueryContext.of(def.getUid(), def.getTimeStart(), def.getTimeEnd(),
                def.getQueryArchivedData(), def.getPageNum(), def.getPageSize());
    }

    @Override
    protected String requestTrace(QueryRefundBillDef def) {
        if (def == null) {
            return super.requestTrace(null);
        }
        return "refundBillNo=" + traceValue(def.getRefundBillNo())
                + ",repayApplyNo=" + traceValue(def.getRepayApplyNo())
                + ",repayApplyNoList=" + traceValue(def.getRepayApplyNoList())
                + ",stageOrderNo=" + traceValue(def.getStageOrderNo());
    }

    @Override
    protected void applyTimeRange(QueryRefundBillDef def, Date timeStart, Date timeEnd) {
        def.setTimeStart(timeStart);
        def.setTimeEnd(timeEnd);
    }

    /**
     * 构建退款单冷热查询加载器。
     * 热库查询使用退款单 Repository，冷库查询通过 ArchiveColdQueryGateway 按本次配置路由。
     *
     * @param def 退款单查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 绑定好查询条件的冷热分页和计数加载器
     */
    @Override
    protected PageLoaders<TRefundBill> buildLoaders(QueryRefundBillDef def, ArchiveQueryConfig archiveQueryConfig) {
        RefundBillQuery query = toQuery(def);
        return PageLoaders.of(
                (offset, limit) -> repository.findHotPage(query, offset, limit),
                () -> repository.countHot(query),
                (offset, limit) -> archiveColdQueryGateway.findRefundBillPage(query, offset, limit, archiveQueryConfig),
                () -> archiveColdQueryGateway.countRefundBill(query, archiveQueryConfig));
    }

    /**
     * 将退款单归档查询 Def 转换为 Repository 查询 DTO。
     * timeStart/timeEnd 用作归档路由 create_at 范围；
     * refundSubmitDatetimeStart/End 作为退款提交时间业务过滤条件。
     *
     * @param def 退款单查询条件
     * @return Repository 可直接使用的退款单查询 DTO
     */
    private RefundBillQuery toQuery(QueryRefundBillDef def) {
        RefundBillQuery q = new RefundBillQuery();
        q.setUid(def.getUid());
        q.setTimeStart(def.getTimeStart());
        q.setTimeEnd(def.getTimeEnd());
        q.setRefundSubmitDatetimeStart(def.getRefundSubmitDatetimeStart());
        q.setRefundSubmitDatetimeEnd(def.getRefundSubmitDatetimeEnd());
        q.setStageOrderNo(def.getStageOrderNo());
        q.setRepayApplyNo(def.getRepayApplyNo());
        q.setRepayApplyNoList(def.getRepayApplyNoList());
        q.setRefundStatus(def.getRefundStatus() == null ? null : def.getRefundStatus().name());
        q.setRefundBillNo(def.getRefundBillNo());
        q.setRefundType(def.getRefundType() == null ? null : def.getRefundType().name());
        return q;
    }
}
