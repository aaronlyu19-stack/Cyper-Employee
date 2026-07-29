package cn.caijiajia.repayengine.service.query.impl;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.service.query.ArchiveQueryScenario;
import cn.caijiajia.repayengine.service.query.ArchiveQueryScenarioDecider;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.service.redis.RedisService;
import cn.caijiajia.repayengine.service.util.ThreadUtil;
import cn.caijiajia.repayengine.util.Md5Util;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * REQ-34526 RE大表治理：冷热归档查询 Service 抽象基类。
 *
 * 负责共性骨架:
 * 1. 场景决策（委托 {@link ArchiveQueryScenarioDecider}）
 * 2. HOT_ONLY / COLD_ONLY / MERGED 三分支分发
 * 3. MERGED 场景下冷热并行查询、超时控制、合并排序、本地分页
 * 4. 统一的分页结果构建
 *
 * 子类需实现 3 个钩子:
 * - {@link #sortComparator()}：MERGED 合并排序比较器
 * - {@link #extractContext(Object)}：入参 → 通用查询上下文
 * - {@link #buildLoaders(Object, ArchiveQueryConfig)}：入参 → 冷热查询闭包（绑定业务参数）
 *
 * @param <R> 查询入参类型（Req/Def）
 * @param <T> 结果 DTO 类型
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
public abstract class AbstractArchiveQueryService<R, T> {

    private static final long DEFAULT_TIMEOUT_MS = 5000L;
    private static final int DEFAULT_QUERY_ALL_MAX_SIZE = 10000;
    private static final int DEFAULT_ARCHIVE_TIME_RANGE_DAYS = 30;
    private static final int DEFAULT_MAX_ARCHIVE_PAGE_SIZE = 100;
    private static final int DEFAULT_MAX_MERGE_FETCH_SIZE = 2000;

    @Autowired
    protected ArchiveQueryScenarioDecider decider;

    @Autowired
    protected Configs configs;

    @Autowired
    @Qualifier("archiveQueryExecutor")
    private ThreadPoolTaskExecutor archiveQueryExecutor;

    @Autowired
    private RedisService redisService;

    /**
     * 获取 MERGED 合并后的排序比较器。
     *
     * @return 结果排序比较器
     */
    protected abstract Comparator<T> sortComparator();

    /**
     * 获取冷数据缓存反序列化时使用的元素类型。
     *
     * @return 结果元素类型
     */
    protected abstract Class<T> elementClass();

    /**
     * 获取 MERGED 场景下冷热数据合并去重使用的业务 key。
     *
     * @param record 待去重记录
     * @return 去重 key，返回 null 时该记录不参与 key 去重
     */
    protected abstract Object deduplicateKey(T record);

    /**
     * 把业务查询入参打平成通用查询上下文。
     *
     * @param req 查询入参
     * @return 通用查询上下文
     */
    protected abstract QueryContext extractContext(R req);

    /**
     * 将查询上下文中的时间范围回写到业务查询入参，确保后续 Repository 查询使用同一套时间条件。
     *
     * @param req 查询入参
     * @param ctx 已标准化的查询上下文
     */
    protected void applyNormalizedTimeRange(R req, QueryContext ctx) {
        applyTimeRange(req, ctx.getTimeStart(), ctx.getTimeEnd());
    }

    /**
     * 将指定时间范围回写到业务查询入参。
     * MERGED 场景会分别用热库、冷库时间范围构造查询闭包。
     *
     * @param req 查询入参
     * @param timeStart 查询开始时间
     * @param timeEnd 查询结束时间
     */
    protected void applyTimeRange(R req, Date timeStart, Date timeEnd) {
        // 默认不处理；需要按业务字段回写的子类覆写。
    }

    /**
     * 把业务查询入参绑定到冷热查询闭包。
     *
     * @param req 查询入参
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 冷热查询加载器集合
     */
    protected abstract PageLoaders<T> buildLoaders(R req, ArchiveQueryConfig archiveQueryConfig);

    /**
     * 构建日志中的请求定位信息。子类可补充业务单号、申请号、期次单号等关键字段。
     *
     * @param req 查询入参
     * @return 用于日志排查的请求摘要
     */
    protected String requestTrace(R req) {
        return req == null ? null : req.getClass().getSimpleName();
    }

    /**
     * 格式化日志定位字段，列表最多输出前 10 个元素，避免单条日志过长。
     *
     * @param value 待格式化字段
     * @return 日志友好的字段值
     */
    protected String traceValue(Object value) {
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            if (list.size() > 10) {
                return list.subList(0, 10) + "...(size=" + list.size() + ")";
            }
        }
        return String.valueOf(value);
    }

    /**
     * 不分页全量查询，走相同的冷热路由决策。
     * MERGED 场景下冷热并行各取全量后合并排序；HOT_ONLY / COLD_ONLY 仅查对应库。
     *
     * @param req 查询入参
     * @return 查询结果列表
     */
    public List<T> queryAll(R req) {
        return queryAll(req, configs.getArchiveQueryConfig());
    }

    /**
     * 不分页全量查询，支持调用方显式传入本次生效配置。
     *
     * @param req 查询入参
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 查询结果列表
     */
    public List<T> queryAll(R req, ArchiveQueryConfig archiveQueryConfig) {
        QueryContext ctx = normalizeContext(extractContext(req), archiveQueryConfig);
        applyNormalizedTimeRange(req, ctx);
        ArchiveQueryScenario scenario = decider.decideArchiveQueryScenario(
                ctx.getQueryArchivedData(), ctx.getTimeStart(), ctx.getTimeEnd(), ctx.getUid(), archiveQueryConfig);

        validateColdQueryRequired(scenario, ctx);
        int maxSize = queryAllMaxSize(archiveQueryConfig);
        switch (scenario) {
            case HOT_ONLY:
                PageLoaders<T> hotLoaders = buildLoaders(req, archiveQueryConfig);
                return hotLoaders.hotPage.load(0, maxSize);
            case COLD_ONLY:
                log.debug("[archive-query] cold query service={}, queryType={}, uid={}, trace={}, queryArchivedData={}, timeStart={}, timeEnd={}, datasource={}",
                        this.getClass().getSimpleName(), "queryAll", ctx.getUid(), requestTrace(req),
                        ctx.getQueryArchivedData(), ctx.getTimeStart(), ctx.getTimeEnd(), datasource(archiveQueryConfig));
                PageLoaders<T> coldLoaders = buildLoaders(req, archiveQueryConfig);
                return loadColdPageWithCache(req, coldLoaders.coldPage, 0, maxSize, archiveQueryConfig);
            case MERGED:
            default:
                log.debug("[archive-query] merged query service={}, queryType={}, uid={}, trace={}, queryArchivedData={}, timeStart={}, timeEnd={}, datasource={}",
                        this.getClass().getSimpleName(), "queryAll", ctx.getUid(), requestTrace(req),
                        ctx.getQueryArchivedData(), ctx.getTimeStart(), ctx.getTimeEnd(), datasource(archiveQueryConfig));
                return queryAllMerged(req, ctx, maxSize, archiveQueryConfig);
        }
    }

    /**
     * 查询 MERGED 场景下的不分页冷热合并结果。
     *
     * @param req 查询入参
     * @param ctx 查询上下文
     * @param maxSize 最大查询条数
     * @param archiveQueryConfig 本次查询使用的归档配置，用于控制超时、缓存和冷数据源路由
     * @return 合并并排序后的查询结果
     */
    private List<T> queryAllMerged(R req, QueryContext ctx, int maxSize, ArchiveQueryConfig archiveQueryConfig) {
        long timeoutMs = timeoutMs(archiveQueryConfig);
        try {
            // 先按冷热边界构造两套查询闭包，避免冷热库都使用完整时间范围。
            PageLoaders<T> loaders = buildMergedLoaders(req, ctx, archiveQueryConfig);

            // 全量查询没有本地分页，只需冷热两侧各取 maxSize 后统一合并排序。
            CompletableFuture<List<T>> hotFut = CompletableFuture.supplyAsync(
                    ThreadUtil.wrapSupplier(() -> loaders.hotPage.load(0, maxSize)), archiveQueryExecutor);
            CompletableFuture<List<T>> coldFut = CompletableFuture.supplyAsync(
                    ThreadUtil.wrapSupplier(() -> loadColdPageWithCache(req, loaders.coldPage, 0, maxSize, archiveQueryConfig)),
                    archiveQueryExecutor);
            CompletableFuture.allOf(hotFut, coldFut).get(timeoutMs, TimeUnit.MILLISECONDS);

            // 热数据覆盖冷数据中的同 key 记录，处理归档同步窗口内的重复数据。
            List<T> merged = mergeAndDeduplicate(hotFut.join(), coldFut.join());
            merged.sort(sortComparator());
            return merged;
        } catch (Exception e) {
            log.error("[{}] queryAll merged timeout/failed uid={}", this.getClass().getSimpleName(), ctx.getUid(), e);
            throw new RuntimeException("归档查询超时或失败", e);
        } finally {
            // buildMergedLoaders 会临时改写 req 的时间范围，退出前恢复为调用方原始查询范围。
            applyTimeRange(req, ctx.getTimeStart(), ctx.getTimeEnd());
        }
    }

    /**
     * 统一查询入口。
     *
     * @param req 查询入参
     * @return 分页查询结果
     */
    public PagingResult<T> query(R req) {
        return query(req, configs.getArchiveQueryConfig());
    }

    /**
     * 统一查询入口，支持调用方显式传入本次生效配置。
     *
     * @param req 查询入参
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 分页查询结果
     */
    public PagingResult<T> query(R req, ArchiveQueryConfig archiveQueryConfig) {
        QueryContext ctx = normalizeContext(extractContext(req), archiveQueryConfig);
        applyNormalizedTimeRange(req, ctx);
        ArchiveQueryScenario scenario = decider.decideArchiveQueryScenario(
                ctx.getQueryArchivedData(), ctx.getTimeStart(), ctx.getTimeEnd(), ctx.getUid(), archiveQueryConfig);

        validateColdQueryRequired(scenario, ctx);
        validateArchivePageSize(scenario, ctx, archiveQueryConfig);
        switch (scenario) {
            case HOT_ONLY:
                PageLoaders<T> hotLoaders = buildLoaders(req, archiveQueryConfig);
                return queryPage(hotLoaders.hotPage, hotLoaders.hotCount, ctx);
            case COLD_ONLY:
                log.debug("[archive-query] cold query service={}, queryType={}, uid={}, trace={}, queryArchivedData={}, timeStart={}, timeEnd={}, pageNum={}, pageSize={}, datasource={}",
                        this.getClass().getSimpleName(), "query", ctx.getUid(), requestTrace(req),
                        ctx.getQueryArchivedData(), ctx.getTimeStart(), ctx.getTimeEnd(), ctx.getPageNum(), ctx.getPageSize(),
                        datasource(archiveQueryConfig));
                PageLoaders<T> coldLoaders = buildLoaders(req, archiveQueryConfig);
                return queryColdPage(req, coldLoaders, ctx, archiveQueryConfig);
            case MERGED:
            default:
                log.debug("[archive-query] merged query service={}, queryType={}, uid={}, trace={}, queryArchivedData={}, timeStart={}, timeEnd={}, pageNum={}, pageSize={}, datasource={}",
                        this.getClass().getSimpleName(), "query", ctx.getUid(), requestTrace(req),
                        ctx.getQueryArchivedData(), ctx.getTimeStart(), ctx.getTimeEnd(), ctx.getPageNum(), ctx.getPageSize(),
                        datasource(archiveQueryConfig));
                return queryMerged(req, ctx, archiveQueryConfig);
        }
    }

    /**
     * 查询单一数据源分页结果。
     *
     * @param pageLoader 分页加载器
     * @param countLoader 总数加载器
     * @param ctx 查询上下文
     * @return 分页查询结果
     */
    private PagingResult<T> queryPage(PageLoader<T> pageLoader, CountLoader countLoader, QueryContext ctx) {
        List<T> list = pageLoader.load(ctx.offset(), ctx.getPageSize());
        list.sort(sortComparator());
        long total = countLoader.count();
        return buildPaging(list, total, ctx.getPageNum(), ctx.getPageSize());
    }

    /**
     * 查询冷数据分页结果，并优先使用冷数据缓存。
     *
     * @param req 查询入参
     * @param loaders 冷热查询加载器
     * @param ctx 查询上下文
     * @param archiveQueryConfig 本次查询使用的归档配置，用于控制冷数据缓存策略
     * @return 冷数据分页查询结果
     */
    private PagingResult<T> queryColdPage(R req,
                                          PageLoaders<T> loaders,
                                          QueryContext ctx,
                                          ArchiveQueryConfig archiveQueryConfig) {
        List<T> list = loadColdPageWithCache(req, loaders.coldPage, ctx.offset(), ctx.getPageSize(), archiveQueryConfig);
        list.sort(sortComparator());
        long total = loaders.coldCount.count();
        return buildPaging(list, total, ctx.getPageNum(), ctx.getPageSize());
    }

    /**
     * 查询 MERGED 场景下的冷热合并分页结果。
     *
     * @param req 查询入参
     * @param ctx 查询上下文
     * @param archiveQueryConfig 本次查询使用的归档配置，用于控制并行超时和分页保护阈值
     * @return 合并并分页后的查询结果
     */
    private PagingResult<T> queryMerged(R req, QueryContext ctx, ArchiveQueryConfig archiveQueryConfig) {
        long timeoutMs = timeoutMs(archiveQueryConfig);
        long limitLong = (long) ctx.getPageNum() * ctx.getPageSize();
        validateMergedPageLimit(ctx, limitLong, archiveQueryConfig);
        int limit = (int) limitLong;

        try {
            // 先拆分时间范围，再生成冷热各自的查询闭包；闭包内部持有独立 Query DTO。
            PageLoaders<T> loaders = buildMergedLoaders(req, ctx, archiveQueryConfig);

            // MERGED 需要全局排序后再本地分页，因此两侧都拉取当前页之前可能参与排序的数据。
            CompletableFuture<List<T>> hotListFut = CompletableFuture.supplyAsync(
                    ThreadUtil.wrapSupplier(() -> loaders.hotPage.load(0, limit)), archiveQueryExecutor);
            CompletableFuture<Long> hotCountFut = CompletableFuture.supplyAsync(
                    ThreadUtil.wrapSupplier(loaders.hotCount::count), archiveQueryExecutor);
            CompletableFuture<List<T>> coldListFut = CompletableFuture.supplyAsync(
                    ThreadUtil.wrapSupplier(() -> loadColdPageWithCache(req, loaders.coldPage, 0, limit, archiveQueryConfig)),
                    archiveQueryExecutor);
            CompletableFuture<Long> coldCountFut = CompletableFuture.supplyAsync(
                    ThreadUtil.wrapSupplier(loaders.coldCount::count), archiveQueryExecutor);

            CompletableFuture.allOf(hotListFut, hotCountFut, coldListFut, coldCountFut)
                    .get(timeoutMs, TimeUnit.MILLISECONDS);

            List<T> hot = hotListFut.join();
            List<T> cold = coldListFut.join();
            // 热冷时间范围已经互斥，正常情况下 count 可直接相加；去重仅作为异常重叠兜底。
            long total = hotCountFut.join() + coldCountFut.join();

            // 合并后按业务排序，再从合并结果中截取当前页。
            List<T> merged = mergeAndDeduplicate(hot, cold);
            merged.sort(sortComparator());

            int from = Math.min((ctx.getPageNum() - 1) * ctx.getPageSize(), merged.size());
            int to = Math.min(from + ctx.getPageSize(), merged.size());
            List<T> pageRecords = merged.subList(from, to);

            return buildPaging(pageRecords, total, ctx.getPageNum(), ctx.getPageSize());
        } catch (Exception e) {
            log.error("[{}] merged query timeout/failed uid={}", this.getClass().getSimpleName(), ctx.getUid(), e);
            throw new RuntimeException("归档查询超时或失败", e);
        } finally {
            // 恢复 req，避免后续日志、缓存 key 或调用方继续复用入参时看到拆分后的冷库时间范围。
            applyTimeRange(req, ctx.getTimeStart(), ctx.getTimeEnd());
        }
    }

    /**
     * MERGED 场景按冷热边界拆分时间条件，避免冷热数据窗口重叠时重复计数。
     * Repository 使用 BETWEEN 闭区间；为了表达冷库 create_at < boundary，
     * 冷库闭区间结束时间使用 boundary 前 1 毫秒。
     *
     * @param req 查询入参
     * @param ctx 查询上下文
     * @param archiveQueryConfig 本次查询使用的归档配置，用于计算冷热边界并构造冷数据加载器
     * @return 已分别绑定热库、冷库时间范围的查询加载器
     */
    private PageLoaders<T> buildMergedLoaders(R req, QueryContext ctx, ArchiveQueryConfig archiveQueryConfig) {
        Date boundary = hotRetentionBoundaryDate(archiveQueryConfig);
        Date requestStart = ctx.getTimeStart() == null ? QueryContext.epochStart() : ctx.getTimeStart();
        Date requestEnd = ctx.getTimeEnd() == null ? new Date() : ctx.getTimeEnd();

        // 边界当天属于热库：热库从 boundary 开始，冷库结束在 boundary 前。
        Date hotStart = max(requestStart, boundary);
        Date coldEndInclusive = new Date(boundary.getTime() - 1L);

        // buildLoaders 会立即把 req 转成各业务 Query DTO，因此后续改写 req 不会影响 hotLoaders。
        applyTimeRange(req, hotStart, requestEnd);
        PageLoaders<T> hotLoaders = buildLoaders(req, archiveQueryConfig);

        // 冷库仍复用原 Repository 的 BETWEEN 闭区间条件，所以传入的是闭区间结束时间。
        applyTimeRange(req, requestStart, coldEndInclusive);
        PageLoaders<T> coldLoaders = buildLoaders(req, archiveQueryConfig);

        return PageLoaders.of(
                hotLoaders.hotPage,
                hotLoaders.hotCount,
                coldLoaders.coldPage,
                coldLoaders.coldCount);
    }

    /**
     * 获取冷热边界日零点，边界当天属于热库。
     *
     * @param archiveQueryConfig 本次查询使用的归档配置；为空或保留天数非法时使用默认热库保留天数
     * @return 冷热边界日零点
     */
    private Date hotRetentionBoundaryDate(ArchiveQueryConfig archiveQueryConfig) {
        int hotRetentionDays = archiveQueryConfig == null
                || archiveQueryConfig.getHotRetentionDays() == null
                || archiveQueryConfig.getHotRetentionDays() <= 0
                ? 90 : archiveQueryConfig.getHotRetentionDays();

        // 与场景决策器保持一致：冷热边界为“今天零点 - hotRetentionDays”。
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -hotRetentionDays);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * 归档查询时间范围标准化。
     * 仅在配置开启且 queryArchivedData=true 时补齐缺失时间，避免影响存量纯热查询语义。
     *
     * @param ctx 原始查询上下文
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 标准化后的查询上下文
     */
    private QueryContext normalizeContext(QueryContext ctx, ArchiveQueryConfig archiveQueryConfig) {
        if (ctx == null || !shouldFillDefaultArchiveTimeRange(ctx, archiveQueryConfig)) {
            return ctx;
        }

        Date timeStart = ctx.getTimeStart();
        Date timeEnd = ctx.getTimeEnd();
        Date now = new Date();
        int defaultDays = defaultArchiveTimeRangeDays(archiveQueryConfig);

        if (timeStart == null && timeEnd == null) {
            timeEnd = now;
            timeStart = addDays(timeEnd, -defaultDays);
        } else if (timeEnd == null) {
            timeEnd = now;
        } else if (timeStart == null) {
            timeStart = addDays(timeEnd, -defaultDays);
        }

        QueryContext normalized = ctx.withTimeRange(timeStart, timeEnd);
        validateTimeRange(normalized);
        return normalized;
    }

    /**
     * 是否需要补齐归档查询默认时间范围。
     *
     * @param ctx 查询上下文
     * @param archiveQueryConfig 归档查询配置
     * @return true 表示需要按默认规则补齐时间
     */
    private boolean shouldFillDefaultArchiveTimeRange(QueryContext ctx, ArchiveQueryConfig archiveQueryConfig) {
        return archiveQueryConfig != null
                && Boolean.TRUE.equals(archiveQueryConfig.getDefaultArchiveTimeRangeEnabled())
                && Boolean.TRUE.equals(ctx.getQueryArchivedData())
                && (ctx.getTimeStart() == null || ctx.getTimeEnd() == null);
    }

    /**
     * 获取默认归档查询时间范围天数。
     *
     * @param archiveQueryConfig 归档查询配置
     * @return 默认时间范围天数
     */
    private int defaultArchiveTimeRangeDays(ArchiveQueryConfig archiveQueryConfig) {
        return archiveQueryConfig == null
                || archiveQueryConfig.getDefaultArchiveTimeRangeDays() == null
                || archiveQueryConfig.getDefaultArchiveTimeRangeDays() <= 0
                ? DEFAULT_ARCHIVE_TIME_RANGE_DAYS : archiveQueryConfig.getDefaultArchiveTimeRangeDays();
    }

    /**
     * 校验时间范围顺序。
     *
     * @param ctx 查询上下文
     */
    private void validateTimeRange(QueryContext ctx) {
        if (ctx == null || ctx.getTimeStart() == null || ctx.getTimeEnd() == null) {
            return;
        }
        if (ctx.getTimeStart().after(ctx.getTimeEnd())) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR,
                    "查询开始时间不能晚于结束时间");
        }
    }

    /**
     * 返回指定日期偏移若干天后的时间。
     *
     * @param base 基准时间
     * @param days 偏移天数
     * @return 偏移后的时间
     */
    private Date addDays(Date base, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(base);
        calendar.add(Calendar.DATE, days);
        return calendar.getTime();
    }

    /**
     * 返回两个时间中较晚的一个。
     * MERGED 场景计算热库开始时间时使用该方法，保证热库查询不会早于请求开始时间。
     *
     * @param left 候选时间
     * @param right 候选时间
     * @return 两个时间中较晚的时间
     */
    private Date max(Date left, Date right) {
        return left.before(right) ? right : left;
    }

    /**
     * 冷热数据按业务主键去重，热数据优先。
     * 先放入冷数据，再用热数据按相同 key 覆盖，保证同步窗口内重复记录返回热库版本。
     *
     * @param hot 热数据记录
     * @param cold 冷数据记录
     * @return 去重后的合并结果
     */
    private List<T> mergeAndDeduplicate(List<T> hot, List<T> cold) {
        Map<Object, T> keyed = new LinkedHashMap<>();
        List<T> unkeyed = new ArrayList<>();
        putRecords(keyed, unkeyed, cold);
        putRecords(keyed, unkeyed, hot);
        List<T> merged = Lists.newArrayListWithCapacity(keyed.size() + unkeyed.size());
        merged.addAll(keyed.values());
        merged.addAll(unkeyed);
        return merged;
    }

    /**
     * 将记录按去重 key 放入 keyed 集合，无法获取 key 的记录放入 unkeyed 集合。
     *
     * @param keyed 可按 key 去重的记录集合
     * @param unkeyed 无法按 key 去重的记录集合
     * @param records 待放入记录
     */
    private void putRecords(Map<Object, T> keyed, List<T> unkeyed, List<T> records) {
        if (records == null) {
            return;
        }
        for (T record : records) {
            Object key = deduplicateKey(record);
            if (key == null) {
                unkeyed.add(record);
            } else {
                keyed.put(key, record);
            }
        }
    }

    /**
     * 加载冷数据分页结果，并按查询条件、分页参数写入 Redis 缓存。
     *
     * @param req 查询入参
     * @param coldPage 冷数据分页加载器
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @return 冷数据分页结果
     */
    protected List<T> loadColdPageWithCache(R req, PageLoader<T> coldPage, int offset, int limit) {
        return loadColdPageWithCache(req, coldPage, offset, limit, configs.getArchiveQueryConfig());
    }

    /**
     * 加载冷数据分页结果，并按查询条件、分页参数写入 Redis 缓存。
     *
     * @param req 查询入参
     * @param coldPage 冷数据分页加载器
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 冷数据分页结果
     */
    protected List<T> loadColdPageWithCache(R req,
                                            PageLoader<T> coldPage,
                                            int offset,
                                            int limit,
                                            ArchiveQueryConfig archiveQueryConfig) {
        Long ttlSeconds = cacheTtlSeconds(archiveQueryConfig);
        if (ttlSeconds == null || ttlSeconds <= 0) {
            return coldPage.load(offset, limit);
        }
        String cacheKey = coldCacheKey(req, offset, limit);
        try {
            String cached = redisService.getString(cacheKey);
            if (cached != null) {
                return JSON.parseArray(cached, elementClass());
            }
        } catch (Exception e) {
            log.warn("[{}] cold query cache get failed, key={}", this.getClass().getSimpleName(), cacheKey, e);
        }
        List<T> result = coldPage.load(offset, limit);
        try {
            redisService.setStringSeconds(cacheKey, JSON.toJSONString(result), ttlSeconds);
        } catch (Exception e) {
            log.warn("[{}] cold query cache set failed, key={}", this.getClass().getSimpleName(), cacheKey, e);
        }
        return result;
    }

    /**
     * 获取归档查询超时时间。
     *
     * @param archiveQueryConfig 本次查询使用的归档配置；为空或未配置超时时使用默认值
     * @return 超时时间，单位毫秒
     */
    private long timeoutMs(ArchiveQueryConfig archiveQueryConfig) {
        return (archiveQueryConfig == null || archiveQueryConfig.getArchiveQueryTimeoutMs() == null)
                ? DEFAULT_TIMEOUT_MS : archiveQueryConfig.getArchiveQueryTimeoutMs();
    }

    /**
     * 获取不分页全量查询最大条数。
     *
     * @param archiveQueryConfig 本次查询使用的归档配置；为空或配置非法时使用默认上限
     * @return 最大查询条数
     */
    private int queryAllMaxSize(ArchiveQueryConfig archiveQueryConfig) {
        return (archiveQueryConfig == null
                || archiveQueryConfig.getQueryAllMaxSize() == null
                || archiveQueryConfig.getQueryAllMaxSize() <= 0)
                ? DEFAULT_QUERY_ALL_MAX_SIZE : archiveQueryConfig.getQueryAllMaxSize();
    }

    /**
     * 校验冷热聚合分页拉取上限，避免深分页导致冷热两侧各拉取大量数据。
     *
     * @param ctx 查询上下文，提供 pageNum/pageSize
     * @param limit MERGED 场景需要从冷热两侧预拉取的最大条数，即 pageNum * pageSize
     * @param archiveQueryConfig 本次查询使用的归档配置；为空或阈值非法时使用默认保护阈值
     */
    private void validateMergedPageLimit(QueryContext ctx, long limit, ArchiveQueryConfig archiveQueryConfig) {
        if (ctx.getPageNum() <= 0 || ctx.getPageSize() <= 0) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR,
                    "归档查询 pageNum/pageSize 必须大于 0");
        }
        int maxMergeFetchSize = maxMergeFetchSize(archiveQueryConfig);
        if (limit > maxMergeFetchSize) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR,
                    "冷热聚合查询范围过大，请缩小时间范围或降低页码");
        }
    }

    /**
     * 校验归档分页参数。
     * COLD_ONLY 和 MERGED 都会访问冷数据源，必须统一受 maxArchivePageSize 保护。
     *
     * @param scenario 本次查询场景
     * @param ctx 查询上下文，提供 pageNum/pageSize
     * @param archiveQueryConfig 本次查询使用的归档配置；为空或阈值非法时使用默认保护阈值
     */
    private void validateArchivePageSize(ArchiveQueryScenario scenario, QueryContext ctx, ArchiveQueryConfig archiveQueryConfig) {
        if (ArchiveQueryScenario.HOT_ONLY.equals(scenario)) {
            return;
        }
        if (ctx.getPageNum() <= 0 || ctx.getPageSize() <= 0) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR,
                    "归档查询 pageNum/pageSize 必须大于 0");
        }
        int maxPageSize = maxArchivePageSize(archiveQueryConfig);
        if (ctx.getPageSize() > maxPageSize) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR,
                    "归档查询 pageSize 不能超过 " + maxPageSize);
        }
    }

    /**
     * 校验冷存查询必填条件。
     * 只有 COLD_ONLY 和 MERGED 会访问 MySQL 冷存或 StarRocks；这些冷存查询必须携带 uid、开始时间和结束时间，
     * 避免缺少分区/用户条件时对冷存发起大范围扫描。
     *
     * @param scenario 本次查询场景
     * @param ctx 查询上下文，提供 uid 与时间范围
     */
    private void validateColdQueryRequired(ArchiveQueryScenario scenario, QueryContext ctx) {
        if (ArchiveQueryScenario.HOT_ONLY.equals(scenario)) {
            return;
        }
        if (StringUtils.isBlank(ctx.getUid()) || ctx.getTimeStart() == null || ctx.getTimeEnd() == null) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR,
                    "冷存查询必须同时传入 uid、开始时间和结束时间");
        }
    }

    /**
     * 获取归档查询最大分页大小。
     * 用于限制单次 DataManage 归档查询返回量，避免调用方通过超大 pageSize 放大冷数据源压力。
     *
     * @param archiveQueryConfig 本次查询使用的归档配置；为空或配置非法时使用默认分页上限
     * @return 允许的最大 pageSize
     */
    private int maxArchivePageSize(ArchiveQueryConfig archiveQueryConfig) {
        return (archiveQueryConfig == null
                || archiveQueryConfig.getMaxArchivePageSize() == null
                || archiveQueryConfig.getMaxArchivePageSize() <= 0)
                ? DEFAULT_MAX_ARCHIVE_PAGE_SIZE : archiveQueryConfig.getMaxArchivePageSize();
    }

    /**
     * 获取 MERGED 场景单侧最大预拉取条数。
     * MERGED 需要先拉取 pageNum * pageSize 条再全局排序，本方法用于限制深分页成本。
     *
     * @param archiveQueryConfig 本次查询使用的归档配置；为空或配置非法时使用默认预拉取上限
     * @return MERGED 场景允许的最大预拉取条数
     */
    private int maxMergeFetchSize(ArchiveQueryConfig archiveQueryConfig) {
        return (archiveQueryConfig == null
                || archiveQueryConfig.getMaxMergeFetchSize() == null
                || archiveQueryConfig.getMaxMergeFetchSize() <= 0)
                ? DEFAULT_MAX_MERGE_FETCH_SIZE : archiveQueryConfig.getMaxMergeFetchSize();
    }

    /**
     * 获取冷数据查询缓存 TTL。
     *
     * @param archiveQueryConfig 本次查询使用的归档配置；为空时视为不启用冷数据缓存
     * @return 缓存 TTL，单位秒；返回 null 或小于等于 0 时不缓存
     */
    private Long cacheTtlSeconds(ArchiveQueryConfig archiveQueryConfig) {
        return archiveQueryConfig == null ? null : archiveQueryConfig.getArchiveCacheTtlSeconds();
    }

    /**
     * 获取本次归档查询配置的数据源类型，用于日志观测。
     *
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 冷数据源类型
     */
    private String datasource(ArchiveQueryConfig archiveQueryConfig) {
        return archiveQueryConfig == null ? null : archiveQueryConfig.getArchiveDatasourceType();
    }

    /**
     * 生成冷数据分页查询缓存 key。
     *
     * @param req 查询入参
     * @param offset 分页偏移量
     * @param limit 分页大小
     * @return Redis 缓存 key
     */
    private String coldCacheKey(R req, int offset, int limit) {
        String raw = this.getClass().getName() + "|" + offset + "|" + limit + "|" + JSON.toJSONString(req);
        return "repayengine:archive_query:cold:" + Md5Util.md5Encode(raw, StandardCharsets.UTF_8.name());
    }

    /**
     * 构建统一分页结果。
     *
     * @param records 当前页记录
     * @param total 总记录数
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    private PagingResult<T> buildPaging(List<T> records, long total, int pageNum, int pageSize) {
        PagingResult<T> result = new PagingResult<>();
        result.setPage(pageNum);
        result.setPageSize(pageSize);
        result.setRecordCount(total);
        int pageCount = pageSize <= 0 ? 0 : (int) ((total + pageSize - 1) / pageSize);
        result.setPageCount(pageCount);
        result.setHasMore(pageNum < pageCount);
        result.setRecords(records);
        return result;
    }

    /**
     * 冷热分页加载闭包。
     *
     * @param <T> 查询记录类型
     */
    @FunctionalInterface
    public interface PageLoader<T> {
        /**
         * 按分页参数加载记录。
         *
         * @param offset 分页偏移量
         * @param limit 分页大小
         * @return 记录列表
         */
        List<T> load(int offset, int limit);
    }

    /**
     * 冷热计数加载闭包。
     */
    @FunctionalInterface
    public interface CountLoader {
        /**
         * 查询记录总数。
         *
         * @return 记录总数
         */
        long count();
    }

    /**
     * 通用查询上下文。
     */
    public static final class QueryContext {
        private final String uid;
        private final Date timeStart;
        private final Date timeEnd;
        private final Boolean queryArchivedData;
        private final int pageNum;
        private final int pageSize;
        /** 排序方向，null 时默认 DESC。 */
        private final Order order;
        /** 排序字段，null 时由各子类 Repository 使用默认字段。 */
        private final String orderParam;

        private QueryContext(String uid, Date timeStart, Date timeEnd,
                             Boolean queryArchivedData, Integer pageNum, Integer pageSize,
                             Order order, String orderParam) {
            this.uid = uid;
            this.timeStart = timeStart;
            this.timeEnd = timeEnd;
            this.queryArchivedData = queryArchivedData;
            this.pageNum = pageNum == null ? 1 : pageNum;
            this.pageSize = pageSize == null ? 10 : pageSize;
            this.order = order;
            this.orderParam = orderParam;
        }

        /**
         * 创建不指定排序信息的查询上下文。
         *
         * @param uid 用户标识
         * @param timeStart 查询开始时间
         * @param timeEnd 查询结束时间
         * @param queryArchivedData 是否查询归档数据
         * @param pageNum 页码
         * @param pageSize 每页条数
         * @return 查询上下文
         */
        public static QueryContext of(String uid, Date timeStart, Date timeEnd,
                                      Boolean queryArchivedData, Integer pageNum, Integer pageSize) {
            return new QueryContext(uid, timeStart, timeEnd, queryArchivedData, pageNum, pageSize, null, null);
        }

        /**
         * 创建包含排序信息的查询上下文。
         *
         * @param uid 用户标识
         * @param timeStart 查询开始时间
         * @param timeEnd 查询结束时间
         * @param queryArchivedData 是否查询归档数据
         * @param pageNum 页码
         * @param pageSize 每页条数
         * @param order 排序方向
         * @param orderParam 排序字段
         * @return 查询上下文
         */
        public static QueryContext of(String uid, Date timeStart, Date timeEnd,
                                      Boolean queryArchivedData, Integer pageNum, Integer pageSize,
                                      Order order, String orderParam) {
            return new QueryContext(uid, timeStart, timeEnd, queryArchivedData, pageNum, pageSize, order, orderParam);
        }

        private QueryContext withTimeRange(Date timeStart, Date timeEnd) {
            return new QueryContext(uid, timeStart, timeEnd, queryArchivedData, pageNum, pageSize, order, orderParam);
        }

        /**
         * 获取用户标识。
         *
         * @return 用户标识
         */
        public String getUid() { return uid; }

        /**
         * 获取查询开始时间。
         *
         * @return 查询开始时间
         */
        public Date getTimeStart() { return timeStart; }

        /**
         * 获取查询结束时间。
         *
         * @return 查询结束时间
         */
        public Date getTimeEnd() { return timeEnd; }

        /**
         * 获取是否查询归档数据。
         *
         * @return 是否查询归档数据
         */
        public Boolean getQueryArchivedData() { return queryArchivedData; }

        /**
         * 获取页码。
         *
         * @return 页码
         */
        public int getPageNum() { return pageNum; }

        /**
         * 获取每页条数。
         *
         * @return 每页条数
         */
        public int getPageSize() { return pageSize; }

        /**
         * 获取排序方向。
         *
         * @return 排序方向
         */
        public Order getOrder() { return order; }

        /**
         * 获取排序字段。
         *
         * @return 排序字段
         */
        public String getOrderParam() { return orderParam; }

        /**
         * 计算当前页对应的分页偏移量。
         *
         * @return 分页偏移量
         */
        public int offset() {
            return (pageNum - 1) * pageSize;
        }

        private static Date epochStart() {
            Calendar c = Calendar.getInstance();
            c.clear();
            c.set(1970, Calendar.JANUARY, 1, 0, 0, 0);
            return c.getTime();
        }

        /**
         * 排序方向枚举，与 BasePagingWithTimeDef.Order 语义一致。
         */
        public enum Order {
            ASC, DESC
        }
    }

    /**
     * 冷热四个查询闭包的集合。
     *
     * @param <T> 查询记录类型
     */
    public static final class PageLoaders<T> {
        final PageLoader<T> hotPage;
        final CountLoader hotCount;
        final PageLoader<T> coldPage;
        final CountLoader coldCount;

        private PageLoaders(PageLoader<T> hotPage, CountLoader hotCount,
                            PageLoader<T> coldPage, CountLoader coldCount) {
            this.hotPage = hotPage;
            this.hotCount = hotCount;
            this.coldPage = coldPage;
            this.coldCount = coldCount;
        }

        /**
         * 创建冷热分页和计数加载器集合。
         *
         * @param hotPage 热库分页加载器
         * @param hotCount 热库计数加载器
         * @param coldPage 冷库分页加载器
         * @param coldCount 冷库计数加载器
         * @param <T> 查询记录类型
         * @return 加载器集合
         */
        public static <T> PageLoaders<T> of(PageLoader<T> hotPage, CountLoader hotCount,
                                            PageLoader<T> coldPage, CountLoader coldCount) {
            return new PageLoaders<>(hotPage, hotCount, coldPage, coldCount);
        }
    }
}
