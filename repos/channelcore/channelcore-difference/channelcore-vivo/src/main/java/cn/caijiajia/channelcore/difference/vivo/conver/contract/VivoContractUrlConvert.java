package cn.caijiajia.channelcore.difference.vivo.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.contract.VivoContractUrlRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.contract.VivoContractUrlResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;


/**
 * @author lizhongbao
 * @description ContractUrlConvert
 * @date 2020/9/21 11:00
 */
@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "contractUrl")
public class VivoContractUrlConvert extends VivoGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        VivoContractUrlRequest vivoContractUrlRequest = JSON.parseObject(obj.toString(), VivoContractUrlRequest.class);
        ValidateUtil.validate(vivoContractUrlRequest);
        String channel = HttpReqContextLocal.getChannel();
        String userId = StringUtils.EMPTY;
        String uid = StringUtils.EMPTY;
        //
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuidNoStatus(vivoContractUrlRequest.getOpenId(), channel);
        if (null != ua) {
            userId = ua.getCuid();
            uid = ua.getUid();
        }
        HttpReqContextLocal.get().getArguments().put("vivoContractUrlRequest", vivoContractUrlRequest);
        ContractUrlRequest contractUrlRequest = this.convertContractUrlRequest(vivoContractUrlRequest, userId, uid);
        return contractUrlRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof ContractUrlResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }
        VivoContractUrlResponse vivoContractUrlResponse = convertContractUrlResponse((ContractUrlResponse) obj);
        return VivoResponseBody.success(vivoContractUrlResponse);
    }

    private ContractUrlRequest convertContractUrlRequest(VivoContractUrlRequest request, String userId, String uid) {
        ContractUrlRequest contractUrlRequest = ContractUrlRequest.builder()
                .userId(userId)
                // oppo场景 与 huanbei 映射处理
                .contractPage(this.convertContractPage(Integer.valueOf(request.getScene())))
//                .amount(request.getAmount())
//                .term(request.getPeriod())
                .uid(uid)
                .build();

        return contractUrlRequest;
    }


    private VivoContractUrlResponse convertContractUrlResponse(ContractUrlResponse response) {
        String serviceData = HttpReqContextLocal.get().getArguments().get("serviceData").toString();
        VivoContractUrlRequest vivoContractUrlRequest = (VivoContractUrlRequest) HttpReqContextLocal.get().getArguments().get("vivoContractUrlRequest");

        List<VivoContractUrlResponse.ProtocolInfo> protocolInfo = new ArrayList<>();
        protocolInfo.add(
                VivoContractUrlResponse.ProtocolInfo.builder()
                        .protocolName(ContractTypeEnum.getContractType(serviceData).getDesc())
                        .protocolType(this.getProtoType(serviceData))
                        .protocolUrl(response.getContractUrl())
                        .status("00")
                        .build()
        );

        VivoContractUrlResponse vivoContractUrlResponse = VivoContractUrlResponse.builder()
                .openId(vivoContractUrlRequest.getOpenId())
                .creditRefNo(vivoContractUrlRequest.getCreditRefNo())
                .protocolInfo(protocolInfo)
                .partnerBusinessTime(DateUtil.getNewDate())
                .build();

        return vivoContractUrlResponse;
    }


    /**
     * vivo scene
     * 1: 授信    有
     * 2: 绑卡    有
     * 3: 借款    有
     * 4: 还款
     * <p>
     * hb return
     * 1:     注册
     * 2:     借款
     * 3：    绑卡
     * 4：    还款
     * 5:     授信
     */
    private int convertContractPage(int contractPage) {
        if (contractPage == 1) {
            return 5;
        } else if (contractPage == 2) {
            return 3;
        } else if (contractPage == 3) {
            return 2;
        } else if (contractPage == 4) {
            return 4;
        }
        return contractPage;

    }

    private String getProtoType(String serviceData) {
        ContractTypeEnum contractTypeEnum = ContractTypeEnum.getContractType(serviceData);
        switch (contractTypeEnum) {
            case CREDIT_APPLY:
                return "011010001";
            case LEND:
                return "011010003";
            case BIND_CARD:
                return "011010002";
            default:
                return serviceData;
        }
    }


}
