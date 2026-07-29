package cn.caijiajia.fundcore.service.pipeline.creditportrait;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.LprApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.CREDIT_APPLY_NO;

/**
 * @Description: 设置人行前置失败
 * @Author: zhanghua
 * @CreateDate: 2019/11/11 11:51 上午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/11/11 11:51 上午
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Component
public class HtPortraitFailProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditPortraitService creditPortraitService;
    /**
     * 设置人行前置失败
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        try {
            LprApplyResult result = LprApplyResult.builder()
                    .status(StatusEnum.FAIL).bussSeqNo(lendTransBo.getDataJson().getString(CREDIT_APPLY_NO))
                    .isFundRetMsg(false)
                    .retMsg("获取影像资料失败").build();
            // 将授信结果存储到上下文中
            lendTransBo.getLendProcess().setPortraitResult(result);
            // 设置输入项，进入成功或失败路线
            doAfterThings(lendTransBo);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } catch (Exception e) {
            return ProcessResult.builder()
                    .processExecStatus(BizFlowStatus.PAUSED)
                    .build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


    public void doAfterThings(LendTransBo lendTransBo) {

        creditPortraitService.updatePortrait(lendTransBo);
    }
}
