package cn.caijiajia.channelcore.difference.skzx.conver.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditLinkRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditLinkResponse;
import cn.caijiajia.channelcore.difference.skzx.exception.ParamConvertException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.SneakyThrows;


/**
 * <pre>
 * 查询授信链接请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "skzxQueryCreditLink")
public class SkzxQueryCreditLinkConvertor extends SkzxGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("skzx查询授信链接请求参数:{}", requestBody);
        SkzxQueryCreditLinkRequest skzxQueryCreditLinkRequest = JSON.parseObject(requestBody, SkzxQueryCreditLinkRequest.class);
        ValidateUtil.validate(skzxQueryCreditLinkRequest);
        return skzxQueryCreditLinkRequest;
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof SkzxQueryCreditLinkResponse, () -> new ParamConvertException("SkzxQueryCreditLinkResponse Illegal"));
        return (SkzxQueryCreditLinkResponse) obj;
    }

}
