package cn.caijiajia.channelcore.difference.fql.conver.access;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.constants.access.CheckStateEnum;
import cn.caijiajia.channelcore.difference.fql.constants.access.FailReasonTypeEnum;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.access.FqlAccessRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.access.FqlAccessResponse;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Md5TypeEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;


/**
 * 撞库请求参数转换
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "access")
public class FqlAccessConvertor extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        FqlAccessRequest fqlAccessRequest = JSON.parseObject(requestBody, FqlAccessRequest.class);
        ValidateUtil.validate(fqlAccessRequest);
        // 构建撞库对象
        return AccessExtendRequest.accessV1RequestBuilder()
                .channel(SystemChannel.FQL.getChannel())
                .idNoMd5(fqlAccessRequest.getCreditIdHash())
                .md5(fqlAccessRequest.getCreditIdHash())
                .md5Type(Md5TypeEnum.MD5_TYPE_CERTIFICATENO)
                .mobileMd5(fqlAccessRequest.getMobileHash())
                .name(fqlAccessRequest.getNameHash())
                .userId(fqlAccessRequest.getCreditIdHash())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("AccessResponse Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        String reasonCode = defaultResponseBody.getReasonCode();
        logger.info("defaultResponseBody = {}", JSON.toJSONString(defaultResponseBody));

        int checkState = CheckStateEnum.ACCESS_FAIL.getValue();
        Integer failReasonType = null;
        // 撞库成功
        if (RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            checkState = CheckStateEnum.ACCESS_SUCCESS.getValue();
        } else {
            // 已注册（重复撞库）
            if (ChannelBusinessErrorEnum.ACCESS_REPEATED.getCode().equals(reasonCode)) {
                failReasonType = FailReasonTypeEnum.REGISTERED.getValue();
            } else if (ChannelBusinessErrorEnum.ACCESS_USER_EXIST.getCode().equals(reasonCode)) {
                // 已授信(存量客户)
                failReasonType = FailReasonTypeEnum.CREDIT_GRANTED.getValue();
            }
        }
        FqlAccessResponse fqlAccessResponse = new FqlAccessResponse();
        fqlAccessResponse.setCheckState(checkState);
        fqlAccessResponse.setFailReasonType(failReasonType);
        return fqlAccessResponse;
    }
}
