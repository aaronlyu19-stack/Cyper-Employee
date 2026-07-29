package cn.caijiajia.repayengine.service.soldrepay.impl;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.req.SoldRepayListReq;
import cn.caijiajia.repayengine.common.req.SoldRepaySubmitReq;
import cn.caijiajia.repayengine.common.resp.SoldRepayRecordResp;
import cn.caijiajia.repayengine.common.resp.SoldRepayResultResp;
import cn.caijiajia.repayengine.common.resp.SoldRepaySubmitResp;
import cn.caijiajia.repayengine.common.resp.SoldRepaySuccessAmountResp;
import cn.caijiajia.repayengine.domain.context.SoldRepayFlowContext;
import cn.caijiajia.repayengine.repository.SoldRepayApplyRepository;
import cn.caijiajia.repayengine.repository.dto.SoldRepaySuccessStatistics;
import cn.caijiajia.repayengine.repository.dto.TSoldRepayApply;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.soldrepay.ISoldRepayApplyService;
import cn.caijiajia.repayengine.service.soldrepay.mapper.SoldRepayRecordMapper;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 出让订单还款服务实现
 *
 * @author Claude Code
 * @date 2026-03-13
 */
@Slf4j
@Service
public class SoldRepayApplyServiceImpl implements ISoldRepayApplyService {

    @Autowired
    private SoldRepayApplyRepository soldRepayApplyRepository;

    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public SoldRepaySubmitResp submitRepay(SoldRepaySubmitReq req) {
        // 1. 幂等性校验
        SoldRepaySubmitResp idempotentResp = checkIdempotent(req);
        if (idempotentResp != null) {
            return idempotentResp;
        }

        // 2. 执行 BizFlow
        try {
            BizflowResp bizflowResp = executeBizFlow(req);
            return handleBizFlowResult(req, bizflowResp);
        } catch (Exception e) {
            log.error("submitRepay ");
            return handleBizFlowException(req, e);
        }
    }

