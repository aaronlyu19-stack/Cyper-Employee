package cn.caijiajia.channelcore.difference.zhx.conver.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxCreditStatusEnum;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import com.alibaba.fastjson.JSON;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "queryCredit")
public class ZhxQueryCreditConvert extends ZhxGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        QueryCreditRequest request = null;
        if (obj instanceof String) {
            request = JSON.parseObject((String) obj, QueryCreditRequest.class);
            logger.info("zhx授信查询请求参数:{}", obj);
        } else request = (QueryCreditRequest) obj;
        return request;
    }

    @Override
    public Response convertToDto(Object o) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) o;
        String result = queryCreditResponse.getResult();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) {
            queryCreditResponse.setResult(ZhxCreditStatusEnum.FUND_ACCEPTED.name());
        }
        if (RespChannelCoreCode.STATUS_F.getCode().equals(result)) {
            queryCreditResponse.setResult(ZhxCreditStatusEnum.FUND_DENIED.name());
        }
        if (RespChannelCoreCode.STATUS_P.getCode().equals(result)) {
            queryCreditResponse.setResult(ZhxCreditStatusEnum.FUND_AUDITING.name());
        }
        UserApplyLog userApply=(UserApplyLog) HttpReqContextLocal.getArgs().get("userApplyLog");
        if (userApply!=null){
            if(SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApply.getStatus())){
                queryCreditResponse.setResult(ZhxCreditStatusEnum.SUBMIT_FAIL.name());
            }
        }
        return queryCreditResponse;
    }
}
