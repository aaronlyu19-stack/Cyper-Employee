package cn.caijiajia.channelcore.difference.didi.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.contract.DidiContractUrlRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.contract.DidiContractUrlResponse;
import cn.caijiajia.channelcore.difference.didi.enums.DidiContractTypeEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.ContractUrlResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author xyq
 * @description ContractUrlConvert
 * @date 2021/11/27
 */
@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "contractUrl")
public class DidiContractUrlConvert extends DidiGroovyHttpConvertor {
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        DidiContractUrlRequest didiContractUrlRequest = JSON.parseObject(obj.toString(), DidiContractUrlRequest.class);
        ValidateUtil.validate(didiContractUrlRequest);
        String channel = HttpReqContextLocal.getChannel();
        String userId = StringUtils.EMPTY;
        String uid = StringUtils.EMPTY;
        //
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(didiContractUrlRequest.getApplicationId(), channel);
        if (null != ua) {
            userId = ua.getCuid();
            uid = ua.getUid();
        }
        HttpReqContextLocal.getArgs().put("didiContractUrlRequest", didiContractUrlRequest);
        HttpReqContextLocal.getArgs().put("userApply", ua);
        return this.convertContractUrlRequest(didiContractUrlRequest, userId, uid);
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof ContractUrlResponse)) {
            logger.error("非法的响应对象");
            throw new RuntimeException("返回的格式非法.");
        }

        ContractUrlResponse contractUrlResponse = (ContractUrlResponse) obj;

        return this.convertContractUrlResponse(contractUrlResponse);
    }

    private ContractUrlRequest convertContractUrlRequest(DidiContractUrlRequest request, String userId, String uid) {
        ContractUrlRequest contractUrlRequest = ContractUrlRequest.builder()
                .userId(userId)
                // didi场景 与 huanbei 映射处理
                .contractPage(this.convertContractPage(request.getContractType()))
//                .amount(request.getAmount())
//                .term(request.getPeriod())
                .uid(uid)
                .build();

        return contractUrlRequest;
    }


    private DidiContractUrlResponse convertContractUrlResponse(ContractUrlResponse contractUrlResponse) {
        List<DidiContractUrlResponse.ProtocolInfo> protocolInfo = new ArrayList<>();
        String contractLabel = "";
        DidiContractUrlRequest didiContractUrlRequest = (DidiContractUrlRequest) HttpReqContextLocal.getArgs().get("didiContractUrlRequest");
        if (DidiContractTypeEnum.CREDIT.name().equals(didiContractUrlRequest.getContractType())) {
            contractLabel = "授信申请相关协议";
            protocolInfo.add(
                    DidiContractUrlResponse.ProtocolInfo.builder()
                            .contractLabel(contractLabel)
                            .contractContent(contractUrlResponse.getContractUrl())
                            .contractType("URL")
                            .build()
            );
        }

        if (DidiContractTypeEnum.APPLY.name().equals(didiContractUrlRequest.getContractType())) {
            contractLabel = "相关协议";
            List<ContractUrlResponse> contractUrlResponseList = (List<ContractUrlResponse>) HttpReqContextLocal.getArgs().get("contractUrlResponseList");
            // 首支判断
            boolean firstLent = true;
            UserApply ua = (UserApply) HttpReqContextLocal.getArgs().get("userApply");
            if (ua != null) {
                List<LendOrder> orders = lendOrderWrapMapper.queryLentOrdersByUid(ua.getUid());
                firstLent = CollectionUtils.isEmpty(orders);
            }

            didiContractUrlRequest.getApplicationId();
            if (CollectionUtils.isNotEmpty(contractUrlResponseList)) {
                for (ContractUrlResponse contractUrlRes : contractUrlResponseList) {
                    if (2 == contractUrlRes.getContractPage()) {
                        contractLabel = "借款申请相关协议";
                    }
                    if (3 == contractUrlRes.getContractPage()) {
                        //非首支 不展示绑卡协议
                        if (!firstLent) {
                            continue;
                        }
                        contractLabel = "绑卡申请相关协议";
                    }

                    protocolInfo.add(
                            DidiContractUrlResponse.ProtocolInfo.builder()
                                    .contractLabel(contractLabel)
                                    .contractContent(contractUrlRes.getContractUrl())
                                    .contractType("URL")
                                    .build()
                    );
                }
            }
        }

        return DidiContractUrlResponse.builder()
                .contractList(protocolInfo)
                .build();
    }


    /**
     * didi scene
     * CREDIT: 授信    有
     * CHANGE_CARD: 绑卡    有
     * APPLY: 借款    有
     * 4: 还款
     * <p>
     * hb return
     * 1:     注册
     * 2:     借款
     * 3：    绑卡
     * 4：    还款
     * 5:     授信
     */
    private Integer convertContractPage(String contractPage) {
        DidiContractTypeEnum didiContractTypeEnum = DidiContractTypeEnum.valueOf(contractPage);
        switch (didiContractTypeEnum) {
            case CREDIT:
                return 5;
            case CHANGE_CARD:
                return 3;
            case APPLY:
                return 2;
            default:
                break;
        }
        throw new ServiceException(ChannelBusinessErrorEnum.CONTRACT_NO_MATCH);
    }


}
