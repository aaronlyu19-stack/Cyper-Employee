package cn.caijiajia.fundcore.job.bybank.qinnobank;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.job.ContractSyncJobParamBo;
import cn.caijiajia.fundcore.bo.job.ContractSyncResultBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.enums.ContractSyncModeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 协议号批量同步 Job（通用，支持所有资金方）。
 *
 * <p>背景：放款成功后，需要将银行侧返回的协议号（contractNo）回写到本地订单。
 * 由于部分资金方在放款回调中不返回协议号，需要通过此 Job 批量查询并同步。</p>
 *
 * <h3>Job 参数格式</h3>
 * <p>bank 前缀由 {@code JobAspect} 自动剥离，以下为剥离后的参数部分：</p>
 * <ul>
 *   <li><b>正常同步</b>：{@code QINNOBANK,batchSize=10000}（默认模式，从 stage_order 表分页扫描）</li>
 *   <li><b>补偿重试</b>：{@code QINNOBANK,mode=retry}（分批消费 Redis 重试队列，成功即成功，失败即丢弃）</li>
 *   <li><b>按订单重试</b>：{@code QINNOBANK,mode=order,orderNos=ORD001;ORD002}（运维手动指定订单号）</li>
 * </ul>
 *
 * <h3>Redis Key 说明</h3>
 * <ul>
 *   <li>游标 key：{@code fundcore:contract_sync:cursor:{bank}} —— 记录分页断点，值为最后处理的 id 或 "END"</li>
 *   <li>重试队列 key：{@code fundcore:contract_sync:retry:{bank}} —— List 结构，存放同步失败订单的主键 id</li>
 * </ul>
 *
 * @author 黄昊
 * @date 2026/4/13
 */
@Slf4j
@JobInfo(jobName = "contractSyncJob")
public class ContractSyncJob extends FundcoreJobExecutor {

    /** 正常模式下单次 Job 最多处理的订单数 */
    private static final int DEFAULT_BATCH_SIZE = 10000;
    /** 每次数据库分页查询的条数 */
    private static final int PAGE_SIZE = 500;
    /** Redis 游标 key 模板 */
    private static final String CURSOR_KEY = "fundcore:contract_sync:cursor:%s";
    /** Redis 重试队列 key 模板，存储失败订单的主键 id */
    private static final String RETRY_KEY = "fundcore:contract_sync:retry:%s";
    /** 游标终态标识，表示所有数据已处理完毕 */
    private static final String CURSOR_END = "END";

    @Autowired
    private ContractNoSyncService contractNoSyncService;
    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private RedisSerivce redisSerivce;
    @Qualifier("fundcore")
    @Autowired
    private RedisClient redisClient;

    // ======================== 入口 ========================

    /**
     * Job 入口，解析参数后按 mode 分发到对应的执行模式。
     *
     * @param externalData JobAspect 剥离 bank 前缀后的参数字符串
     */
    @Override
    public void executeInternal(String externalData) {
        ContractSyncJobParamBo param = JSON.parseObject(externalData, ContractSyncJobParamBo.class);
        if (StringUtils.isBlank(param.getBank())) {
            log.error("ContractSyncJob: bank 参数为空，请检查 Job 调度参数配置，跳过本次执行");
            return;
        }
        DbKeyThreadlocalStore.setBankThreadLocal(param.getBank());
        log.info("ContractSyncJob start: bank={}, mode={}, batchSize={}", param.getBank(), param.getMode(), param.getBatchSize());

        switch (param.getMode()) {
            case RETRY:
                executeRetry(param);
                break;
            case ORDER:
                executeByOrderNos(param);
                break;
            default:
                executeNormalSync(param);
                break;
        }
    }

    // ======================== 三种执行模式 ========================

