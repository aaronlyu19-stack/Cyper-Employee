package cn.caijiajia.fundcore.service.standard.creditportrait.focusloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.creditportrait.focusloan.handler.IFileSyncHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
class FundStandardXdCreditSynFileProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private List<IFileSyncHandler> fileSyncHandlers;


    /**
     * 注意这不能有bank查询的逻辑
     *
     * todo 1.联合贷上传资料给小贷，上下文中的bank为联合行的bank 注意注意！！！
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        Map<String, Object> facts = processContext.getFacts();
        String fileScene = (String) facts.get(DecisionInputConstant.FILE_SCENE);
        // 根据fileScene找到对应的处理器,找不到则默认使用凭证处理器
        IFileSyncHandler handler = fileSyncHandlers.stream()
                .filter(h -> h.support(fileScene))
                .findFirst()
                .orElseGet(() -> fileSyncHandlers.stream()
                        .filter(h -> h.getClass().getSimpleName().equals("ContractFileSyncHandler"))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("未找到凭证处理器")));

        CommonResult commonResult = handler.handle(processContext, lendTransBo);
        if (StatusEnum.SUCCESS.equals(commonResult.getStatus())) {
            return createSuccessProcessResult();
        }
        return createPausedProcessResult("同步信息未成功，待重试！");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
