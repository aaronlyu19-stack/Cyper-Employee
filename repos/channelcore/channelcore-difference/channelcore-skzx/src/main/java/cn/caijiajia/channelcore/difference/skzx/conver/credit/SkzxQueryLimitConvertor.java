package cn.caijiajia.channelcore.difference.skzx.conver.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditLimitRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.difference.skzx.exception.ParamConvertException;
import cn.caijiajia.channelcore.difference.skzx.mapstruct.CreditQueryMapping;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.SneakyThrows;


/**
 * <pre>
 * 查询授信额度请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "skzxQueryCreditLimit")
public class SkzxQueryLimitConvertor extends SkzxGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("skzx查询授信额度和产品请求参数:{}", requestBody);
        SkzxQueryCreditLimitRequest queryCreditLimitRequest = JSON.parseObject(requestBody, SkzxQueryCreditLimitRequest.class);
        ValidateUtil.validate(queryCreditLimitRequest);
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(queryCreditLimitRequest.getUserId());
        qcr.setApplyNo(queryCreditLimitRequest.getCreditApplyNo());
        return qcr;
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        if (obj == null) {
            throw new BizException("授信记录不存在");
        }
        PreconditionUtil.checkArgument(obj instanceof SkzxQueryCreditResponse, () -> new ParamConvertException("AccessResponse Illegal"));
        return CreditQueryMapping.INSTANCE.toQueryCreditLimitResponse((SkzxQueryCreditResponse) obj);
    }

}
