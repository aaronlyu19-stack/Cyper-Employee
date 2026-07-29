package cn.caijiajia.repayengine.service.impl.datamanage;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.common.req.QueryRebackInfoReq;
import cn.caijiajia.repayengine.common.req.QueryRebateBillReq;
import cn.caijiajia.repayengine.common.req.QueryRefundBillReq;
import cn.caijiajia.repayengine.common.resp.QueryRebackInfoResp;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.repayengine.common.vo.RebateBillVo;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import cn.caijiajia.repayengine.domain.base.QueryDeductBillDef;
import cn.caijiajia.repayengine.domain.base.QueryRebateBillDef;
import cn.caijiajia.repayengine.domain.base.QueryRefundBillDef;
import cn.caijiajia.repayengine.domain.base.QueryRepayApplyDef;
import cn.caijiajia.repayengine.service.query.ArchiveQueryScenarioDecider;
import cn.caijiajia.repayengine.service.query.IDeductBillQueryService;
import cn.caijiajia.repayengine.service.query.IRebateBillQueryService;
import cn.caijiajia.repayengine.service.query.IRefundBillQueryService;
import cn.caijiajia.repayengine.service.query.IRepayApplyQueryService;
import cn.caijiajia.repayengine.service.bill.IRebateBillService;
import cn.caijiajia.repayengine.service.bill.IRefundBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.datamanage.IDataManageService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 数据管理查询服务实现，聚合还款申请、扣款单、返现单和归档数据查询能力。
 *
 * @author liMingLiang
 * @date 2019-04-10
 */
@Slf4j
@Service
public class DataManageServiceImpl implements IDataManageService {

    private static final int QUERY_REBACK_INFO_DEFAULT_PAGE_NUM = 1;
    private static final int QUERY_REBACK_INFO_DEFAULT_PAGE_SIZE = 1000;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRefundBillService refundBillService;
    @Autowired
    private IRebateBillService rebateBillService;

    @Autowired
    private Configs configs;

    @Autowired
    private ThreadPoolTaskExecutor deductBillQueryExecutor;

    @Autowired
    private IRepayApplyQueryService repayApplyArchiveQueryService;

    @Autowired
    private IDeductBillQueryService deductBillArchiveQueryService;

    @Autowired
    private IRefundBillQueryService refundBillArchiveQueryService;

    @Autowired
    private IRebateBillQueryService rebateBillArchiveQueryService;

    @Autowired
    private ArchiveQueryScenarioDecider archiveQueryScenarioDecider;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * REQ-34526 临时双读验证服务。
     * 仅在旧 MySQL 冷存主链路返回后异步触发，用于验证新冷存链路性能和结果一致性，后续需要下线。
     */
    @Autowired
    private DataManageDualReadVerifyService dualReadVerifyService;


    @Override
    public PagingResult<RepayApplyVo> queryRepayApply(QueryRepayApplyDef def) {
        checkUidRequired(def.getUid());
        if(StringUtils.isNotBlank(def.getOrderParam()) &&
                (def.getOrderParam().contains("(") || def.getOrderParam().contains(")")
                        || def.getOrderParam().contains("@") || def.getOrderParam().contains("$")
                        || def.getOrderParam().contains("%") || def.getOrderParam().contains("#"))){
            throw REExceptionUtils.newClientException(ErrorCode.REQUEST_ERROR);
        }
        if (archiveQueryScenarioDecider.useNewQueryLogic(def.getUid())) {
            return repayApplyArchiveQueryService.findByDef(def);
        }
        long oldStart = System.currentTimeMillis();
        PagingResult<RepayApplyVo> result = repayApplyService.getByDef(def);
        // REQ-34526 临时双读验证：仅用于上线后验证新冷存链路性能和一致性，验证完成并切流稳定后需要下线。
        dualReadVerifyService.verifyRepayApply(def, result, elapsed(oldStart));
        return result;
    }

