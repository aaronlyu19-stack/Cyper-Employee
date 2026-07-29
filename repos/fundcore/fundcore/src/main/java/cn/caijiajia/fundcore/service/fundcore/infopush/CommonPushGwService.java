package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushGwBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.converter.ConverterService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.stream.Collectors;
@Service
@Slf4j
public class CommonPushGwService implements InfoPushService {
    public static final String BANK="bank";
    public static final String PUSH_OBTAIN_TYPE_ENUM="pushObtainTypeEnum";
    public static final String PUSH_TRANS_CODE_ENUM="pushTransCodeEnum";
    public static final String QUERY_OBTAIN_TYPE_ENUM="queryObtainTypeEnum";
    public static final String QUERY_TRANS_CODE_ENUM="queryTransCodeEnum";
    public static final String PRE_OBTAIN_TYPE_ENUM="preObtainTypeEnum";
    public static final String PRE_TRANS_CODE_ENUM="preTransCodeEnum";
    public static final String CURR_TRANS_CODE_ENUM="currTransCodeEnum";
    public static final String CURR_OBTAIN_TYPE_ENUM="currObtainTypeEnum";

    public static final String RESULTCLASS="resultClass";
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    private List<FullGwCommonReqHandleHelper> fullGwCommonReqHandleList;
    @Autowired
    private ConverterService converterService;

    @Autowired
    public void init(List<FullGwCommonReqHandle> fullGwCommonReqHandles){
        fullGwCommonReqHandleList=fullGwCommonReqHandles.stream().map(FullGwCommonReqHandleHelper::handle).collect(Collectors.toList());
    }

    @Override
    public CommonPushInfoResult handle(CommonInfoPushBo commonInfoPushBo) {
        CommonPushGwBo convert = converterService.getConversionService().convert(commonInfoPushBo, CommonPushGwBo.class);

        JSONObject dataJson = obtainDataFlowService.obtainDate(convert.getBank(), convert.getObtainTypeEnum(), commonInfoPushBo);

        //获取到请求流水号 填充请求数据
            commonInfoPushBo.attch(CURR_TRANS_CODE_ENUM,convert.getTransCodeEnum());
            commonInfoPushBo.attch(CURR_OBTAIN_TYPE_ENUM,convert.getObtainTypeEnum());
            Object req=null;
            for (FullGwCommonReqHandleHelper fullGwCommonReqHandleHandle : fullGwCommonReqHandleList) {
                if(fullGwCommonReqHandleHandle.resolvableType.isInstance(commonInfoPushBo)){
                    req = fullGwCommonReqHandleHandle.fullGwCommonReqHandle.fullCommonPushReq(commonInfoPushBo, dataJson);
                    break;
                }
            }
            if(req instanceof String){
               return fundGatewayAdaptor.sendMsg(convert.getBank(),convert.getTransCodeEnum(),(String)req,convert.getResultClass());

            }else {
                return fundGatewayAdaptor.sendMsg(convert.getBank(),convert.getTransCodeEnum(),JSONObject.toJSONString(req),convert.getResultClass());

            }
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
}
