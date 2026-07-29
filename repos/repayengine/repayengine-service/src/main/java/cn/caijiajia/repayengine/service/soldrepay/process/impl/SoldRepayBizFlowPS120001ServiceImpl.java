package cn.caijiajia.repayengine.service.soldrepay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.SoldRepaySubmitReq;
import cn.caijiajia.repayengine.domain.context.SoldRepayFlowContext;
import cn.caijiajia.repayengine.repository.SoldRepayApplyRepository;
import cn.caijiajia.repayengine.repository.dto.TSoldRepayApply;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * PS120001: 出让订单还款创建记录节点
 *
 * @author Claude Code
 * @date 2026-03-13
 */
@Slf4j
@Service(BizFlowConstants.SOLD_REPAY_APPLY_PROCESS_NODE_PS120001)
public class SoldRepayBizFlowPS120001ServiceImpl extends BaseBizFlowProcess<SoldRepayFlowContext> {

    @Autowired
    private SoldRepayApplyRepository soldRepayApplyRepository;

    @Override
    public ProcessResult doProcess(ProcessContext<SoldRepayFlowContext> processContext, SoldRepayFlowContext soldRepayFlowContext) {
        SoldRepaySubmitReq req = soldRepayFlowContext.getReq();

        try {
            // 生成还款申请编号
            String repayApplyNo = req.getBizSerial();

            // 创建还款记录
            TSoldRepayApply record = new TSoldRepayApply();
            record.setRepayApplyNo(repayApplyNo);
            record.setUid(req.getUid());
            record.setOrderNo(req.getOrderNo());
            record.setBizSerial(req.getBizSerial());
            record.setBizCode(req.getBizCode());
            record.setBizCodeName(req.getBizCodeName());
            record.setRepayAmount(req.getRepayAmount());
            record.setRepayStatus(RepayStatus.PROCESSING.name());
            record.setStatusDesc("还款申请已提交,正在处理中");
            record.setRepayWay(StringUtils.defaultIfBlank(req.getRepayWay(), RepayWay.MANUAL_REPAY.name()));
            record.setBankCardId(req.getBankCardId());
            record.setRequestSource(req.getRequestSource());
            record.setCreatedBy("system");
            record.setCreatedAt(new Date());

            // 插入数据库
            TSoldRepayApply savedRecord = soldRepayApplyRepository.save(record);
            if (savedRecord == null || savedRecord.getId() == null) {
                return createErrorProcessResult("创建还款记录失败");
            }

            // 将记录保存到上下文
            soldRepayFlowContext.setBizSerial(req.getBizSerial()); // 设置业务流水号

            return createSuccessProcessResult();

        } catch (Exception e) {
            log.error("[PS120001] 创建还款记录异常, uid={}, bizSerial={}", req.getUid(), req.getBizSerial(), e);
            if (e instanceof CjjClientException) {
                return createErrorProcessResult(((CjjClientException) e).getDeveloperMessage());
            }
            return createErrorProcessResult(e.getMessage());
        }
    }

    @Override
    public String getName() {
        return BizFlowConstants.SOLD_REPAY_APPLY_PROCESS_NODE_PS120001;
    }
}