    @Override
    public SoldRepayResultResp queryResult(String uid, String repayApplyNo) {
        if (StringUtils.isBlank(uid) || StringUtils.isBlank(repayApplyNo)) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "uid 或 repayApplyNo 不能为空");
        }

        // 根据 uid 和 repayApplyNo 查询还款记录
        TSoldRepayApply record = soldRepayApplyRepository.findByUidAndRepayApplyNo(uid, repayApplyNo);
        if (record == null) {
            log.warn("[SoldRepayApply] 还款记录不存在, uid={}, repayApplyNo={}", uid, repayApplyNo);
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "还款记录不存在");
        }

        // 组装响应
        SoldRepayResultResp resp = modelMapper.map(record, SoldRepayResultResp.class);

        log.debug("[SoldRepayApply] 查询还款结果成功, repayApplyNo={}, status={}",
                repayApplyNo, resp.getRepayStatus());

        return resp;
    }

    @Override
    public PagingResult<SoldRepayRecordResp> queryList(SoldRepayListReq req) {
        if (StringUtils.isBlank(req.getUid())) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "uid 不能为空");
        }

        // 计算分页参数
        int offset = (req.getPageNo() - 1) * req.getPageSize();
        int limit = req.getPageSize();

        // 查询总数
        long total = soldRepayApplyRepository.countByCondition(
                req.getUid(),
                req.getBizSerial(),
                req.getOrderNoList()
        );

        // 查询记录列表
        List<TSoldRepayApply> records = soldRepayApplyRepository.findPageByCondition(
                req.getUid(),
                req.getBizSerial(),
                req.getOrderNoList(),
                offset,
                limit
        );

        // 转换为响应对象（使用 MapStruct 进行字段映射）
        List<SoldRepayRecordResp> respList = SoldRepayRecordMapper.INSTANCE.toRespList(records);

        // 组装分页结果
        PagingResult<SoldRepayRecordResp> pagingResult = new PagingResult<>();
        pagingResult.setRecords(respList);
        pagingResult.setPageCount((int) Math.ceil((double) total / req.getPageSize()));  // 总页数
        pagingResult.setPage(req.getPageNo());
        pagingResult.setPageSize(req.getPageSize());
        pagingResult.setRecordCount(total);
        pagingResult.setHasMore(req.getPageNo() < pagingResult.getPageCount());

        return pagingResult;
    }

    @Override
    public SoldRepaySuccessAmountResp querySuccessAmount(String uid, String orderNo) {
        log.debug("querySuccessAmount: 查询出让订单还款成功总金额, uid={}, orderNo={}", uid, orderNo);

        // 参数校验
        if (StringUtils.isBlank(uid)) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "uid 不能为空");
        }
        if (StringUtils.isBlank(orderNo)) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REQUEST_ERROR, "订单号不能为空");
        }

        // 查询还款成功总金额和总条数
        SoldRepaySuccessStatistics statistics = soldRepayApplyRepository.sumSuccessAmountByUidAndOrderNo(uid, orderNo);

        // 构建响应
        return SoldRepaySuccessAmountResp.builder()
                .uid(uid)
                .orderNo(orderNo)
                .totalSuccessAmount(statistics != null && statistics.getTotalAmount() != null ? statistics.getTotalAmount() : 0L)
                .totalSuccessCount(statistics != null && statistics.getTotalCount() != null ? statistics.getTotalCount() : 0L)
                .build();
    }

    /**
     * 幂等性校验:检查是否重复提交
     */
    private SoldRepaySubmitResp checkIdempotent(SoldRepaySubmitReq req) {
        List<TSoldRepayApply> existingList = soldRepayApplyRepository.findByUidAndBizSerial(
                req.getUid(), req.getBizSerial());

        if (CollectionUtils.isEmpty(existingList)) {
            return null;
        }

        TSoldRepayApply existing = existingList.get(0);
        log.warn("[SoldRepayApply] 重复提交还款申请, repayApplyNo={}, bizSerial={}",
                existing.getRepayApplyNo(), req.getBizSerial());

        return buildSubmitResp(existing);
    }

    /**
     * 执行 BizFlow 业务流
     */
    private BizflowResp executeBizFlow(SoldRepaySubmitReq req) {
        SoldRepayFlowContext context = SoldRepayFlowContext.builder()
                .req(req)
                .uid(req.getUid())
                .build();

        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.SOLD_REPAY_APPLY_PROCESS_KEY))
                .bizSerial(req.getBizSerial())
                .facts(new HashMap<>())
                .build();

        return bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> context).getBizflowResp();
    }

    /**
     * 处理 BizFlow 执行结果
     */
    private SoldRepaySubmitResp handleBizFlowResult(SoldRepaySubmitReq req, BizflowResp bizflowResp) {
        List<TSoldRepayApply> resultList = queryByBizSerial(req);

        if (isBizFlowSuccess(bizflowResp)) {
            return handleSuccessCase(resultList, req);
        } else {
            return handleFailureCase(resultList, bizflowResp, req);
        }
    }

    /**
     * 处理 BizFlow 执行异常
     */
    private SoldRepaySubmitResp handleBizFlowException(SoldRepaySubmitReq req, Exception e) {
        log.error("[SoldRepayApply] 提交还款申请异常, bizSerial={}, error={}",
                req.getBizSerial(), e.getMessage(), e);

        // CjjClientException 直接抛出
        if (e instanceof CjjClientException) {
            throw (CjjClientException) e;
        }

        List<TSoldRepayApply> resultList = queryByBizSerial(req);

        if (CollectionUtils.isEmpty(resultList)) {
            log.error("[SoldRepayApply] 异常处理-未查询到记录, bizSerial={}", req.getBizSerial());
            // CjjServerException: 记录不存在时直接抛出原始异常,存在则标记中止
            if (e instanceof CjjServerException) {
                throw (CjjServerException) e;
            }
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR, e.getMessage());
        }

        markAsAborted(resultList.get(0), e.getMessage());
        return buildSubmitResp(resultList.get(0));
    }

    /**
     * 查询还款记录
     */
    private List<TSoldRepayApply> queryByBizSerial(SoldRepaySubmitReq req) {
        return soldRepayApplyRepository.findByUidAndBizSerial(req.getUid(), req.getBizSerial());
    }

    /**
     * 判断 BizFlow 是否执行成功
     */
    private boolean isBizFlowSuccess(BizflowResp bizflowResp) {
        return BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())
                || BizFlowStatus.PAUSED.equals(bizflowResp.getResult());
    }

    /**
     * 处理成功场景
     */
    private SoldRepaySubmitResp handleSuccessCase(List<TSoldRepayApply> resultList, SoldRepaySubmitReq req) {
        if (CollectionUtils.isEmpty(resultList)) {
            log.error("[SoldRepayApply] 业务流成功但未查询到记录, bizSerial={}", req.getBizSerial());
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR, "还款记录不存在");
        }

        TSoldRepayApply record = resultList.get(0);
        return buildSubmitResp(record);
    }

    /**
     * 处理失败场景
     */
    private SoldRepaySubmitResp handleFailureCase(List<TSoldRepayApply> resultList,
                                                   BizflowResp bizflowResp,
                                                   SoldRepaySubmitReq req) {
        log.error("[SoldRepayApply] 业务流执行失败, bizSerial={}, bizFlowResult={}, message={}",
                req.getBizSerial(), bizflowResp.getResult(), bizflowResp.getMessage());

        String errorMessage = StringUtils.isNotBlank(bizflowResp.getMessage())
                ? bizflowResp.getMessage()
                : "还款申请提交失败";

        if (CollectionUtils.isEmpty(resultList)) {
            log.error("[SoldRepayApply] 业务流失败且未查询到记录, bizSerial={}", req.getBizSerial());
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR, errorMessage);
        }

        markAsAborted(resultList.get(0), errorMessage);
        SoldRepaySubmitResp resp = buildSubmitResp(resultList.get(0));
        resp.setRepayStatus(RepayStatus.INIT_ABORT.name());
        resp.setDesc(errorMessage);
        return resp;
    }

    /**
     * 标记记录为废弃状态
     */
    private void markAsAborted(TSoldRepayApply record, String errorMessage) {
        if (RepayStatus.INIT_ABORT.name().equals(record.getRepayStatus())) {
            return;
        }

        record.setRepayStatus(RepayStatus.INIT_ABORT.name());
        record.setStatusDesc(errorMessage);
        record.setUpdatedBy("system");
        record.setUpdatedAt(new Date());
        soldRepayApplyRepository.updateByPrimaryKey(record);
        log.info("[SoldRepayApply] 更新为废弃状态, repayApplyNo={}", record.getRepayApplyNo());
    }

    /**
     * 构建提交响应
     */
    private SoldRepaySubmitResp buildSubmitResp(TSoldRepayApply record) {
        SoldRepaySubmitResp resp = new SoldRepaySubmitResp();
        resp.setRepayApplyNo(record.getRepayApplyNo());
        resp.setRepayStatus(record.getRepayStatus());
        resp.setDesc(record.getStatusDesc());
        return resp;
    }
}