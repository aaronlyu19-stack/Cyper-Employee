package cn.caijiajia.channelcore.difference.defaults.controller;

import cn.caijiajia.channelcore.entity.InDTO;
import cn.caijiajia.channelcore.entity.OutDTO;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;
/**
 * <strong>业务主入口</strong>
 * @author shaowei.duan
 */
@Controller
@RequestMapping(value = "/default")
public class BusinessMainContoller extends BaseController{

	@RequestMapping( value = {"/{routeName}/{routeKey}","/test/{routeName}/{routeKey}"}
			,method = { RequestMethod.GET, RequestMethod.POST })
	@ResponseBody
	public Response init(HttpServletRequest httpServletRequest, 
			 @PathVariable("routeName") String routeName , @PathVariable("routeKey") String routeKey ,
			 @RequestBody String jsonBody, @RequestHeader HttpHeaders headers) {
		HttpReqContextLocal.creation() ;
		HttpReqContextLocal.get().refreshRequestHeaders(headers);
		logger.info(">>>服务组:{} , 路由名:{} , 路由接口:{} , 报文原本大小:{}","Null",routeName,routeKey,
				headers.getContentLength());
		JSONObject jsonObject = null ;
		try {
			jsonObject = JSON.parseObject(jsonBody);
			String bizContent = jsonObject.getString("bizContent");
			if (StringUtils.isNotBlank(bizContent)) {
				jsonBody = bizContent ; // 提起bizContent变量
			} else logger.info("收到请求实际报文大小:{}",jsonBody.getBytes().length);
		} catch (Exception e) {
			throw new BizException(RespChannelCoreCode.STATUS_400.getCode(),"参数格式json不合法.",e);
		} finally {
			if (jsonObject == null || 
					StringUtils.isBlank(jsonObject.getString("bizContent"))) {
				InDTO inDto = InDTO.builder().bizContent(jsonBody).partner(routeName)
				.requestNo(UUID.randomUUID().toString())
				.requestTime(String.valueOf(System.currentTimeMillis()))
				.build() ;
				HttpReqContextLocal.get().refreshRequest(inDto);
			} ;
		} ;
		/*ParameterThreadLocal.setRequestChannel(routeName);*/
		InDTO inDto = (InDTO)HttpReqContextLocal.get().getRequest() ;
		Response response = handle (null ,routeName,routeKey,jsonBody);
		return OutDTO.builder()
				.partner(inDto.getPartner())
				.responseNo(inDto.getRequestNo())
				.responseTime(String.valueOf(System.currentTimeMillis()))
				.bizContent(response).build();
	} ;
}
