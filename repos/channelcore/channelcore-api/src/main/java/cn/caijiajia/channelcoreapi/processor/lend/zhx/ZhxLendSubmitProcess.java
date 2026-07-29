package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.TeLendApplyStatus;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendSubmitResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.service.lend.LendEngineService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 借款提交
 *
 * @author liuchenglong
 * @date 2025-02-20 11:08
 */
@Slf4j
@Service
public class ZhxLendSubmitProcess extends BaseZhxLendApplyProcess {


    @Autowired
    private LendEngineService lendEngineService;


    @Override
    public ProcessResult process(ProcessContext<ZhxLendApplyContext> processContext, ZhxLendApplyContext zhxLendApplyContext) {
        super.loadCheck(zhxLendApplyContext);
        LendSubmitBO lendSubmitBO = zhxLendApplyContext.getLendSubmitBO();
        LeLendSubmitBO leLendSubmitBO = LendMapping.INSTANCE.convertToLeLendSubmitBO(lendSubmitBO);
        // 借款提交
        LeLendSubmitResultBO leLendSubmitResultBO = lendEngineService.submitLend(leLendSubmitBO);
        // 提交结果处理
        this.setLendSubmitResult(lendSubmitBO, leLendSubmitResultBO);
        // 更新放款记录状态
        updateLendRecord(zhxLendApplyContext.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
        return handleProcess(zhxLendApplyContext);
    }



    @Override
    protected ProcessResult handleProcess(ZhxLendApplyContext zhxLendApplyContext) {
        LendSubmitBO lendSubmitBO = zhxLendApplyContext.getLendSubmitBO();
        LendStatus lendStatus = lendSubmitBO.getLendStatus();
        if (lendStatus == LendStatus.SUBMIT_FAIL) {
            return createErrorProcessResult(lendSubmitBO.getMsg());
        } else if (lendStatus == LendStatus.SUBMIT_SUCCESS) {
            return createSuccessProcessResult();
        } else {
            return createPausedProcessResult("借款提交中，请稍后重试");
        }
    }
    private void setLendSubmitResult(LendSubmitBO lendSubmitBO, LeLendSubmitResultBO lendSubmitResultBO) {

        // 进件提交失败
        if (lendSubmitResultBO == null || StringUtils.isBlank(lendSubmitResultBO.getLendStatus()) || StringUtils.equals(lendSubmitResultBO.getLendStatus(), TeLendApplyStatus.LENDFAILED.getApplyStatus())) {
            lendSubmitBO.setLendStatus(LendStatus.SUBMIT_FAIL);
            lendSubmitBO.setCode(ResponseEnum.LEND_SUBMIT_FAIL);
            lendSubmitBO.setMsg(Optional.ofNullable(lendSubmitResultBO).map(LeLendSubmitResultBO::getRespMsg).orElse(ResponseEnum.LEND_SUBMIT_FAIL.getMsg()));

        } else {
            // 进件提交成功, 判断是否到达审核中
            if (StringUtils.equals(lendSubmitResultBO.getLendStatus(), TeLendApplyStatus.LENDING.getApplyStatus())) {
                lendSubmitBO.setLendStatus(LendStatus.SUBMIT_SUCCESS);
                lendSubmitBO.setOrderNo(lendSubmitResultBO.getOrderNo());
                lendSubmitBO.setCode(ResponseEnum.SUCCESS);
                lendSubmitBO.setMsg(StringUtils.defaultIfBlank(lendSubmitResultBO.getRespMsg(), LendStatus.SUBMIT_SUCCESS.getMessage()));
            } else {
                // 没到审核中，重试
                lendSubmitBO.setMsg("借款记录未到放款中，请重试");
            }
        }
    }


    @Override
    public String getName() {
        return "借款提交";
    }



}
