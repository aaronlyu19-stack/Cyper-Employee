package cn.caijiajia.fundcore.service.pipeline.infopush;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.converter.ConverterService;
import cn.caijiajia.fundcore.service.fundcore.infopush.BizFlowInfoPushResultProcess;
import cn.caijiajia.fundcore.service.fundcore.infopush.GeneraCommonInfoPushQuery;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_INFO_PUSH_STATUS;
import static cn.caijiajia.fundcore.service.fundcore.infopush.BizFlowInfoPushResultProcess.PROCESS_CONTEXT;
import static cn.caijiajia.fundcore.service.fundcore.infopush.SerialInpushGenerator.COMMON_SERIAL_KEY;
@Slf4j
@Service
public class CommonInfoPushQueryProcess extends AutoNameProcess<CommonInfoPushBo> {
    @Autowired
    private GeneraCommonInfoPushQuery generaCommonInfoPushQuery;
    @Autowired
    private BizFlowInfoPushResultProcess bizFlowInfoPushResultProcess;
    @Autowired
    private ConverterService converterService;

    @Override
    /**
     * 走查询 查询结果处理 在处理成功之后返回
     */
    protected ProcessResult doProcess(ProcessContext<CommonInfoPushBo> processContext, CommonInfoPushBo commonInfoPushBo) {
        processContext.addFact(FACT_INFO_PUSH_STATUS, StatusEnum.PROCESS);
        if(commonInfoPushBo.getAttch(COMMON_SERIAL_KEY)==null){
            log.warn("通用信息推送请求的流水号不存在请求参数{}", JSONObject.toJSONString(commonInfoPushBo));
        }
        CommonPushInfoResult process = generaCommonInfoPushQuery.process(commonInfoPushBo, converterService.getConversionService().convert(commonInfoPushBo, CommonPushInfoResult.class));
        if(process==null||process.getStatus()==null){
            log.warn("通用信息推送结果异常 请求流水号={} 请求信息={}",processContext.getBizSerial(),JSONObject.toJSONString(commonInfoPushBo));
            return pause();
        }
        try{
            processContext.addFact(FACT_INFO_PUSH_STATUS,process.getStatus());
            //处理对象状态
            commonInfoPushBo.attch(PROCESS_CONTEXT,processContext);
            commonInfoPushBo.attch("result",process);
            commonInfoPushBo.attch("resultClass",process.getClass().getName());
            return bizFlowInfoPushResultProcess.process(commonInfoPushBo,process);
        }finally {
            commonInfoPushBo.unAcctch(PROCESS_CONTEXT);

        }
    }
}
