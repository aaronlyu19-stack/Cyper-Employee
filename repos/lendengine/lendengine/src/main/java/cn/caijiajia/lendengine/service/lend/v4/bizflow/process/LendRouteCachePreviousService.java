package cn.caijiajia.lendengine.service.lend.v4.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.FundInfoV3;
import cn.caijiajia.lendengine.common.bo.LendRouteCacheBo;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendRouteCacheStatusEnum;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitorLendRouteV4;
import cn.caijiajia.lendengine.lendapply.service.routecache.ILendRouteCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.req.LendRouteCacheFetchReq;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheFetchResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheLaunchCheckResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.service.LendRouteCacheChecker;
import cn.caijiajia.lendengine.lendapply.service.routecache.util.LendRouteCacheBuilder;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.CusStrategyV3Service;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.service.lend.v4.bizflow.constants.LendRouteBizFlowFactEnum;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 借款路由缓存前置处理服务
 * <p>
 * 该服务是借款路由流程（V4）中的前置节点，负责在执行路由计算之前检查和获取路由缓存。
 * 通过缓存机制减少重复的路由计算，提升系统性能和用户体验。
 * <p>
 * 核心功能：
 * <p>
 * 路由缓存检查：判断是否启用缓存以及缓存是否有效
 * 分布式锁控制：通过分布式锁防止缓存击穿和并发问题
 * 缓存获取：从缓存中获取之前成功的路由结果
 * 多维度校验：头寸校验、额度校验，确保缓存结果仍然有效
 * 灰度控制：通过功能开关控制缓存功能的灰度发布
 * <p>
 * <p>
 * 处理流程：
 * <p>
 * 1. 前置检查：判断是否启用缓存、是否命中灰度开关
 * 2. 分布式加锁：获取分布式锁，防止并发获取缓存
 * 3. 获取缓存：从缓存中查询路由结果
 * 4. 缓存校验：
 * - 检查缓存状态（VALID/INVALID）
 * - 头寸校验（TC Validation）：验证资方产品头寸是否充足
 * - 额度校验（Limit Validation）：验证用户额度是否变化
 * 5. 使用缓存：如果所有校验通过，使用缓存结果，跳过路由计算
 * 6. 释放锁：在 finally 块中释放分布式锁
 * <p>
 * <p>
 * 缓存失效场景：
 * <p>
 * 缓存不存在或已过期
 * 头寸不足：资方产品额度已用完
 * 额度变化：用户可用额度发生变化（借款、还款等）
 * 灰度开关关闭：功能降级
 * <p>
 * <p>
 * 性能优化：
 * <p>
 * 缓存命中率统计：通过 cacheHitCount 和 routeCount 计算命中率
 * 分布式锁降级：加锁失败不阻塞业务，继续执行路由流程
 * 灰度放量控制：基于用户 uid 精确控制功能开启范围
 * <p>
 * <p>
 * 线程安全：
 * <p>
 * 使用 AtomicLong 保证计数器的线程安全
 * 分布式锁确保同一用户同一参数的路由请求串行执行
 * 锁与线程绑定，unlock() 必须在获取锁的同一线程调用
 *
 * @author LendEngine Team
 * @see BizFlowLendService 业务流程服务基类
 * @see ILendRouteCacheOperation 路由缓存操作接口
 * @see DistributedLock 分布式锁服务
 * @since V4
 */
@Slf4j
@Service
public class LendRouteCachePreviousService extends BizFlowLendService {

    /**
     * 缓存命中次数计数器（原子性保证）
     * 用于统计路由缓存的命中次数，配合 routeCount 计算缓存命中率
     */
    private final AtomicLong cacheHitCount = new AtomicLong(0);

    /**
     * 路由总次数计数器（原子性保证）
     * 记录所有执行路由的次数，用于计算缓存命中率
     * 命中率计算公式：cacheHitCount / routeCount * 100%
     */
    private final AtomicLong routeCount = new AtomicLong(0);

