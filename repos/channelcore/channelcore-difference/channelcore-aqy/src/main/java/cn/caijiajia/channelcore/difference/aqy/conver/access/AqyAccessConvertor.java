package cn.caijiajia.channelcore.difference.aqy.conver.access;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.access.AqyAccessRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.access.AqyAccessResponse;
import cn.caijiajia.channelcore.difference.aqy.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;

import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_CERTIFICATENO;

/**
 * 撞库请求参数转换
 */
@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "access")
public class AqyAccessConvertor extends AqyGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        AqyAccessRequest aqyAccessRequest = JSON.parseObject(requestBody, AqyAccessRequest.class);
        ValidateUtil.validate(aqyAccessRequest);
        // 构建撞库对象
        return AccessExtendRequest.accessV1RequestBuilder()
                .channel(SystemChannel.AQY.getChannel())
                .idNoMd5(aqyAccessRequest.getIdNo())
                .md5(aqyAccessRequest.getIdNo())
                .md5Type(MD5_TYPE_CERTIFICATENO)
                .mobileMd5(aqyAccessRequest.getMobileNo())
                .name(aqyAccessRequest.getUserName())
                .userId(aqyAccessRequest.getUserId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("AccessResponse Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        // 撞库成功
        if (RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            return AqyAccessResponse.builder().result(RespChannelCoreCode.STATUS_S.getCode()).build();
        }
        // 流程异常
        String reasonCode = defaultResponseBody.getReasonCode();
        if (ChannelBusinessErrorEnum.ACCESS_ERROR.getCode().equals(reasonCode)) {
            // 系统异常
            return AqyAccessResponse.builder()
                    .result(RespChannelCoreCode.STATUS_U.getCode())
                    .reasonCode(reasonCode)
                    .reasonMsg(reasonCode)
                    .build();
        }
        // 撞库拒绝
        return AqyAccessResponse.builder().result(RespChannelCoreCode.STATUS_F.getCode()).reasonCode(reasonCode).reasonMsg(defaultResponseBody.getReasonMsg()).build();
    }
}
