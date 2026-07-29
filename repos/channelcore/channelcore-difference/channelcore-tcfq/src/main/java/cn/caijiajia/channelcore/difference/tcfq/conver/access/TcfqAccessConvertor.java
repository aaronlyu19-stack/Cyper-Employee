package cn.caijiajia.channelcore.difference.tcfq.conver.access;

import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.access.TcfqAccessRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.access.TcfqAccessResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;


import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_CERTIFICATENO;

/**
 * <pre>
 * 撞库请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "access")
public class TcfqAccessConvertor extends TcfqGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TcfqAccessRequest tcfqAccessRequest = JSON.parseObject(requestBody, TcfqAccessRequest.class);
        ValidateUtil.validate(tcfqAccessRequest);
        // 构建撞库对象
        return AccessExtendRequest.accessV1RequestBuilder()
                .channel(SystemChannel.TCFQ.getChannel())
                .idNoMd5(tcfqAccessRequest.getIdNo())
                .md5(tcfqAccessRequest.getIdNo())
                .md5Type(MD5_TYPE_CERTIFICATENO)
                .mobileMd5(tcfqAccessRequest.getMobileNo())
                .name(tcfqAccessRequest.getUserName())
                .userId(tcfqAccessRequest.getUserId())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("AccessResponse Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        // 撞库成功
        if (RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            return TcfqAccessResponse.builder().result(RespChannelCoreCode.STATUS_S.getCode()).build();
        }
        // 流程异常
        String reasonCode = defaultResponseBody.getReasonCode();
        if (ChannelBusinessErrorEnum.ACCESS_ERROR.getCode().equals(reasonCode)) {
            // 系统异常
            return TcfqAccessResponse.builder()
                    .result(RespChannelCoreCode.STATUS_U.getCode())
                    .reasonCode(reasonCode)
                    .reasonMsg(reasonCode)
                    .build();
        }
        // 撞库拒绝
        return TcfqAccessResponse.builder().result(RespChannelCoreCode.STATUS_F.getCode()).reasonCode(reasonCode).reasonMsg(defaultResponseBody.getReasonMsg()).build();
    }
}