    /**
     * 【正常模式】断点续传 + 分页扫描 stage_order 表。
     *
     * <p>通过 Redis 游标记录上次处理到的 id，每次从断点处继续向后扫描，
     * 单次最多处理 batchSize 条。全部扫描完毕后游标置为 "END"，后续调度自动跳过。</p>
     */
    private void executeNormalSync(ContractSyncJobParamBo param) {
        String cursorKey = String.format(CURSOR_KEY, param.getBank());
        String retryKey = String.format(RETRY_KEY, param.getBank());

        // 游标为 END 说明全量同步已完成
        String cursorVal = redisSerivce.get(cursorKey);
        if (CURSOR_END.equals(cursorVal)) {
            log.info("ContractSyncJob: bank={}, cursor=END，已全部同步完毕，跳过本次执行", param.getBank());
            return;
        }

        long lastId = cursorVal == null ? 0L : Long.parseLong(cursorVal);
        ContractSyncResultBo result = new ContractSyncResultBo();

        boolean allDone = paginateAndSync(param.getBank(), retryKey, lastId, param.getBatchSize(), result);

        // 全部完成置 END，否则记录断点
        redisSerivce.set(cursorKey, allDone ? CURSOR_END : String.valueOf(result.getLastId()));

        log.info("ContractSyncJob normal summary: bank={}, processed={}, success={}, fail={}, cursor={}",
                param.getBank(), result.getProcessed(), result.getSuccess(), result.getFail(),
                allDone ? CURSOR_END : result.getLastId());
    }

    /**
     * 【补偿模式】分批消费 Redis 重试队列。
     *
     * <p>从队列头部取出最多 batchSize 条失败记录的主键 id，逐条查库后重试一次。
     * 能成功就成功，失败则丢弃并记录日志，不再重新入队。</p>
     */
    private void executeRetry(ContractSyncJobParamBo param) {
        String retryKey = String.format(RETRY_KEY, param.getBank());

        // 按 batchSize 分批取出，避免一次性加载过多数据
        List<String> retryIds = redisClient.getRedisOps().opsForList().range(retryKey, 0L, param.getBatchSize() - 1L);
        if (CollectionUtils.isEmpty(retryIds)) {
            log.info("ContractSyncJob retry: bank={}, 重试队列为空，无需处理", param.getBank());
            return;
        }
        // 移除已取出的部分
        redisClient.getRedisOps().opsForList().trim(retryKey, retryIds.size(), -1L);

        ContractSyncResultBo result = new ContractSyncResultBo();
        for (String idStr : retryIds) {
            retryByOrderId(param.getBank(), Long.parseLong(idStr), result);
        }

        log.info("ContractSyncJob retry summary: bank={}, processed={}, success={}, fail={}",
                param.getBank(), result.getProcessed(), result.getSuccess(), result.getFail());
    }

    /**
     * 【指定订单模式】按订单号逐条同步，用于运维手动补偿特定订单。
     */
    private void executeByOrderNos(ContractSyncJobParamBo param) {
        if (CollectionUtils.isEmpty(param.getOrderNos())) {
            log.warn("ContractSyncJob: mode=ORDER 但未指定 orderNos 参数，跳过");
            return;
        }

        ContractSyncResultBo result = new ContractSyncResultBo();
        for (String orderNo : param.getOrderNos()) {
            syncByOrderNo(param.getBank(), orderNo, result);
        }

        log.info("ContractSyncJob order summary: bank={}, orderNos={}, processed={}, success={}, fail={}",
                param.getBank(), param.getOrderNos(), result.getProcessed(), result.getSuccess(), result.getFail());
    }

    // ======================== 分页与同步 ========================

