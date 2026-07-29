package cn.caijiajia.repayengine.service.impl.datamanage;

import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.common.req.QueryRebackInfoReq;
import cn.caijiajia.repayengine.common.req.QueryRebateBillReq;
import cn.caijiajia.repayengine.common.req.QueryRefundBillReq;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import cn.caijiajia.repayengine.common.vo.RebateBillVo;
import cn.caijiajia.repayengine.domain.base.QueryDeductBillDef;
import cn.caijiajia.repayengine.domain.base.QueryRebateBillDef;
import cn.caijiajia.repayengine.domain.base.QueryRefundBillDef;
import cn.caijiajia.repayengine.domain.base.QueryRepayApplyDef;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.service.query.IDeductBillQueryService;
import cn.caijiajia.repayengine.service.query.IRebateBillQueryService;
import cn.caijiajia.repayengine.service.query.IRefundBillQueryService;
import cn.caijiajia.repayengine.service.query.IRepayApplyQueryService;
import cn.caijiajia.repayengine.service.util.ThreadUtil;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * REQ-34526 RE大表治理：DataManage 双读验证服务。
 * 按配置的抽样权重随机触发，异步对比原查询逻辑与新查询逻辑的结果，通过 MetricsLogger 记录差异。
 * 该服务属于临时性能验证代码，只用于新冷存链路上线初期压测和结果校验，验证完成并切流稳定后需要整体下线。
 */
@Slf4j
@Service
public class DataManageDualReadVerifyService {

    /**
     * 双读校验上报到 MetricsLogger 的指标名。
     * 指标内容包含新旧链路耗时、结果一致性、校验是否成功以及本次异步校验使用的数据源配置。
     */
    private static final String DUAL_READ_METRIC = "repayengine_data_manage_dual_read_verify";

    /**
     * queryRebackInfo 未传 pageNum 时与主查询链路保持一致的默认页码。
     */
    private static final int QUERY_REBACK_INFO_DEFAULT_PAGE_NUM = 1;

    /**
     * queryRebackInfo 未传 pageSize 时与主查询链路保持一致的默认分页大小。
     */
    private static final int QUERY_REBACK_INFO_DEFAULT_PAGE_SIZE = 1000;

    /**
     * 双读抽样使用的随机数生成器。
     * 该对象只用于按配置权重决定是否触发后台校验，不参与业务查询。
     */
    private static final Random RANDOM = new Random();

    @Autowired
    private Configs configs;

    @Autowired
    private IRepayApplyQueryService repayApplyArchiveQueryService;

    @Autowired
    private IDeductBillQueryService deductBillArchiveQueryService;

    @Autowired
    private IRefundBillQueryService refundBillArchiveQueryService;

    @Autowired
    private IRebateBillQueryService rebateBillArchiveQueryService;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * REQ-34526 临时双读验证线程池。
     * 用于隔离后台新冷存查询，避免异步校验任务占用主业务线程池；双读验证下线时需要同步删除。
     */
    @Autowired
    @Qualifier("dualReadVerifyExecutor")
    private ThreadPoolTaskExecutor dualReadVerifyExecutor;

    /**
     * 对还款申请查询结果发起异步双读校验。
     * 方法只提交后台任务，不阻塞主接口返回；后台任务使用双读专用配置副本调用归档查询链路，
     * 用于记录 StarRocks 等新冷存数据源的性能和结果一致性。
     * 该方法属于 REQ-34526 临时双读验证入口，后续新冷存链路验证完成后需要随调用点一起下线。
     *
     * @param def 原 DataManage 查询入参
     * @param oldResult 已返回给调用方的旧链路查询结果
     * @param oldCostMs 旧链路查询耗时，单位毫秒；可空
     */
    public void verifyRepayApply(QueryRepayApplyDef def, PagingResult<RepayApplyVo> oldResult, Long oldCostMs) {
        if (notHitSample()) {
            return;
        }
        ArchiveQueryConfig archiveQueryConfig = buildDualReadArchiveQueryConfig();
        logSubmit("repayApply", def.getUid(), def, archiveQueryConfig);
        ThreadUtil.execute(dualReadVerifyExecutor, () -> {
            long start = System.currentTimeMillis();
            try {
                PagingResult<RepayApplyVo> newResult = repayApplyArchiveQueryService.findByDef(def, archiveQueryConfig);
                logCompare("repayApply", def.getUid(), oldResult, newResult, oldCostMs, elapsed(start), archiveQueryConfig);
            } catch (Exception e) {
                logFailed("repayApply", def.getUid(), oldCostMs, elapsed(start), archiveQueryConfig, e);
                log.warn("[双读验证] repayApply 新逻辑查询异常, uid={}", def.getUid(), e);
            }
        });
    }

