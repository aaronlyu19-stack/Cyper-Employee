package cn.caijiajia.channelcore.difference.yzf.conver.access;

import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.access.YzfAccessRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.access.AccessTargetInterface;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import java.util.Optional;
import java.util.regex.Pattern;
import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_CERTIFICATENO;


@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "access")
public class YzfAccessConvert extends YzfGroovyHttpConvertor {
    private static final String REGEX_NAME ="[\\u4e00-\\u9fa5]+";

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("翼支付撞库请求参数:{}", requestBody);
        YzfAccessRequest yzfAccessRequest = JSONObject.parseObject(requestBody, YzfAccessRequest.class);
        ValidateUtil.validate(yzfAccessRequest);
        String idNoMd5 = yzfAccessRequest.getIdNo();
        String productId = yzfAccessRequest.getProductId();
        String userId = yzfAccessRequest.getUserId();
        String mobileMd5 = yzfAccessRequest.getMobileNo();
        AccessExtendRequest ar = AccessExtendRequest.accessV1RequestBuilder()
    	        .channel(YzfSystemConstant.RouteName_Code)
    	        .idNo(null).idNoMd5(idNoMd5)
    	        .md5(idNoMd5).md5Type(MD5_TYPE_CERTIFICATENO).mobile(null)
    	        .mobileMd5(mobileMd5).name(checkName(yzfAccessRequest.getName()))
    	        .userId(userId)
            .build();
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ar).map(AccessExtendRequest::getMd5).orElse(""));
        JSONObject extInfo=new JSONObject();
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MD5TYPE,MD5_TYPE_CERTIFICATENO.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_AccessStep, AccessStepEnum.ACCESS.name());
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_MOBILEMD5, mobileMd5);
        extInfo.put(AccessTargetInterface.ACCESS_RUN_ARGUMENT_IDNOMD5, idNoMd5);
        ar.setExtInfo(extInfo.toJSONString());
        ar.setProductId(productId);
        ar.setExtJsonObject(extInfo);
        return ar;
    }

    @Override
    public Response convertToDto(Object obj) {
        return (DefaultResponseBody) obj;
    }

    private String checkName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        if(Pattern.matches(REGEX_NAME, name.trim().replace("·",""))){
            return  name.trim();
        }else {
            throw new BizException(ChannelBusinessErrorEnum.NAME_ERROR.getCode(), "姓名格式非法");
        }

    }
}
