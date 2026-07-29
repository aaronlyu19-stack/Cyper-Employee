package cn.caijiajia.channelcore.difference.skzx.conver.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.skzx.conver.SkzxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.credit.SkzxQueryCreditResponse;
import cn.caijiajia.channelcore.difference.skzx.exception.ParamConvertException;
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
@HttpHandlerConvertor(routeName = SystemConstant.SKZX_ROUTENAME, routeKey = "skzxQueryCredit")
public class SkzxQueryCreditConvertor extends SkzxGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("skzx查询授信额度请求参数:{}", requestBody);
        SkzxQueryCreditRequest skzxQueryCreditRequest = JSON.parseObject(requestBody, SkzxQueryCreditRequest.class);
        ValidateUtil.validate(skzxQueryCreditRequest);
        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(skzxQueryCreditRequest.getUserId());
        qcr.setApplyNo(skzxQueryCreditRequest.getCreditApplyNo());
        return qcr;
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        if (obj == null) {
            throw new BizException("授信记录不存在");
        }
        PreconditionUtil.checkArgument(obj instanceof SkzxQueryCreditResponse, () -> new ParamConvertException("AccessResponse Illegal"));
        return (SkzxQueryCreditResponse) obj;
    }

}