    /**
     * 对扣款单查询结果发起异步双读校验。
     * 后台校验会复用归档查询服务的富化逻辑，确保和未来切流后的返回结构保持同口径比较。
     * 该方法属于 REQ-34526 临时双读验证入口，后续新冷存链路验证完成后需要随调用点一起下线。
     *
     * @param def 原 DataManage 查询入参
     * @param oldResult 已返回给调用方的旧链路查询结果
     * @param oldCostMs 旧链路查询耗时，单位毫秒；可空
     */
    public void verifyDeductBill(QueryDeductBillDef def, PagingResult<DeductBillVo> oldResult, Long oldCostMs) {
        if (notHitSample()) {
            return;
        }
        ArchiveQueryConfig archiveQueryConfig = buildDualReadArchiveQueryConfig();
        logSubmit("deductBill", def.getUid(), def, archiveQueryConfig);
        ThreadUtil.execute(dualReadVerifyExecutor, () -> {
            long start = System.currentTimeMillis();
            try {
                PagingResult<DeductBillVo> newResult = deductBillArchiveQueryService.findByDef(def, archiveQueryConfig);
                logCompare("deductBill", def.getUid(), oldResult, newResult, oldCostMs, elapsed(start), archiveQueryConfig);
            } catch (Exception e) {
                logFailed("deductBill", def.getUid(), oldCostMs, elapsed(start), archiveQueryConfig, e);
                log.warn("[双读验证] deductBill 新逻辑查询异常, uid={}", def.getUid(), e);
            }
        });
    }

    /**
     * 对退款单查询结果发起异步双读校验。
     * 方法会把接口 Req 转换为归档查询 Def，并显式传入双读专用配置，避免后台校验影响主链路配置。
     * 该方法属于 REQ-34526 临时双读验证入口，后续新冷存链路验证完成后需要随调用点一起下线。
     *
     * @param req 原 DataManage 查询请求
     * @param oldResult 已返回给调用方的旧链路查询结果
     * @param oldCostMs 旧链路查询耗时，单位毫秒；可空
     */
    public void verifyRefundBill(QueryRefundBillReq req, PagingResult<RefundBillVo> oldResult, Long oldCostMs) {
        if (notHitSample()) {
            return;
        }
        QueryRefundBillDef def = modelMapper.map(req, QueryRefundBillDef.class);
        ArchiveQueryConfig archiveQueryConfig = buildDualReadArchiveQueryConfig();
        logSubmit("refundBill", req.getUid(), req, archiveQueryConfig);
        ThreadUtil.execute(dualReadVerifyExecutor, () -> {
            long start = System.currentTimeMillis();
            try {
                PagingResult<RefundBillVo> newResult = refundBillArchiveQueryService.findByDef(def, archiveQueryConfig);
                logCompare("refundBill", req.getUid(), oldResult, newResult, oldCostMs, elapsed(start), archiveQueryConfig);
            } catch (Exception e) {
                logFailed("refundBill", req.getUid(), oldCostMs, elapsed(start), archiveQueryConfig, e);
                log.warn("[双读验证] refundBill 新逻辑查询异常, uid={}", req.getUid(), e);
            }
        });
    }

