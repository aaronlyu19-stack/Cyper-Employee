package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import cn.caijiajia.fundcore.bo.common.CommonPushInfoResult;
import cn.caijiajia.fundcore.bo.common.CommonPushQueryGwBo;
import cn.caijiajia.fundcore.service.fundcore.converter.ConverterService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.service.fundcore.infopush.CommonPushGwService.CURR_OBTAIN_TYPE_ENUM;
import static cn.caijiajia.fundcore.service.fundcore.infopush.CommonPushGwService.CURR_TRANS_CODE_ENUM;

@Service
@Slf4j
public class GwCommonInfoPushQuery implements CommonInfoPushQueryService {
    @Autowired
    private ConverterService converterService;
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    private List <FullGwCommonReqHandleHelper> fullGwCommonReqHandleList;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    public void init(List <FullGwCommonReqHandle> fullGwCommonReqHandles) {
        fullGwCommonReqHandleList = fullGwCommonReqHandles.stream().map(FullGwCommonReqHandleHelper::handle).collect(Collectors.toList());
    }

    @Override
    public CommonPushInfoResult process(CommonInfoPushBo commonInfoPushBo, CommonPushInfoResult commonPushInfoResult) {
        CommonPushQueryGwBo convert = converterService.getConversionService().convert(commonInfoPushBo, CommonPushQueryGwBo.class);
        JSONObject extendedData = obtainDataFlowService.obtainDate(convert.getBank(), convert.getObtainTypeEnum(), commonInfoPushBo);
        commonInfoPushBo.attch(CURR_TRANS_CODE_ENUM, convert.getTransCodeEnum());
        commonInfoPushBo.attch(CURR_OBTAIN_TYPE_ENUM, convert.getObtainTypeEnum());
        //获取到扩展数据之后
        Object req = null;
        for (FullGwCommonReqHandleHelper fullGwCommonReqHandleHelper : fullGwCommonReqHandleList) {
            if (fullGwCommonReqHandleHelper.resolvableType.isInstance(commonInfoPushBo)) {
                req = fullGwCommonReqHandleHelper.fullGwCommonReqHandle.fullCommonPushReq(commonInfoPushBo, extendedData);
            }
        }
        if (req instanceof String) {
            return fundGatewayAdaptor.sendMsg(convert.getBank(), convert.getTransCodeEnum(), (String) req, convert.getResultClass());
        } else {
            return fundGatewayAdaptor.sendMsg(convert.getBank(), convert.getTransCodeEnum(), JSONObject.toJSONString(req), convert.getResultClass());

        }
    }


    private static class FullGwCommonReqHandleHelper {
        private ResolvableType resolvableType;
        private FullGwCommonReqHandle fullGwCommonReqHandle;

        private FullGwCommonReqHandleHelper(ResolvableType resolvableType, FullGwCommonReqHandle fullGwCommonReqHandle) {
            this.resolvableType = resolvableType;
            this.fullGwCommonReqHandle = fullGwCommonReqHandle;
        }

        static FullGwCommonReqHandleHelper handle(FullGwCommonReqHandle fullGwCommonReqHandle) {
            ResolvableType resolvableType = ResolvableType.forType(fullGwCommonReqHandle.getClass()).as(FullGwCommonReqHandle.class).getGeneric(0);
            return new FullGwCommonReqHandleHelper(resolvableType, fullGwCommonReqHandle);
        }
    }
}
