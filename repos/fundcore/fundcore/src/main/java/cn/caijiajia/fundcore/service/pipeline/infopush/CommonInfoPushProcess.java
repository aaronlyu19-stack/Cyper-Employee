package cn.caijiajia.fundcore.service.pipeline.infopush;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.infopush.BizFlowInfoPushResultProcess;
import cn.caijiajia.fundcore.service.fundcore.infopush.GeneralInfoPushService;
import cn.caijiajia.fundcore.service.fundcore.infopush.SequencePushService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_INFO_PUSH_STATUS;
import static cn.caijiajia.fundcore.service.fundcore.infopush.BizFlowInfoPushResultProcess.PROCESS_CONTEXT;
import static cn.caijiajia.fundcore.service.fundcore.infopush.SerialInpushGenerator.COMMON_SERIAL_KEY;
@Slf4j
@Service
public class CommonInfoPushProcess  extends AutoNameProcess<CommonInfoPushBo>{
    @Autowired
    private SequencePushService sequencePushService;
    @Autowired
    private GeneralInfoPushService generalInfoPushService;
    @Autowired
    private BizFlowInfoPushResultProcess bizFlowInfoPushResultProcess;

    @Override
    /**
     * 通用的消息推送
     * 1.寻找方式来生成序列化
     * 2.放入存储的序列化中 防止数据库被挂存储入库里
     * 3.请求对面获取结果 在结果确定的情况非不走查询并且放入fact中
     * 4.如果出现异常或者结果为空
     */
    protected ProcessResult doProcess(ProcessContext<CommonInfoPushBo> processContext, CommonInfoPushBo commonInfoPushProcess) {
        processContext.addFact(FACT_INFO_PUSH_STATUS, StatusEnum.PROCESS);
        String pushSerialNo;
        try {
            pushSerialNo = StringUtils.defaultIfBlank(commonInfoPushProcess.getAttch(COMMON_SERIAL_KEY,String.class),sequencePushService.generate(commonInfoPushProcess));
        } catch (Exception e) {
            log.warn("获取序列化异常",e);
            return pause();
        }
        //执行请求
        commonInfoPushProcess.attch(COMMON_SERIAL_KEY,pushSerialNo);
        CommonPushInfoResult handle = generalInfoPushService.handle(commonInfoPushProcess);
        if(handle==null||handle.getStatus()==null){
           log.warn("推送消息异常需要  业务流水号={},参数",processContext.getBizSerial(), JSONObject.toJSONString(commonInfoPushProcess));
           return pause();
        }
        //处理结果并且返回需要类型
        try{
            //设置状态
            //处理对象状态
            commonInfoPushProcess.attch(PROCESS_CONTEXT,processContext);
            commonInfoPushProcess.attch("result",handle);
            commonInfoPushProcess.attch("resultClass",handle.getClass().getName());
            return bizFlowInfoPushResultProcess.process(commonInfoPushProcess,handle);
        }finally {
            commonInfoPushProcess.unAcctch(PROCESS_CONTEXT);
        }
    }
}