    /**
     * 对优惠返现单查询结果发起异步双读校验。
     * 当前主接口原来没有双读校验，这里补齐后可覆盖四个 DataManage 查询入口的性能验证。
     * 该方法属于 REQ-34526 临时双读验证入口，后续新冷存链路验证完成后需要随调用点一起下线。
     *
     * @param req 原 DataManage 查询请求
     * @param oldResult 已返回给调用方的旧链路查询结果
     * @param oldCostMs 旧链路查询耗时，单位毫秒；可空
     */
    public void verifyRebateBill(QueryRebateBillReq req, PagingResult<RebateBillVo> oldResult, Long oldCostMs) {
        if (notHitSample()) {
            return;
        }
        QueryRebateBillDef def = modelMapper.map(req, QueryRebateBillDef.class);
        ArchiveQueryConfig archiveQueryConfig = buildDualReadArchiveQueryConfig();
        logSubmit("rebateBill", req.getUid(), req, archiveQueryConfig);
        ThreadUtil.execute(dualReadVerifyExecutor, () -> {
            long start = System.currentTimeMillis();
            try {
                PagingResult<RebateBillVo> newResult = rebateBillArchiveQueryService.findByDef(def, archiveQueryConfig);
                logCompare("rebateBill", req.getUid(), oldResult, newResult, oldCostMs, elapsed(start), archiveQueryConfig);
            } catch (Exception e) {
                logFailed("rebateBill", req.getUid(), oldCostMs, elapsed(start), archiveQueryConfig, e);
                log.warn("[双读验证] rebateBill 新逻辑查询异常, uid={}", req.getUid(), e);
            }
        });
    }

    /**
     * 对结清返现聚合查询结果发起异步双读校验。
     * 该接口内部实际包含退款单和优惠返现单两次查询，因此后台校验会分别记录
     * rebackInfo.refund 与 rebackInfo.rebate 两条指标。
     * 该方法属于 REQ-34526 临时双读验证入口，后续新冷存链路验证完成后需要随调用点一起下线。
     *
     * @param req 原 DataManage 查询请求
     * @param oldRefundResult 已返回给调用方的旧链路退款单结果
     * @param oldRebateResult 已返回给调用方的旧链路优惠返现单结果
     * @param oldCostMs 旧链路聚合查询总耗时，单位毫秒；可空
     */
    public void verifyRebackInfo(QueryRebackInfoReq req,
                                 PagingResult<RefundBillVo> oldRefundResult,
                                 PagingResult<RebateBillVo> oldRebateResult,
                                 Long oldCostMs) {
        if (notHitSample()) {
            return;
        }
        QueryRefundBillDef refundDef = modelMapper.map(req, QueryRefundBillDef.class);
        refundDef.setPageNum(defaultQueryRebackInfoPageNum(req.getPageNum()));
        refundDef.setPageSize(defaultQueryRebackInfoPageSize(req.getPageSize()));
        QueryRebateBillDef rebateDef = modelMapper.map(req, QueryRebateBillDef.class);
        rebateDef.setRebateStatus(changeStatus(req.getRefundStatus()));
        rebateDef.setPageNum(defaultQueryRebackInfoPageNum(req.getPageNum()));
        rebateDef.setPageSize(defaultQueryRebackInfoPageSize(req.getPageSize()));
        ArchiveQueryConfig archiveQueryConfig = buildDualReadArchiveQueryConfig();
        logSubmit("rebackInfo", req.getUid(), req, archiveQueryConfig);
        ThreadUtil.execute(dualReadVerifyExecutor, () -> {
            long start = System.currentTimeMillis();
            try {
                PagingResult<RefundBillVo> newRefundResult = refundBillArchiveQueryService.findByDef(refundDef, archiveQueryConfig);
                long refundCostMs = elapsed(start);
                logCompare("rebackInfo.refund", req.getUid(), oldRefundResult, newRefundResult,
                        oldCostMs, refundCostMs, archiveQueryConfig);

                long rebateStart = System.currentTimeMillis();
                PagingResult<RebateBillVo> newRebateResult = rebateBillArchiveQueryService.findByDef(rebateDef, archiveQueryConfig);
                logCompare("rebackInfo.rebate", req.getUid(), oldRebateResult, newRebateResult,
                        oldCostMs, elapsed(rebateStart), archiveQueryConfig);
            } catch (Exception e) {
                logFailed("rebackInfo", req.getUid(), oldCostMs, elapsed(start), archiveQueryConfig, e);
                log.warn("[双读验证] rebackInfo 新逻辑查询异常, uid={}", req.getUid(), e);
            }
        });
    }

