package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 进件统一异常处理
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Slf4j
@Component
public abstract class BaseZhxLendApplyProcess extends BaseProcess<ZhxLendApplyContext> {

    @Autowired
    private CreditApplyService creditApplyService;

    @Autowired
    private LendRecordService lendRecordService;

    @Autowired
    private CreditQueryService creditQueryService;

    @Override
    protected void handException(ProcessContext<ZhxLendApplyContext> processContext, ZhxLendApplyContext zhxLendApplyContext, Exception exception) {
        // 组装授信结果
        final CreditApplyBO creditApplyBO = zhxLendApplyContext.getCreditApplyBO();
        creditApplyBO.setCreditApplyStatus(CreditApplyStatus.SUBMIT_FAIL);
        LendSubmitBO lendSubmitBO = zhxLendApplyContext.getLendSubmitBO();
        lendSubmitBO.setLendStatus(LendStatus.SUBMIT_FAIL);
        super.setResultWithException(creditApplyBO, exception);
        super.setResultWithException(lendSubmitBO, exception);
        // 更新授信记录
        creditApplyService.updateApplyRecord(creditApplyBO);
        // 借款记录置为提交失败
        updateLendRecord(zhxLendApplyContext.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
    }

    /**
     * 上下文加载检查
     * 异步任务提交或节点重启场景下重新执行processor前置检查
     *
     * @param zhxLendApplyContext
     */
    protected void loadCheck(ZhxLendApplyContext zhxLendApplyContext) {
        // 加载进件业务对象
        CreditApplyBO creditApplyBO = zhxLendApplyContext.getCreditApplyBO();
        LendSubmitBO lendSubmitBO = zhxLendApplyContext.getLendSubmitBO();
        if (creditApplyBO == null) {
            creditApplyBO = creditApplyService.loadCreditApplyBO(zhxLendApplyContext.getChannel(), zhxLendApplyContext.getApplySerial());
            zhxLendApplyContext.setCreditApplyBO(creditApplyBO);
            zhxLendApplyContext.setChannel(creditApplyBO.getChannel());
            zhxLendApplyContext.setApplySerial(creditApplyBO.getApplySerial());
        }
        if (lendSubmitBO == null) {
            LendRecord lendRecordBO = getLendRecord(zhxLendApplyContext.getChannel(), zhxLendApplyContext.getApplySerial());
            Optional.ofNullable(lendRecordBO)
                    .map(LendRecord::getLendInfo)
                    .map(it -> JSON.parseObject(it, LendSubmitBO.class))
                    .ifPresent(zhxLendApplyContext::setLendSubmitBO);
        }
        // 加载进件配置
    }

    /**
     * 更新借款记录
     *
     * @param lendSerial   借款状态
     * @param lendSubmitBO 借款业务对象
     */
    protected void updateLendRecord(String channel, String lendSerial, LendSubmitBO lendSubmitBO) {
        lendRecordService.updateLendRecord(channel, lendSerial, lendSubmitBO);
    }

    /**
     * 更新授信记录
     * @param creditApplyBO 授信业务对象
     */
    protected void updateApplyRecord(CreditApplyBO creditApplyBO) {
        creditApplyService.updateApplyRecord(creditApplyBO);
    }

    protected LendRecord getLendRecord(String channel, String channelLoanId) {
        return lendRecordService.queryByChannelLoanIdAndChannel(channelLoanId, channel);
    }

    protected CreditApplyRecord findApplyRecord(String channel, String applySerial) {
        return creditQueryService.findApplyRecord(channel, applySerial);

    }
    protected void updateApplyLendRecord(ZhxLendApplyContext zhxLendApplyContext) {
        LendSubmitBO lendSubmitBO = zhxLendApplyContext.getLendSubmitBO();
        CreditApplyBO creditApplyBO = zhxLendApplyContext.getCreditApplyBO();
        updateApplyRecord(creditApplyBO);
        updateLendRecord(zhxLendApplyContext.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
    }

    protected ProcessResult handleProcess(ZhxLendApplyContext zhxLendApplyContext) {
        return createSuccessProcessResult();
    }

}