    /**
     * 分页扫描 stage_order 并逐条同步协议号。
     *
     * <p>执行流程：
     * <ol>
     *   <li>从游标 lastId 处向后查询一页数据（PAGE_SIZE 条）</li>
     *   <li>调用 syncBatch 逐条同步，失败的推入重试队列</li>
     *   <li>推进游标到本页最后一条记录的 id</li>
     *   <li>重复以上步骤，直到无更多数据或达到 batchSize 上限</li>
     * </ol></p>
     *
     * @param bank      资金方编码
     * @param retryKey  Redis 重试队列 key
     * @param lastId    游标起始位置（上次处理到的最后一条 id）
     * @param batchSize 本次最多处理的条数
     * @param result    累计统计
     * @return true=数据已全部处理完毕，false=达到 batchSize 上限
     */
    private boolean paginateAndSync(String bank, String retryKey, long lastId, int batchSize, ContractSyncResultBo result) {
        int totalProcessed = 0;

        while (totalProcessed < batchSize) {
            // 1. 计算本页条数，不超过剩余配额
            int pageLimit = Math.min(PAGE_SIZE, batchSize - totalProcessed);

            // 2. 按游标分页查询
            List<StageOrder> orders = stageOrderMapper.selectLendingByFundWithCursor(bank, lastId, pageLimit);
            if (CollectionUtils.isEmpty(orders)) {
                return true;
            }

            // 3. 逐条同步
            syncBatch(bank, retryKey, orders, result);

            // 4. 推进游标
            totalProcessed += orders.size();
            lastId = orders.get(orders.size() - 1).getId();
            result.setLastId(lastId);
        }
        return false;
    }

    /**
     * 逐条同步一批订单，失败的主键 id 推入重试队列。
     */
    private void syncBatch(String bank, String retryKey, List<StageOrder> orders, ContractSyncResultBo result) {
        for (StageOrder order : orders) {
            result.setProcessed(result.getProcessed() + 1);
            boolean ok = trySyncOne(bank, order.getStageOrderNo(), order.getUid(), order.getLendCardNo(), order.getLoanReceiptNo());
            if (ok) {
                result.setSuccess(result.getSuccess() + 1);
            } else {
                // 仅存主键 id，节省 Redis 空间
                redisClient.getRedisOps().opsForList().rightPush(retryKey, String.valueOf(order.getId()));
                result.setFail(result.getFail() + 1);
            }
        }
    }

    /**
     * 按主键 id 查询订单并重试同步，不存在或失败仅记日志。
     */
    private void retryByOrderId(String bank, long orderId, ContractSyncResultBo result) {
        StageOrder order = stageOrderMapper.selectByPrimaryKey((int) orderId);
        if (order == null) {
            log.warn("ContractSyncJob retry: bank={}, orderId={} 订单不存在，跳过", bank, orderId);
            result.setFail(result.getFail() + 1);
            return;
        }
        result.setProcessed(result.getProcessed() + 1);
        boolean ok = trySyncOne(bank, order.getStageOrderNo(), order.getUid(), order.getLendCardNo(), order.getLoanReceiptNo());
        result.countResult(ok);
    }

    /**
     * 按订单号查询并同步单条记录。
     */
    private void syncByOrderNo(String bank, String orderNo, ContractSyncResultBo result) {
        StageOrderExample example = new StageOrderExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo);
        List<StageOrder> list = stageOrderMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(list)) {
            log.warn("ContractSyncJob: bank={}, orderNo={} 订单不存在，跳过", bank, orderNo);
            result.setFail(result.getFail() + 1);
            return;
        }
        StageOrder order = list.get(0);
        result.setProcessed(result.getProcessed() + 1);
        boolean ok = trySyncOne(bank, order.getStageOrderNo(), order.getUid(), order.getLendCardNo(), order.getLoanReceiptNo());
        result.countResult(ok);
    }

    /**
     * 尝试同步单条记录，内部捕获异常。
     *
     * @return true=同步成功，false=失败
     */
    private boolean trySyncOne(String bank, String orderNo, String uid, String cardNo, String loanReceiptNo) {
        try {
            LendForm lendForm = new LendForm();
            lendForm.setStageOrderNo(orderNo);
            LendTransBo lendTransBo = LendTransBo.builder().lendForm(lendForm).loanReceiptNo(loanReceiptNo).build();
            contractNoSyncService.syncContractNo(bank, cardNo, uid, lendTransBo);
            return true;
        } catch (CjjClientException e) {
            // 未找到可同步的签约协议，视为成功，不进重试队列
            log.info("ContractSyncJob: bank={}, orderNo={} 无可同步协议，跳过: {}", bank, orderNo, e.getMessage());
            return true;
        } catch (Exception e) {
            log.warn("ContractSyncJob: bank={}, orderNo={} 同步失败", bank, orderNo, e);
            return false;
        }
    }
}