    /**
     * 判断当前请求是否未命中双读抽样。
     * 返回 true 时直接跳过后台校验，避免生产流量全量压到新冷存链路。
     *
     * @return true 表示未命中抽样或配置未开启；false 表示需要触发双读校验
     */
    private boolean notHitSample() {
        ArchiveQueryConfig cfg = configs.getArchiveQueryConfig();
        if (cfg == null) {
            return true;
        }
        // 双读抽样只控制是否提交异步校验任务，主接口仍按原链路同步返回。
        int weight = cfg.getDualReadSampleWeight() == null ? 0 : cfg.getDualReadSampleWeight();
        int total = cfg.getTotalSampleWeight() == null ? 0 : cfg.getTotalSampleWeight();
        if (weight <= 0 || total <= 0) {
            return true;
        }
        return RANDOM.nextInt(total) >= weight;
    }

    /**
     * 记录双读任务提交时使用的关键归档配置。
     *
     * @param scene 查询场景标识
     * @param uid 用户标识
     * @param req 原始查询请求，用于日志快速定位触发双读的业务单号或查询条件
     * @param archiveQueryConfig 本次后台校验使用的归档查询配置
     */
    private void logSubmit(String scene, String uid, Object req, ArchiveQueryConfig archiveQueryConfig) {
        log.debug("[archive-dual-read] submit scene={}, uid={}, req={}, archiveQuerySwitch={}, archiveDatasourceType={}, cacheTtl={}",
                scene,
                uid,
                JSON.toJSONString(req),
                archiveQueryConfig == null ? null : archiveQueryConfig.getArchiveQuerySwitch(),
                archiveQueryConfig == null ? null : archiveQueryConfig.getArchiveDatasourceType(),
                archiveQueryConfig == null ? null : archiveQueryConfig.getArchiveCacheTtlSeconds());
    }

    /**
     * 构建双读校验专用的归档查询配置副本。
     * 副本会先完整复制主配置，再使用 dualReadArchive* 字段覆盖归档查询开关、
     * 冷数据源类型和缓存 TTL，从而做到“后台校验可走 StarRocks，主链路配置不变”。
     *
     * @return 双读校验本次异步查询使用的配置；当配置中心未返回配置时返回 null
     */
    private ArchiveQueryConfig buildDualReadArchiveQueryConfig() {
        ArchiveQueryConfig cfg = configs.getArchiveQueryConfig();
        if (cfg == null) {
            return null;
        }
        ArchiveQueryConfig copy = copyArchiveQueryConfig(cfg);
        if (cfg.getDualReadArchiveQuerySwitch() != null) {
            // 双读专用开关只在这里转成通用 archiveQuerySwitch，归档查询决策器后续仍统一读取 archiveQuerySwitch。
            copy.setArchiveQuerySwitch(cfg.getDualReadArchiveQuerySwitch());
        }
        if (StringUtils.isNotBlank(cfg.getDualReadArchiveDatasourceType())) {
            // 双读专用数据源只在这里转成通用 archiveDatasourceType，冷数据网关后续仍统一读取 archiveDatasourceType。
            copy.setArchiveDatasourceType(cfg.getDualReadArchiveDatasourceType());
        }
        if (cfg.getDualReadArchiveCacheTtlSeconds() != null) {
            // 双读专用缓存 TTL 只在这里转成通用 archiveCacheTtlSeconds，归档查询服务后续仍统一读取 archiveCacheTtlSeconds。
            copy.setArchiveCacheTtlSeconds(cfg.getDualReadArchiveCacheTtlSeconds());
        }
        return copy;
    }

