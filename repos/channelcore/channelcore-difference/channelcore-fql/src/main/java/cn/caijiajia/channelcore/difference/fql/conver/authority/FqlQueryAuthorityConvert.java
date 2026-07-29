package cn.caijiajia.channelcore.difference.fql.conver.authority;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.fql.constants.authority.SceneEnum;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.authority.FqlQueryAuthorityRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.authority.FqlQueryAuthorityResponse;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @description: 查询鉴权
 * @author: xiajiyun
 * @createDate: 2023-04-06 10:27 上午
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "queryAuthority")
public class FqlQueryAuthorityConvert extends FqlGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        FqlQueryAuthorityRequest fqlAccessRequest = JSON.parseObject(requestBody, FqlQueryAuthorityRequest.class);
        ValidateUtil.validate(fqlAccessRequest);
        Integer scene = fqlAccessRequest.getScene();
        SceneEnum resolve = SceneEnum.resolve(scene);
        PreconditionUtil.checkArgument(Objects.nonNull(resolve),
                () -> new ParamConvertException("场景错误"));
        String extTrade = fqlAccessRequest.getExTrade();
        String extRepay = fqlAccessRequest.getExRepay();
        if (SceneEnum.LOAN_AUTHENTICATION.equals(resolve)) {
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(extTrade),
                    () -> new ParamConvertException("借款扩展信息不能为空"));
            FqlQueryAuthorityRequest.ExtTrade extTrade1 = JSON.parseObject(extTrade, FqlQueryAuthorityRequest.ExtTrade.class);
            ValidateUtil.validate(extTrade1);
            fqlAccessRequest.setExTradeObj(extTrade1);
        } else {
            PreconditionUtil.checkArgument(StringUtils.isNotBlank(extRepay),
                    () -> new ParamConvertException("还款扩展信息不能为空"));
            FqlQueryAuthorityRequest.ExtRepay extRepay1 = JSON.parseObject(extRepay, FqlQueryAuthorityRequest.ExtRepay.class);
            ValidateUtil.validate(extRepay1);
            fqlAccessRequest.setExRepayObj(extRepay1);
        }
        // 构建撞库对象
        return fqlAccessRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof FqlQueryAuthorityResponse,
                () -> new ParamConvertException("FqlQueryAuthorityConvert Illegal"));
        return (FqlQueryAuthorityResponse) obj;
    }
}