    /**
     * 分布式锁服务
     * 用于在获取缓存前加锁，防止并发场景下的缓存击穿
     * 注意：unlock() 必须在获取锁的同一线程中调用
     */
    @Autowired
    protected DistributedLock distributedLock;

    /**
     * 路由缓存操作服务
     * 提供缓存的查询、保存、失效等操作
     */
    @Autowired
    private ILendRouteCacheOperation lendRouteCacheOperation;

    /**
     * 全局配置服务
     * 提供路由配置、功能开关配置等
     */
    @Autowired
    private Configs configs;

    /**
     * 客户策略服务（V3）
     * 用于查询用户额度信息，进行额度校验
     */
    @Autowired
    private CusStrategyV3Service cusStrategyV3Service;

    @Override
    public String getBizNodeName() {
        return "借款路由缓存前置处理";
    }

    /**
     * 执行路由缓存前置处理逻辑
     * <p>
     * 这是 BizFlow 流程中的核心处理方法，负责在路由计算之前尝试从缓存中获取结果。
     * 如果缓存命中且有效，则跳过后续的路由计算节点，直接使用缓存结果。
     * <p>
     * 处理流程：
     * <p>
     * 1. 初始化：设置 USE_CACHED_ROUTE_RESULT 为 false
     * 2. 前置检查：
     * - 调用 LendRouteCacheChecker.launchCheck() 检查缓存是否启用
     * - 调用 shouldFetchRouteCache() 检查灰度开关
     * - 任一检查失败，直接返回，继续执行后续路由流程
     * 3. 分布式加锁：
     * - 调用 fetchCacheLock() 获取分布式锁
     * - 防止并发场景下的缓存击穿
     * 4. 获取缓存：
     * - 调用 fetchCache() 从缓存中查询路由结果
     * - 检查缓存状态（VALID/INVALID）
     * 5. 多维度校验：
     * - 头寸校验（tcValidation）：验证资方产品头寸是否充足
     * - 额度校验（limitValidation）：验证用户额度是否变化
     * 6. 使用缓存：
     * - 所有校验通过后，将缓存的路由结果设置到 context 中
     * - 设置 USE_CACHED_ROUTE_RESULT 为 true，标记使用了缓存
     * - 增加缓存命中计数
     * 7. 释放锁：
     * - 在 finally 块中释放分布式锁，确保锁一定会被释放
     * <p>
     * <p>
     * 缓存命中判定：
     * <p>
     * 缓存存在且状态为 VALID
     * 头寸校验通过（资方产品有足够额度）
     * 额度校验通过（用户额度未变化）
     * <p>
     * <p>
     * 缓存失效处理：
     * <p>
     * 任一校验失败，设置缓存状态为 INVALID
     * 记录失效原因到 lendRouteCacheBo.headCacheDesc
     * 返回成功，继续执行后续的正常路由流程
     * <p>
     * <p>
     * 关键字段说明：
     * <p>
     * USE_CACHED_ROUTE_RESULT：BizFlow 事实，标记是否使用了缓存结果
     * headCacheStatus：缓存状态枚举（VALID/INVALID）
     * headCacheDesc：缓存失效原因描述
     *
     * @param processContext BizFlow 流程上下文，用于传递事实和控制流程
     * @param context        路由上下文，包含路由请求参数和路由结果
     * @return ProcessResult 处理结果，总是返回成功，由 BizFlow 决定是否继续执行后续节点
     * @see LendRouteCacheChecker#launchCheck 前置检查
     * @see #fetchCacheLock 获取分布式锁
     * @see #fetchCache 获取缓存
     * @see #tcValidation 头寸校验
     * @see #limitValidation 额度校验
     */
    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        // 初始化：默认不使用缓存结果
        BizFlowContextUtils.addFact(processContext, LendRouteBizFlowFactEnum.USE_CACHED_ROUTE_RESULT, Boolean.FALSE);
        LendRouteV3Bo lendRouteBoV3 = context.getLendRouteBoV3();
        LendRouteCacheBo lendRouteCacheBo = context.fetchLendRouteCacheBo();

