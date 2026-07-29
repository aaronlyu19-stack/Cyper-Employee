package cn.caijiajia.channelcore.difference.zhx.conver.credit;

import cn.caijiajia.channelcore.difference.zhx.service.ZhxCreditImageSaveService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "creditApply")
public class ZhxCreditApplyConvert extends ZhxGroovyHttpConvertor {

	@Autowired
	private ZhxCreditImageSaveService zhxCreditImageSaveService;

	@Override
	public Request convertorToRequest(Object var1) {
		CreditApplyRequest request = null;
        if (var1 instanceof String) {
            request = JSON.parseObject((String) var1, CreditApplyRequest.class);
            logger.info("zhx授信提交请求参数:{}", var1);
        } else {
        	request = (CreditApplyRequest) var1;
        }
		zhxCreditImageSaveService.saveCreditImageFile(HttpReqContextLocal.getChannel(),request);
		request.getIdentificationInfoBO().getIdCardFront().setImgBase64(null);
		request.getIdentificationInfoBO().getIdCardBack().setImgBase64(null);
		request.getFaceInfoBO().getFacePhoto().setImgBase64(null);
	    return request;
	}

	@Override
	public Response convertToDto(Object var1) {
		logger.info("zhx授信提交响应:{}", var1);
		return (DefaultResponseBody) var1;
	}

}
