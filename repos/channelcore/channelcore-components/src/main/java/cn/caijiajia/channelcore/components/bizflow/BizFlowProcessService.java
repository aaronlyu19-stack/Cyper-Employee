package cn.caijiajia.channelcore.components.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyResp;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.constants.enums.ScenePeriod;
import cn.caijiajia.channelcore.constants.enums.TradeModel;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 经营计划相关服务
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Service
public class BizFlowProcessService {

    @Autowired
    private LendDbService lendDbService;

    /**
     * 处理申请响应
     *
     * @param applyResp       进件申请响应
     * @param lendApplyInfoBo 进件申请业务对象
     */
    public void handleApplyResp(LendApplyResp applyResp, LendApplyInfoBo lendApplyInfoBo) {
        LendSubmitStatusEnum lendSubmitStatusEnum = applyResp.getLendSubmitStatusEnum();
        lendApplyInfoBo.setSubmitStatus(lendSubmitStatusEnum);
        lendApplyInfoBo.setOrderNo(applyResp.getOrderNo());
        lendApplyInfoBo.setErrorMessage(applyResp.getErrorMessage());
        if (TradeModel.NORMAL == lendApplyInfoBo.getUserLendInfo().getTradeModel()) {
            lendApplyInfoBo.setSceneCode(Constants.LOAN_STEP);
            lendApplyInfoBo.setScenePeriod(ScenePeriod.LEND_BANK_AS.name());
        }
        // 保存记录
        String code = Optional.ofNullable(applyResp.getErrorEnum()).map(ChannelBusinessErrorEnum::getCode).orElse(null);
        lendDbService.updateLendOrderInfoStatusAndLentTime(applyResp.getOrderNo(), lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getChannel(),null, lendSubmitStatusEnum, applyResp.getErrorMessage(), code, applyResp.getLoanSuccessTime());
    }

    /**
     * 获取流程结果
     *
     * @param lendApplyInfoBo 进件申请业务对象
     * @return ProcessResult
     */
    public ProcessResult getProcessResult(LendApplyInfoBo lendApplyInfoBo) {
        if (lendApplyInfoBo.getSubmitStatus() == LendSubmitStatusEnum.SUBMIT_FAILURE || lendApplyInfoBo.getSubmitStatus() == LendSubmitStatusEnum.LEND_FAILED || lendApplyInfoBo.getSubmitStatus() == LendSubmitStatusEnum.FAIL) {
            return AbstractBizFlowProcess.createErrorProcessResult(lendApplyInfoBo.getErrorMessage());
        }
        return AbstractBizFlowProcess.createSuccessProcessResult();
    }
}
