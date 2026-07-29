package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPrePushGwBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;
import cn.caijiajia.fundcore.service.fundcore.converter.ConverterService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
@Service
public class GwPreInfoPushService extends AbstractPreInfoPushService {
    public static final String COMMONPUSHINFORESULT="commonPushInfoResult";
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    private List<FullGwCommonReqHandleHelper> fullGwCommonReqHandleList;
    @Autowired
    private ConverterService converterService;
    @Autowired
    private List<BizFlowPreInfoPushResultProcess> preInfoPushResultProcessList;

    @Autowired
    public void init(List<FullGwCommonReqHandle> fullGwCommonReqHandles){
        fullGwCommonReqHandleList=fullGwCommonReqHandles.stream().map(FullGwCommonReqHandleHelper::handle).collect(Collectors.toList());
    }
    
    @Override
    public BizFlowPreInfoPushResultProcess preInfoPush(CommonInfoPushBo commonInfoPushBo) {
        PreInfoPushResultProcess preInfoPushResultProcess = super.preInfoPush(commonInfoPushBo);
        if(preInfoPushResultProcess!=null){
            return (BizFlowPreInfoPushResultProcess) preInfoPushResultProcess;
        }
        CommonPrePushGwBo convert = converterService.getConversionService().convert(commonInfoPushBo, CommonPrePushGwBo.class);
        JSONObject jsonObject = obtainDataFlowService.obtainDate(convert.getBank(), convert.getObtainTypeEnum(), commonInfoPushBo);
        Object req=null;
        for (FullGwCommonReqHandleHelper fullGwCommonReqHandleHelper : fullGwCommonReqHandleList) {
            if(fullGwCommonReqHandleHelper.resolvableType.isInstance(commonInfoPushBo)){
                req=fullGwCommonReqHandleHelper.fullGwCommonReqHandle.fullCommonPushReq(commonInfoPushBo,jsonObject);
                break;
            }
        }
        CommonPushInfoResult commonPushInfoResult;
        BizFlowPreInfoPushResultProcess bizFlowPreInfoPushResultProcess=null;
        if(req instanceof String){
            commonPushInfoResult=fundGatewayAdaptor.sendMsg(convert.getBank(),convert.getTransCodeEnum(),(String)req,convert.getResultClass());

        }else {
            commonPushInfoResult=fundGatewayAdaptor.sendMsg(convert.getBank(),convert.getTransCodeEnum(),JSONObject.toJSONString(req),convert.getResultClass());
        }
        //
        for (BizFlowPreInfoPushResultProcess flowPreInfoPushResultProcess : preInfoPushResultProcessList) {
            ResolvableType resolvableType=ResolvableType.forType(flowPreInfoPushResultProcess.getClass()).as(BizFlowPreInfoPushResultProcess.class).getGeneric(0);
            if(resolvableType.isInstance(commonInfoPushBo)){
                bizFlowPreInfoPushResultProcess=flowPreInfoPushResultProcess;
                break;
            }
        }
        return getDefaultPreInfoPushResultProcess(commonPushInfoResult,bizFlowPreInfoPushResultProcess);
    }

    private static class FullGwCommonReqHandleHelper {
        private ResolvableType resolvableType;
        private FullGwCommonReqHandle fullGwCommonReqHandle;
        private FullGwCommonReqHandleHelper(ResolvableType resolvableType,FullGwCommonReqHandle fullGwCommonReqHandle){
            this.resolvableType=resolvableType;
            this.fullGwCommonReqHandle=fullGwCommonReqHandle;
        }
        static FullGwCommonReqHandleHelper handle(FullGwCommonReqHandle fullGwCommonReqHandle){
            ResolvableType resolvableType=ResolvableType.forType(fullGwCommonReqHandle.getClass()).as(FullGwCommonReqHandle.class).getGeneric(0);
            return new FullGwCommonReqHandleHelper(resolvableType,fullGwCommonReqHandle);
        }
    }

    private BizFlowPreInfoPushResultProcess  getDefaultPreInfoPushResultProcess(CommonPushInfoResult commonPushInfoResult,BizFlowPreInfoPushResultProcess preInfoPushResultProcess){
        return (commonInfoPushBo, processContext) -> {
            try {
                commonInfoPushBo.attch(COMMONPUSHINFORESULT,commonPushInfoResult);
                if(preInfoPushResultProcess==null){
                    throw new CjjClientException(1001,"不存在处理预先推送消息的情况");
                }
                return preInfoPushResultProcess.process(commonInfoPushBo,processContext);
            } finally {
                commonInfoPushBo.unAcctch(COMMONPUSHINFORESULT);

            }

        };
    }

}