        // 前置检查：缓存是否启用 + 灰度开关是否开启
        LendRouteCacheLaunchCheckResp previousCheckResp = LendRouteCacheChecker.launchCheck(lendRouteBoV3);
        if (!previousCheckResp.isCacheEnabled() || !shouldFetchRouteCache(lendRouteBoV3)) {
            // 检查未通过，记录原因，继续执行后续路由流程
            LendRouteCacheBuilder.assembleLendRouteCacheBoForPreviousCheckInvalid(lendRouteCacheBo, previousCheckResp);
            return createSuccessProcessResult();
        }
        // 记录路由次数，用于计算缓存命中率统计
        routeCount.incrementAndGet();
        // 获取缓存前获取分布式锁，防止并发缓存击穿
        boolean lock = fetchCacheLock(lendRouteBoV3);
        try {
            // 从缓存中获取路由结果
            LendRouteCacheFetchResp resp = fetchCache(lendRouteBoV3);
            // 将缓存查询响应组装到 lendRouteCacheBo 中
            LendRouteCacheBuilder.assembleLendRouteCacheBoForPreviousFetchCacheResp(lendRouteCacheBo, resp);
            LendRouteCacheResp cacheResp = resp.getCacheResp();
            LendRouteContextV3 data = cacheResp.getData();

            // 1. 检查缓存状态是否为 VALID
            if (LendRouteCacheStatusEnum.VALID != lendRouteCacheBo.getHeadCacheStatus()) {
                // 缓存状态无效（INVALID 或其他状态），记录日志，返回继续执行后续路由流程
                LeLogMonitorLendRouteV4.lendRouteV4CacheHead(context);
                return createSuccessProcessResult();
            }

            // 2. 头寸校验：验证缓存的资方产品是否还有足够头寸
            if (!tcValidation(data.getFundInfoV3(), data.getLendRouteV3Resp(), lendRouteCacheBo)) {
                // 头寸校验失败，记录日志，返回继续执行后续路由流程
                LeLogMonitorLendRouteV4.lendRouteV4CacheHead(context);
                return createSuccessProcessResult();
            }

            // 3. 额度校验：验证用户额度是否发生变化
            // REQ-26756：用户在缓存期间可能进行了借款或还款，导致额度变化，此时不能使用缓存
            List<GetLimitResp> limitResult = cusStrategyV3Service.queryLimitResult(lendRouteBoV3, context);
            if (limitValidation(data, limitResult)) {
                // 额度变化，设置缓存状态为 INVALID，记录日志，返回继续执行后续路由流程
                lendRouteCacheBo.setHeadCacheStatus(LendRouteCacheStatusEnum.INVALID);
                LeLogMonitorLendRouteV4.lendRouteV4CacheHead(context);
                return createSuccessProcessResult();
            }

            // 4. 所有校验通过，使用缓存结果
            // 标记使用了缓存结果，后续的路由计算节点将被跳过
            BizFlowContextUtils.addFact(processContext, LendRouteBizFlowFactEnum.USE_CACHED_ROUTE_RESULT, Boolean.TRUE);
            // 将缓存的路由结果设置到 context 中
            context.setLendRouteBoV3(data.getLendRouteBoV3());
            context.setFundInfoV3(data.getFundInfoV3());
            context.setLendRouteV3Resp(data.getLendRouteV3Resp());
            context.setCustomerStrategyV3Bo(data.getCustomerStrategyV3Bo());
            context.setProcess(data.getProcess());
            context.setInvokeSeq(data.getInvokeSeq());
            // 增加缓存命中计数
            cacheHitCount.incrementAndGet();
            // 记录监控日志
            LeLogMonitorLendRouteV4.lendRouteV4CacheHead(context);
            // 记录缓存命中信息和命中率
            LELog.info(log, () -> LogPayLoad.of(lendRouteBoV3.getUid() + "用户路由缓存命中，命中率：" + cacheHitCount.get() * 100.0 / routeCount.get(),
                    context.getLendRouteBoV3().getBizSerial()));
            return createSuccessProcessResult();
        } finally {
            // 在 finally 块中释放锁，确保锁一定会被释放，避免死锁
            if (lock) {
                // 构建分布式锁的 key，与获取锁时使用相同的 key 生成逻辑
                // key 格式：LENDENGINE:V4:ROUTE:LOCK:{bizSerial}:{hashKey}
                // hashKey 是根据路由参数（uid、bizType、lendAmount、stage 等）计算的 SHA256 哈希值
                String lockKey = LendRouteV3Utils.buildOrGetLockKey(lendRouteBoV3);
                // 释放分布式锁
                // 注意：unlock 方法必须在获取锁的同一线程中调用，否则会抛出 IllegalMonitorStateException
                // Redisson 使用 Thread.currentThread().getId() 验证锁的持有者
                distributedLock.unlock(lockKey);
            }
        }
    }

    /**
     * 获取缓存前加锁
     *
     * <p>在获取路由缓存之前尝试获取分布式锁，防止并发场景下的缓存击穿和数据不一致。
     * 该方法是异步路由功能的关键组成部分，通过分布式锁实现了对路由缓存的并发控制。</p>
     *
     * <p><b>关键步骤：</b></p>
     * <ol>
     *   <li>构建锁的 key（格式：LENDENGINE:V4:ROUTE:LOCK:{bizSerial}:{hashKey}）</li>
     *   <li>尝试获取分布式锁，设置等待超时时间（leaseTime=0 表示不自动过期）</li>
     *   <li>记录获取锁的耗时，用于性能监控</li>
     *   <li>加锁失败时记录警告日志，但不阻塞业务流程</li>
     * </ol>
     *
     * <p><b>锁机制说明：</b></p>
     * <ul>
     *   <li><b>锁粒度：</b>基于 bizSerial + hashKey，相同参数的路由请求共享同一把锁</li>
     *   <li><b>等待超时：</b>通过 cacheGetWaitLockMills 配置，超时后返回 false（降级策略）</li>
     *   <li><b>持有超时：</b>设置为 0，表示锁不会自动过期，必须通过 unlock() 显式释放</li>
     *   <li><b>锁类型：</b>使用 Redisson 分布式锁（RedissonMultiLock），支持跨 JVM 的并发控制</li>
     *   <li><b>线程绑定：</b>锁与获取它的线程绑定，unlock() 必须在同一线程调用</li>
     * </ul>
     *
     * <p><b>降级策略：</b></p>
     * <ul>
     *   <li>加锁失败时返回 false，但不抛出异常</li>
     *   <li>业务流程继续执行，只是可能存在缓存并发问题</li>
     *   <li>记录警告日志，便于监控和排查问题</li>
     * </ul>
     *
     * <p><b>设计考量：</b></p>
     * <ul>
     *   <li><b>加锁失败不阻塞业务：</b>降低锁对系统可用性的影响</li>
     *   <li><b>leaseTime=0 的考量：</b>确保锁在业务逻辑执行期间不会自动过期，避免并发问题</li>
     *   <li><b>必须显式解锁：</b>在 finally 块中调用 unlock()，确保锁一定会被释放</li>
     *   <li><b>配置化超时时间：</b>便于根据实际情况调优</li>
     * </ul>
     *
     * @param lendRouteBoV3 借款路由请求对象，包含 uid、bizSerial 等信息
     * @return true - 成功获取锁；false - 获取锁失败（超时或异常）
     * @see LendRouteV3Utils#buildOrGetLockKey(LendRouteV3Bo) 锁 key 构建方法
     * @see LendRouteV4Config.LendRoute#getCacheGetWaitLockMills() 锁等待超时配置
     */
    private boolean fetchCacheLock(LendRouteV3Bo lendRouteBoV3) {
        if (BooleanUtils.isNotTrue(lendRouteBoV3.getFirstTimeRoute())) {
            // 非首次路由不加锁
            return false;
        }
        // 1. 构建分布式锁的 key，key 格式：LENDENGINE:V4:ROUTE:LOCK:{bizSerial}:{hashKey}
        // hashKey 是根据路由参数（uid、bizType、lendAmount、stage 等）计算的 SHA256 哈希值
        // 相同参数的请求会得到相同的 lockKey，从而互斥执行
        String lockKey = LendRouteV3Utils.buildOrGetLockKey(lendRouteBoV3);

        // 2. 获取锁的超时配置
        LendRouteV4Config.LendRoute lendRoute = configs.getLendRouteV4Config().getLendRoute();
        long start = System.currentTimeMillis();
        // 3. 尝试获取分布式锁
        // - 第一个参数 waitTime：等待锁的最大时间（毫秒）
        // - 第二个参数 leaseTime：持有锁的自动过期时间（毫秒）
        // - 如果在 waitTime 内未获取到锁，方法返回 false，不抛出异常（降级策略）
        boolean b = distributedLock.tryLockV1(lockKey, lendRoute.getCacheGetWaitLockMills(), lendRoute.getCacheLockLeaseTimeMills());
        // 记录成功获取锁的耗时，用于性能监控和调优
        LELog.info(log, () -> LogPayLoad.of("借款路由获取缓存前获取锁时间:{},获取锁结果：{}", System.currentTimeMillis() - start, b));
        if (!b) {
            // 锁获取失败，记录警告日志，但不抛出异常，继续执行
            LELog.warn(log, null, () -> LogPayLoad.of("借款路由取缓存前获取锁失败，获取锁超时", String.format("lockKey=%s, uid=%s, bizSerial=%s",
                    lockKey,
                    lendRouteBoV3.getUid(),
                    lendRouteBoV3.getBizSerial()
            )));
            return false;
        }
        return b;
    }

    /**
     * 检查是否需要获取路由缓存
     *
     * <p>该方法通过灰度功能开关控制路由缓存功能是否对当前用户生效。
     * 这是路由缓存流程的前置判断，用于灰度发布和功能降级控制。</p>
     *
     * <p><b>判断逻辑：</b></p>
     * <ul>
     *   <li>检查 LEFunSwitchCode.LEND_ROUTE_ASYNC_SWITCH 功能开关</li>
     *   <li>基于用户 uid 进行灰度放量，支持按比例开启</li>
     *   <li>未命中灰度的用户不走缓存逻辑，确保系统稳定性</li>
     * </ul>
     *
     * <p><b>设计考虑：</b></p>
     * <ul>
     *   <li><b>灰度控制：</b>使用灰度开关逐步放量，降低新功能上线风险</li>
     *   <li><b>用户级别控制：</b>基于 uid 精确控制，支持白名单和按比例放量</li>
     *   <li><b>快速降级：</b>出现问题时可通过配置中心快速关闭功能</li>
     *   <li><b>独立方法：</b>提取为独立方法，便于单元测试和复用</li>
     * </ul>
     *
     * @param lendRouteBoV3 借款路由请求对象，包含 uid 用于灰度判断
     * @return true - 需要获取缓存（功能开关已开启）；false - 不需要获取缓存（功能开关未开启）
     * @see LEFunSwitchCode#LEND_ROUTE_ASYNC_SWITCH 路由缓存功能开关
     * @see LEGraySwitchUtil#isSwitchOn 灰度开关判断工具
     */
    private boolean shouldFetchRouteCache(LendRouteV3Bo lendRouteBoV3) {
        // 检查灰度功能开关是否对当前用户生效
        // 通过灰度开关可以逐步放量，控制功能上线风险
        return LEGraySwitchUtil.isSwitchOn(
                LEFunSwitchCode.LEND_ROUTE_ASYNC_SWITCH,
                lendRouteBoV3.getUid(),
                configs.getFunGraySwitchNew());
    }

    /**
     * 头寸校验（TC Validation）
     * <p>
     * 该方法用于验证缓存中的路由结果是否仍然有足够的头寸（资金）可用。
     * 头寸是指资方可提供的贷款额度，会随着放款而减少，因此需要实时校验。
     * <p>
     * 校验逻辑：
     * <p>
     * 从缓存的路由结果中获取资方和产品信息（assetBank-assetProductId）
     * 检查该资方产品是否在当前可用头寸列表（processAfterTc）中
     * 如果不在列表中，说明头寸已不足，缓存结果失效
     * <p>
     * <p>
     * 失效场景：
     * <p>
     * 资方额度用尽：该资方的贷款额度已被其他用户使用完
     * 产品下线：该产品已停止放款
     * 风控限制：风控策略调整，该资方产品暂停服务
     * <p>
     * <p>
     * 处理策略：
     * <p>
     * 校验通过：返回 true，可以使用缓存结果
     * 校验失败：设置缓存状态为 INVALID，记录失效原因，返回 false，触发重新路由
     *
     * @param fundInfoV3       当前资方信息，包含 processAfterTc（头寸校验后可用的资方产品列表）
     * @param lendRouteV3Resp  缓存中的路由结果，包含 assetBank 和 assetProductId
     * @param lendRouteCacheBo 路由缓存业务对象，用于记录缓存状态和失效原因
     * @return true - 头寸校验通过，缓存结果可用；false - 头寸校验失败，缓存结果失效
     */
    private boolean tcValidation(FundInfoV3 fundInfoV3, LendRouteV3Resp lendRouteV3Resp, LendRouteCacheBo lendRouteCacheBo) {
        String cacheRouteResult = lendRouteV3Resp.getAssetBank() + "-" + lendRouteV3Resp.getAssetProductId();
        if (fundInfoV3.getProcessAfterTc().contains(cacheRouteResult)) {
            return true;
        }
        lendRouteCacheBo.setHeadCacheStatus(LendRouteCacheStatusEnum.INVALID);
        lendRouteCacheBo.setHeadCacheDesc("缓存的路由结果无头寸 : " + cacheRouteResult);
        return false;
    }

    /**
     * 获取路由缓存
     *
     * <p>该方法用于从缓存中获取之前成功路由的结果，避免重复执行路由计算，提升系统性能。</p>
     *
     * <p><b>工作流程：</b></p>
     * <ol>
     *   <li>构建缓存查询请求（LendRouteCacheFetchReq），包含路由参数</li>
     *   <li>调用 lendRouteCacheOperation.fetch() 从缓存中查询</li>
     *   <li>返回缓存查询结果（LendRouteCacheFetchResp），包含缓存状态和数据</li>
     * </ol>
     *
     * <p><b>缓存键构成：</b></p>
     * <ul>
     *   <li>基于路由参数生成，包括 uid、bizType、lendAmount、stage 等</li>
     *   <li>相同参数的请求会命中同一缓存项</li>
     * </ul>
     *
     * <p><b>返回结果：</b></p>
     * <ul>
     *   <li><b>缓存命中：</b>返回完整的路由上下文（LendRouteContextV3），包括资方、产品、还款计划等</li>
     *   <li><b>缓存未命中：</b>返回空结果或状态码，触发正常路由流程</li>
     *   <li><b>缓存失效：</b>返回失效状态，需要重新路由</li>
     * </ul>
     *
     * @param lendRouteBoV3 借款路由请求对象，包含路由所需的所有参数
     * @return LendRouteCacheFetchResp 缓存查询响应，包含缓存状态和数据
     * @see ILendRouteCacheOperation#fetch 缓存查询接口
     */
    private LendRouteCacheFetchResp fetchCache(LendRouteV3Bo lendRouteBoV3) {
        LendRouteCacheFetchReq req = LendRouteCacheFetchReq.builder()
                .lendRouteBo(lendRouteBoV3)
                .build();
        return lendRouteCacheOperation.fetch(req);
    }


    /**
     * 额度验证
     *
     * <p>该方法用于比较缓存中的可用额度和实时获取的可用额度，以确定额度是否发生变化。
     * 这是路由缓存校验的重要环节，确保使用缓存时用户额度未发生变化。</p>
     *
     * <p><b>验证逻辑：</b></p>
     * <ol>
     *   <li>获取缓存中保存的可用额度（availableMaxLimit）</li>
     *   <li>如果缓存额度为 null，说明缓存数据不完整，返回 true（额度已变化）</li>
     *   <li>获取实时的可用额度，从 limitResult 列表的第一个元素中获取</li>
     *   <li>如果实时额度获取失败（列表为空或元素为 null），返回 true（额度不可用，视为变化）</li>
     *   <li>比较缓存额度和实时额度是否相等，不相等则返回 true</li>
     * </ol>
     *
     * <p><b>返回值说明：</b></p>
     * <ul>
     *   <li><b>true：</b>额度发生变化，需要重新路由，不能使用缓存</li>
     *   <li><b>false：</b>额度未变化，可以安全使用缓存结果</li>
     * </ul>
     *
     * <p><b>边界情况处理：</b></p>
     * <ul>
     *   <li><b>缓存额度为 null：</b>认为额度已变化，保守处理</li>
     *   <li><b>实时额度列表为空：</b>使用 filter(!list.isEmpty()) 避免 IndexOutOfBoundsException</li>
     *   <li><b>实时额度为 null：</b>返回 null 而非默认值 0，语义更准确（额度不可用 vs 额度为0）</li>
     * </ul>
     *
     * <p><b>使用场景：</b></p>
     * <ul>
     *   <li>用户在路由缓存期间进行了借款或还款操作，导致额度变化</li>
     *   <li>风控策略调整，导致用户额度重新评估</li>
     *   <li>额度数据获取失败，返回空列表或 null</li>
     * </ul>
     *
     * <p><b>改进说明（Bug#6修复）：</b></p>
     * <ul>
     *   <li>添加了 .filter(list -> !list.isEmpty()) 检查，避免空列表调用 get(0) 抛出异常</li>
     *   <li>将默认值从 0 改为 null，更准确地表示"额度不可用"的情况</li>
     *   <li>增加了对 null 的显式检查，提高代码健壮性</li>
     * </ul>
     *
     * @param cacheData   缓存数据，包含之前的贷款路线信息和额度信息
     * @param limitResult 实时获取的贷款限制结果列表，通常包含用户当前的风控额度
     * @return true - 额度发生变化或不可用，需要重新路由；false - 额度未变化，可以使用缓存
     * @see GetLimitResp#getRiskAvailableAcl() 风控可用额度字段
     */
    private boolean limitValidation(LendRouteContextV3 cacheData, List<GetLimitResp> limitResult) {
        // 1. 获取缓存中保存的可用额度
        Integer cacheAvailableLimit = cacheData.getLendRouteBoV3().getAvailableMaxLimit();
        if (cacheAvailableLimit == null) {
            // 缓存额度为 null，认为数据不完整，需要重新路由
            return true;
        }

        // 2. 实时获取可用额度，处理多种边界情况
        Integer availableLimit = Optional.ofNullable(limitResult)
                .filter(list -> !list.isEmpty())
                .map(list -> list.get(0))
                .map(GetLimitResp::getRiskAvailableAcl)
                .orElse(null);

        // 3. 如果实时额度不可用，认为额度发生变化
        // 使用 null 表示"额度不可用"比使用 0 更准确（0 可能是真实的额度值）
        if (availableLimit == null) {
            return true;
        }

        // 4. 比较缓存额度和实时额度是否相等
        // 不相等则返回 true，表示额度发生了变化，需要重新路由
        return !cacheAvailableLimit.equals(availableLimit);
    }
}