    /**
     * 深拷贝归档查询配置对象。
     * ArchiveQueryConfig 由配置中心提供，不能在双读校验中直接修改原对象；
     * 因此这里复制所有当前已知字段，列表字段重新创建集合，避免后台覆盖影响同步主链路。
     *
     * @param source 配置中心返回的原始归档查询配置
     * @return 独立的配置副本
     */
    private ArchiveQueryConfig copyArchiveQueryConfig(ArchiveQueryConfig source) {
        ArchiveQueryConfig copy = new ArchiveQueryConfig();
        copy.setUseNewQueryLogic(source.getUseNewQueryLogic());
        copy.setArchiveQuerySwitch(source.getArchiveQuerySwitch());
        copy.setArchiveDatasourceType(source.getArchiveDatasourceType());
        copy.setArchiveQueryTimeoutMs(source.getArchiveQueryTimeoutMs());
        copy.setArchiveCacheTtlSeconds(source.getArchiveCacheTtlSeconds());
        copy.setHotRetentionDays(source.getHotRetentionDays());
        copy.setArchiveQueryUidGrayPrefixes(copyList(source.getArchiveQueryUidGrayPrefixes()));
        copy.setNewQueryLogicUidGrayPrefixes(copyList(source.getNewQueryLogicUidGrayPrefixes()));
        copy.setRequireUidForDataManage(source.getRequireUidForDataManage());
        copy.setDualReadSampleWeight(source.getDualReadSampleWeight());
        copy.setTotalSampleWeight(source.getTotalSampleWeight());
        copy.setDualReadArchiveQuerySwitch(source.getDualReadArchiveQuerySwitch());
        copy.setDualReadArchiveDatasourceType(source.getDualReadArchiveDatasourceType());
        copy.setDualReadArchiveCacheTtlSeconds(source.getDualReadArchiveCacheTtlSeconds());
        copy.setQueryAllMaxSize(source.getQueryAllMaxSize());
        copy.setMaxArchivePageSize(source.getMaxArchivePageSize());
        copy.setMaxMergeFetchSize(source.getMaxMergeFetchSize());
        return copy;
    }

    /**
     * 复制配置中的列表字段。
     * 返回 null 可以保留原配置语义；返回新列表可避免双读配置副本和原配置共享同一集合实例。
     *
     * @param source 原列表，可空
     * @param <T> 列表元素类型
     * @return 原列表为空时返回 null，否则返回新列表
     */
    private <T> List<T> copyList(List<T> source) {
        return source == null ? null : new ArrayList<>(source);
    }

    /**
     * 记录新旧链路结果一致性与耗时指标。
     * 结果比较使用 JSON 序列化后的 records 列表，保持与既有双读校验逻辑一致；
     * 发生内容差异时会额外记录新旧结果明细，方便后续排查字段或排序差异。
     *
     * @param scene 查询场景标识
     * @param uid 用户标识
     * @param oldResult 旧链路返回结果
     * @param newResult 新归档链路返回结果
     * @param oldCostMs 旧链路耗时，单位毫秒；可空
     * @param newCostMs 新链路耗时，单位毫秒
     * @param archiveQueryConfig 本次后台校验使用的归档查询配置
     * @param <T> 查询结果元素类型
     */
    private <T> void logCompare(String scene,
                                String uid,
                                PagingResult<T> oldResult,
                                PagingResult<T> newResult,
                                Long oldCostMs,
                                long newCostMs,
                                ArchiveQueryConfig archiveQueryConfig) {
        List<T> oldRecords = oldResult != null ? oldResult.getRecords() : null;
        List<T> newRecords = newResult != null ? newResult.getRecords() : null;

        boolean sizeMatch = Objects.equals(
                oldRecords == null ? 0 : oldRecords.size(),
                newRecords == null ? 0 : newRecords.size());
        boolean contentMatch = Objects.equals(
                JSON.toJSONString(oldRecords),
                JSON.toJSONString(newRecords));

        JSONObject metric = new JSONObject();
        metric.put("scene", scene);
        metric.put("uid", uid);
        metric.put("success", true);
        metric.put("sizeMatch", sizeMatch);
        metric.put("contentMatch", contentMatch);
        metric.put("oldSize", oldRecords == null ? 0 : oldRecords.size());
        metric.put("newSize", newRecords == null ? 0 : newRecords.size());
        metric.put("oldCostMs", oldCostMs);
        metric.put("newCostMs", newCostMs);
        fillArchiveQueryConfig(metric, archiveQueryConfig);
        if (!contentMatch) {
            metric.put("oldResult", JSON.toJSONString(oldRecords));
            metric.put("newResult", JSON.toJSONString(newRecords));
        }
        MetricsLogger.logJson(DUAL_READ_METRIC, metric);
    }

