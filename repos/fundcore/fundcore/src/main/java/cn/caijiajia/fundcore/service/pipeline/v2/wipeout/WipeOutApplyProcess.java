package cn.caijiajia.fundcore.service.pipeline.v2.wipeout;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.WipeOutResult;
import cn.caijiajia.fundcore.bo.trans.IWipeOutTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.wipeout.IWipeOutService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 抹账申请Process
 *
 * @Author wangjingyuan
 * @Date 2019-09-19 19:34
 * @Version 1.0
 **/
@Slf4j
public class WipeOutApplyProcess extends AutoNameProcess<IWipeOutTransBo> {

    @Autowired
    private IWipeOutService wipeOutService;

    @Override
    protected ProcessResult doProcess(ProcessContext<IWipeOutTransBo> context, IWipeOutTransBo requestParam) {
        try {
            // 针对多次调用抹账的情况，清除之前抹账的结果
            requestParam.setWipeOutResult(null);
            // 执行抹账操作
            WipeOutResult result = wipeOutService.handle(requestParam);
            // 当网关未返回抹账结果时，自行封装抹账未明结果
            if (result == null) {
                String errMsg = new StringBuilder().append(DbKeyThreadlocalStore.getBankThreadLocal())
                        .append("抹账结果为空").toString();
                result = WipeOutResult.builder()
                        .status(StatusEnum.PROCESS)
                        .retCode(String.valueOf(ErrorResponse.RESPONSE_BLANK_CODE))
                        .retMsg(errMsg)
                        .build();
            }
            requestParam.setWipeOutResult(result);
            return next();
        } catch (Exception e) {
            String errMsg = new StringBuilder().append(DbKeyThreadlocalStore.getBankThreadLocal())
                    .append("抹账异常").toString();
            log.warn(errMsg, e);
            // 异常时封装抹账未明结果
            WipeOutResult result = WipeOutResult.builder()
                    .status(StatusEnum.PROCESS)
                    .retCode(String.valueOf(ErrorResponse.SYSTEM_ERROR_CODE))
                    .retMsg(errMsg)
                    .build();
            requestParam.setWipeOutResult(result);
            return next();
        } finally {
            context.addFact(DecisionInputConstant.FACT_WIPEOUT_SUCCESS, YesNoEnum.NO);
        }
    }
}