    @Override
    public PagingResult<DeductBillVo> queryDeductBill(QueryDeductBillDef def) {
        checkUidRequired(def.getUid());
        if(StringUtils.isNotBlank(def.getOrderParam()) &&
                (def.getOrderParam().contains("(") || def.getOrderParam().contains(")")
                        || def.getOrderParam().contains("@") || def.getOrderParam().contains("$")
                        || def.getOrderParam().contains("%") || def.getOrderParam().contains("#"))){
            throw REExceptionUtils.newClientException(ErrorCode.REQUEST_ERROR);
        }

        if (StringUtils.isBlank(def.getRepayApplyNo()) && CollectionUtils.isEmpty(def.getRepayApplyNoList())) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "repayApplyNo 和 repayApplyNoList 不能同时为空");
        }
        validateDeductBillRepayApplyNoList(def);

        if (archiveQueryScenarioDecider.useNewQueryLogic(def.getUid())) {
            // 归档路径:基表查询 + Vo 映射 + stageOrderNoList/stagePlanNoList 富化 均在 Service 内完成
            return deductBillArchiveQueryService.findByDef(def);
        }

        long oldStart = System.currentTimeMillis();
        PagingResult<DeductBillVo> rtnResult;
        if(StringUtils.isNotBlank(def.getRepayApplyNo())){
            rtnResult = deductBillService.getByDef(def);
        } else {
            rtnResult = multiQueryDeductBill(def);
        }
        if (rtnResult == null || rtnResult.getRecords() == null) {
            return rtnResult;
        }

        Map<String, List<RepaymentStagePlanItem>> repaymentBillNoMap =
                Maps.newHashMap();
        for (DeductBillVo record : rtnResult.getRecords()) {
            List<RepaymentStagePlanItem> stagePlanItemList = repaymentBillNoMap.get(record.getRepaymentBillNo());
            if (stagePlanItemList == null) {
                stagePlanItemList = queryRepaymentStagePlanItem(record.getRepaymentBillNo());
                repaymentBillNoMap.put(record.getRepaymentBillNo(), stagePlanItemList);
            }
            List<String> stageOrderNoList = stagePlanItemList.stream().map(RepaymentStagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
            List<String> stagePlanNoList = stagePlanItemList.stream().map(RepaymentStagePlanItem::getStagePlanNo).distinct().collect(Collectors.toList());
            record.setStageOrderNoList(stageOrderNoList);
            record.setStagePlanNoList(stagePlanNoList);
        }
        // REQ-34526 临时双读验证：仅用于上线后验证新冷存链路性能和一致性，验证完成并切流稳定后需要下线。
        dualReadVerifyService.verifyDeductBill(def, rtnResult, elapsed(oldStart));
        return rtnResult;
    }

    private List<RepaymentStagePlanItem> queryRepaymentStagePlanItem(String repaymentBillNo) {
        RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNoFromSlave(repaymentBillNo, true);
        if (repaymentBill == null || CollectionUtils.isEmpty(repaymentBill.getStagePlanItemList())) {
            return Lists.newArrayList();
        }
        return repaymentBill.getStagePlanItemList();
    }

    /**
     * 退款详情检索
     */
    @Override
    public PagingResult<RefundBillVo> queryRefundBill(QueryRefundBillReq req) {
        checkUidRequired(req.getUid());
        if (archiveQueryScenarioDecider.useNewQueryLogic(req.getUid())) {
            return refundBillArchiveQueryService.findByDef(modelMapper.map(req, QueryRefundBillDef.class));
        }
        long oldStart = System.currentTimeMillis();
        PagingResult<RefundBillVo> result = refundBillService.getByDef(req);
        // REQ-34526 临时双读验证：仅用于上线后验证新冷存链路性能和一致性，验证完成并切流稳定后需要下线。
        dualReadVerifyService.verifyRefundBill(req, result, elapsed(oldStart));
        return result;
    }

    /**
     * 优惠返现详情检索
     */
    @Override
    public PagingResult<RebateBillVo> queryRebateBill(QueryRebateBillReq req) {
        checkUidRequired(req.getUid());
        if (archiveQueryScenarioDecider.useNewQueryLogic(req.getUid())) {
            return rebateBillArchiveQueryService.findByDef(modelMapper.map(req, QueryRebateBillDef.class));
        }
        long oldStart = System.currentTimeMillis();
        PagingResult<RebateBillVo> result = rebateBillService.getByDef(req);
        // REQ-34526 临时双读验证：仅用于上线后验证新冷存链路性能和一致性，验证完成并切流稳定后需要下线。
        dualReadVerifyService.verifyRebateBill(req, result, elapsed(oldStart));
        return result;
    }

    @Override
    public QueryRebackInfoResp queryRebackInfo(QueryRebackInfoReq req) {
        validateQueryRebackInfoReq(req);
        checkUidRequired(req.getUid());
        boolean useNewLogic = archiveQueryScenarioDecider.useNewQueryLogic(req.getUid());
        int pageNum = defaultQueryRebackInfoPageNum(req.getPageNum());
        int pageSize = defaultQueryRebackInfoPageSize(req.getPageSize(), useNewLogic);
        long oldStart = System.currentTimeMillis();

        //结清返现数据
        QueryRefundBillReq refundBillReq = QueryRefundBillReq.builder()
                .repayApplyNoList(req.getRepayApplyNoList())
                .stageOrderNo(req.getStageOrderNo())
                .refundStatus(req.getRefundStatus())
                .build();
        refundBillReq.setUid(req.getUid());
        refundBillReq.setPageNum(pageNum);
        refundBillReq.setPageSize(pageSize);
        PagingResult<RefundBillVo> refundBillList;
        if (useNewLogic) {
            QueryRefundBillDef refundBillDef = modelMapper.map(req, QueryRefundBillDef.class);
            refundBillDef.setPageNum(pageNum);
            refundBillDef.setPageSize(pageSize);
            refundBillList = refundBillArchiveQueryService.findByDef(refundBillDef);
        } else {
            refundBillList = refundBillService.getByDef(refundBillReq);
        }
        //优惠返现数据
        QueryRebateBillReq rebateBillReq = QueryRebateBillReq.builder()
                .uid(req.getUid())
                .repayApplyNoList(req.getRepayApplyNoList())
                .stageOrderNo(req.getStageOrderNo())
                .rebateStatus(changeStatus(req.getRefundStatus()))
                .build();
        rebateBillReq.setPageNum(pageNum);
        rebateBillReq.setPageSize(pageSize);
        rebateBillReq.setTimeStart(req.getTimeStart());
        rebateBillReq.setTimeEnd(req.getTimeEnd());
        PagingResult<RebateBillVo> rebateBillList;
        if (useNewLogic) {
            QueryRebateBillDef rebateBillDef = modelMapper.map(req, QueryRebateBillDef.class);
            rebateBillDef.setPageNum(pageNum);
            rebateBillDef.setPageSize(pageSize);
            rebateBillDef.setRebateStatus(changeStatus(req.getRefundStatus()));
            rebateBillList = rebateBillArchiveQueryService.findByDef(rebateBillDef);
        } else {
            rebateBillList = rebateBillService.getByDef(rebateBillReq);
            // REQ-34526 临时双读验证：仅用于上线后验证新冷存链路性能和一致性，验证完成并切流稳定后需要下线。
            dualReadVerifyService.verifyRebackInfo(req, refundBillList, rebateBillList, elapsed(oldStart));
        }

        return QueryRebackInfoResp.builder()
                .refundBillVoList(refundBillList.getRecords())
                .rebateBillVoList(rebateBillList.getRecords())
                .build();
    }

    /**
     * 校验结清返现聚合查询必填参数。
     * 该接口需要 uid 和 repayApplyNoList 才能同时查询退款单与优惠返现单。
     *
     * @param req 结清返现聚合查询请求
     */
    private void validateQueryRebackInfoReq(QueryRebackInfoReq req) {
        if (req == null) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "请求参数不能为空");
        }
        if (StringUtils.isBlank(req.getUid())) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "用户标识不能为空");
        }
        if (CollectionUtils.isEmpty(req.getRepayApplyNoList())) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "还款申请编号不能为空");
        }
    }

    /**
     * 计算结清返现聚合查询实际页码。
     *
     * @param pageNum 请求页码，可空
     * @return 请求页码为空时返回默认第一页，否则返回请求值
     */
    private int defaultQueryRebackInfoPageNum(Integer pageNum) {
        return pageNum == null ? QUERY_REBACK_INFO_DEFAULT_PAGE_NUM : pageNum;
    }

    /**
     * 计算结清返现聚合查询实际分页大小。
     * 新归档链路默认受 maxArchivePageSize 约束，旧链路保留原 1000 条默认值。
     *
     * @param pageSize 请求分页大小，可空
     * @param useNewLogic true 表示本次同步主查询已切到归档新逻辑
     * @return 实际用于查询的分页大小
     */
    private int defaultQueryRebackInfoPageSize(Integer pageSize, boolean useNewLogic) {
        if (pageSize != null) {
            return pageSize;
        }
        if (useNewLogic) {
            Integer maxArchivePageSize = configs.getArchiveQueryConfig().getMaxArchivePageSize();
            return maxArchivePageSize == null || maxArchivePageSize <= 0 ? 100 : maxArchivePageSize;
        }
        return QUERY_REBACK_INFO_DEFAULT_PAGE_SIZE;
    }

    /**
     * 按配置校验 DataManage 查询是否必须传入 uid。
     * uid 是归档表分区裁剪的重要条件，开关开启后缺失 uid 会直接返回客户端参数错误。
     *
     * @param uid 用户标识，可空
     */
    private void checkUidRequired(String uid) {
        if (Boolean.TRUE.equals(configs.getArchiveQueryConfig().getRequireUidForDataManage())
                && StringUtils.isBlank(uid)) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "uid 不能为空");
        }
    }

    /**
     * 将退款单状态转换为优惠返现单状态。
     * queryRebackInfo 按一个退款状态同时查询两张表时，需要使用该映射对齐优惠返现单状态字段。
     *
     * @param refundStatus 退款单状态，可空
     * @return 对应的优惠返现单状态；入参为空或无映射时返回 null
     */
    private RebateStatus changeStatus(RefundStatus refundStatus) {
        if(refundStatus == null){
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
     * 按还款申请编号列表并发查询扣款单。
     * 原链路在 repayApplyNoList 场景下逐个 repayApplyNo 查询再合并结果，
     * 该方法保留原行为并使用独立线程池降低串行查询耗时。
     *
     * @param def 扣款单查询条件，必须包含 repayApplyNoList
     * @return 合并后的扣款单分页结果；repayApplyNoList 为空时返回 null
     */
    private PagingResult<DeductBillVo> multiQueryDeductBill(QueryDeductBillDef def) {
        if(CollectionUtils.isEmpty(def.getRepayApplyNoList())){
            return null;
        }
        List<String> repayApplyNoList = def.getRepayApplyNoList().stream()
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repayApplyNoList)) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "repayApplyNoList 不能为空");
        }
        CopyOnWriteArrayList<DeductBillVo> deductBillVos = Lists.newCopyOnWriteArrayList();
        CountDownLatch countDownLatch = new CountDownLatch(repayApplyNoList.size());
        DeductBillQueryTask task = new DeductBillQueryTask();
        try {
            repayApplyNoList.forEach(item ->
                    deductBillQueryExecutor.execute(task.getDeductBillQueryTask(item, deductBillVos, countDownLatch)));
            boolean await = countDownLatch.await(configs.getLqueryDeductBillWaitMilliSeconds(), TimeUnit.MILLISECONDS);
        } catch (Throwable e) {
            log.warn(String.format("并行执行查询扣款单被中断：%s", JSON.toJSONString(def)), e);
        }
        if (countDownLatch.getCount() > 0) {
            throw REExceptionUtils.newClientException(ErrorCode.TIME_OUT_ERROR);
        }
        PagingResult<DeductBillVo> resp = new PagingResult<>();
        resp.setRecords(deductBillVos);
        resp.setPage(def.getPageNum());
        resp.setPageSize(def.getPageSize());
        resp.setHasMore(Boolean.FALSE);
        resp.setPageCount(1);
        resp.setRecordCount(deductBillVos.size());
        return resp;
    }

    /**
     * 校验扣款单批量查询的还款申请编号列表。
     * 该校验必须在新旧链路路由前完成，避免超过上限的请求进入数据库或线程池后被误报为查询超时。
     *
     * @param def 扣款单查询条件
     */
    private void validateDeductBillRepayApplyNoList(QueryDeductBillDef def) {
        if (StringUtils.isNotBlank(def.getRepayApplyNo())) {
            return;
        }
        if (CollectionUtils.isEmpty(def.getRepayApplyNoList())) {
            return;
        }
        Integer limitSize = configs.getQueryDeductBillByRepayApplyNoLimitSize();
        if (limitSize != null && limitSize > 0 && def.getRepayApplyNoList().size() > limitSize) {
            throw REExceptionUtils.newClientException(
                    ErrorCode.PARAMS_SIZE_LIMIT_ERROR, "repayApplyNoList", limitSize);
        }
        boolean hasValidRepayApplyNo = def.getRepayApplyNoList().stream().anyMatch(StringUtils::isNotBlank);
        if (!hasValidRepayApplyNo) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "repayApplyNoList 不能为空");
        }
    }

    /**
     * 计算从指定开始时间到当前时刻的耗时。
     * 该耗时只用于双读性能验证指标，不参与主接口返回和路由判断。
     *
     * @param start 开始时间戳，单位毫秒
     * @return 已耗费时间，单位毫秒
     */
    private long elapsed(long start) {
        return System.currentTimeMillis() - start;
    }

    class DeductBillQueryTask{
        public Runnable getDeductBillQueryTask(String repayApplyNo, CopyOnWriteArrayList<DeductBillVo> deductBillVos, CountDownLatch countDownLatch){
            return new Runnable() {
                @Override
                public void run() {
                    QueryDeductBillDef defItem = new QueryDeductBillDef();
                    defItem.setPageNum(1);
                    defItem.setPageSize(Integer.MAX_VALUE);
                    defItem.setRepayApplyNo(repayApplyNo);
                    PagingResult<DeductBillVo> byDef = deductBillService.getByDef(defItem);
                    if (byDef != null && CollectionUtils.isNotEmpty(byDef.getRecords())) {
                        deductBillVos.addAll(byDef.getRecords());
                    }
                    countDownLatch.countDown();
                }
            };
        }
    }
}