    /**
     * 记录新归档链路异步校验失败指标。
     * 失败只影响后台校验，不会改变主接口返回；这里记录异常类型、异常信息和耗时，
     * 便于上线后区分数据源异常、SQL 异常和超时问题。
     *
     * @param scene 查询场景标识
     * @param uid 用户标识
     * @param oldCostMs 旧链路耗时，单位毫秒；可空
     * @param newCostMs 新链路失败前耗时，单位毫秒
     * @param archiveQueryConfig 本次后台校验使用的归档查询配置
     * @param e 后台校验捕获的异常
     */
    private void logFailed(String scene,
                           String uid,
                           Long oldCostMs,
                           long newCostMs,
                           ArchiveQueryConfig archiveQueryConfig,
                           Exception e) {
        JSONObject metric = new JSONObject();
        metric.put("scene", scene);
        metric.put("uid", uid);
        metric.put("success", false);
        metric.put("oldCostMs", oldCostMs);
        metric.put("newCostMs", newCostMs);
        metric.put("errorType", e.getClass().getSimpleName());
        metric.put("errorMessage", e.getMessage());
        fillArchiveQueryConfig(metric, archiveQueryConfig);
        MetricsLogger.logJson(DUAL_READ_METRIC, metric);
    }

    /**
     * 将本次后台校验使用的归档配置写入指标。
     * 只记录影响性能和路由判断的关键字段，避免把完整配置打入日志。
     *
     * @param metric 待上报的指标 JSON
     * @param archiveQueryConfig 本次后台校验使用的归档查询配置；可空
     */
    private void fillArchiveQueryConfig(JSONObject metric, ArchiveQueryConfig archiveQueryConfig) {
        if (archiveQueryConfig == null) {
            return;
        }
        metric.put("archiveQuerySwitch", archiveQueryConfig.getArchiveQuerySwitch());
        metric.put("archiveDatasourceType", archiveQueryConfig.getArchiveDatasourceType());
        metric.put("archiveCacheTtlSeconds", archiveQueryConfig.getArchiveCacheTtlSeconds());
    }

    /**
     * 将退款单状态转换为优惠返现单状态。
     * queryRebackInfo 主链路会按退款状态派生优惠返现状态，后台双读校验必须保持同一映射，
     * 否则新旧链路对比会因为查询条件不一致产生误报。
     *
     * @param refundStatus 退款单状态，可空
     * @return 对应的优惠返现单状态；入参为空或无映射时返回 null
     */
    private RebateStatus changeStatus(RefundStatus refundStatus) {
        if (refundStatus == null) {
            return null;
        }
        switch (refundStatus) {
            case INIT:
                return RebateStatus.INIT;
            case PRE_REFUND:
                return RebateStatus.PRE_REBATE;
            case REFUNDING:
                return RebateStatus.REBATING;
            case ABORTED:
                return RebateStatus.ABORTED;
            case REFUND_SUCCESS:
                return RebateStatus.REBATE_SUCCESS;
            case REFUND_FAILED:
                return RebateStatus.REBATE_FAILED;
            default:
                return null;
        }
    }

    /**
     * 计算 queryRebackInfo 双读校验使用的页码。
     * 与 DataManageServiceImpl 主查询链路保持一致，未传 pageNum 时默认查询第一页。
     *
     * @param pageNum 请求页码，可空
     * @return 实际用于归档查询的页码
     */
    private int defaultQueryRebackInfoPageNum(Integer pageNum) {
        return pageNum == null ? QUERY_REBACK_INFO_DEFAULT_PAGE_NUM : pageNum;
    }

    /**
     * 计算 queryRebackInfo 双读校验使用的分页大小。
     * 双读校验发生在旧链路分支，因此默认值必须对齐旧链路的 1000，避免参数差异造成误报。
     *
     * @param pageSize 请求分页大小，可空
     * @return 实际用于归档查询的分页大小
     */
    private int defaultQueryRebackInfoPageSize(Integer pageSize) {
        return pageSize == null ? QUERY_REBACK_INFO_DEFAULT_PAGE_SIZE : pageSize;
    }

    /**
     * 计算从指定开始时间到当前时刻的耗时。
     *
     * @param start 开始时间戳，单位毫秒
     * @return 已耗费时间，单位毫秒
     */
    private long elapsed(long start) {
        return System.currentTimeMillis() - start;
    }
}
