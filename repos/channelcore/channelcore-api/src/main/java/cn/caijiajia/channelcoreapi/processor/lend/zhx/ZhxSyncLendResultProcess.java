package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.domain.lend.SyncLendResultBO;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.service.lend.LendEngineService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.FactsUtils;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 放款结果同步
 *
 * @author liuchenglong
 * @date 2025-02-20 11:08
 */
@Slf4j
@Service
public class ZhxSyncLendResultProcess extends BaseZhxLendApplyProcess {


    @Autowired
    private LendEngineService lendEngineService;
    @Autowired
    private LendRecordService lendRecordService;

    @Override
    public ProcessResult process(ProcessContext<ZhxLendApplyContext> processContext, ZhxLendApplyContext zhxLendApplyContext) {
        super.loadCheck(zhxLendApplyContext);
        LendSubmitBO lendSubmitBO = zhxLendApplyContext.getLendSubmitBO();
        // 进件业务对象检查
        final SyncLendResultBO  syncLendResultBO = FactsUtils.getFactsObj(processContext.getFacts(), BizFactConstant.SYNC_LEND_RESULT.getCode(), new TypeToken<SyncLendResultBO>() {});
        try {
            if (isLendFinish(syncLendResultBO)) {
                // 放款结果同步
                lendEngineService.syncLendResult(syncLendResultBO);
                // 更新授信记录状态
                updateLendStatus(syncLendResultBO, lendSubmitBO);
                //结果处理
                updateLendRecord(zhxLendApplyContext.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
                return createSuccessProcessResult();
            } else {
                return createCallbackProcessResult(LendStatus.SUBMIT_SUCCESS.getMessage());
            }
        } catch (Exception e) {
            return createCallbackProcessResult("放款结果同步失败请重试：" + e.getMessage());
        }


    }

    private static boolean isLendFinish(SyncLendResultBO syncLendResultBO) {
        return syncLendResultBO != null &&
                (LendStatus.SUCCESS == syncLendResultBO.getLendStatus() || LendStatus.FAILED == syncLendResultBO.getLendStatus() || LendStatus.DENIED == syncLendResultBO.getLendStatus());
    }

    private static void updateLendStatus(SyncLendResultBO syncLendResultBO, LendSubmitBO lendSubmitBO) {
        if (LendStatus.SUCCESS == syncLendResultBO.getLendStatus()) {
            lendSubmitBO.setLendStatus(LendStatus.SUCCESS);
            lendSubmitBO.setMsg(LendStatus.SUCCESS.getMessage());
        }
        if (LendStatus.FAILED == syncLendResultBO.getLendStatus()) {
            lendSubmitBO.setLendStatus(LendStatus.FAILED);
            lendSubmitBO.setMsg(LendStatus.FAILED.getMessage());
        }
        if (LendStatus.DENIED == syncLendResultBO.getLendStatus()) {
            lendSubmitBO.setLendStatus(LendStatus.DENIED);
            lendSubmitBO.setMsg(LendStatus.DENIED.getMessage());
        }
        lendSubmitBO.setCode(ResponseEnum.SUCCESS);
    }


    @Override
    public String getName() {
        return "放款结果同步";
    }
}
