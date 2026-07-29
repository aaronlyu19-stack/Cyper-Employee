package cn.caijiajia.channelcore.difference.eleme.handle;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.eleme.entity.webvo.login.ElemeLoginRequest;
import cn.caijiajia.channelcore.difference.eleme.entity.webvo.login.ElemeLoginResponse;
import cn.caijiajia.channelcore.difference.eleme.web.filter.util.AesUtil;
import cn.caijiajia.channelcore.difference.eleme.web.filter.util.RsaUtil;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.user.common.req.LoginByUidReq;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.RegisteredPayload;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.xiaoleilu.hutool.date.DateUtil;
import com.xiaoleilu.hutool.util.StrUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.util.Map;
import java.util.TreeMap;

@RestFulHandler(name = "init", describe = "【接口】免密登入服务")
public class ElemeLoginHandlerService extends AbsRestFulHandlerService<ElemeLoginRequest, ElemeLoginResponse> {
	@Value("#{${system.api.public_key}}")
	private Map<String,String> systemGroup ;
	@Resource
    private ConfigsUtil configsUtil;
	@Autowired
	private UserFeignClient userFeignClient;
	@Autowired
	private UserInfoWrapMapper userInfoWrapMapper;
	//饿了么比较特殊，生成的2048
	private String systemPrivateKey = "MIIEvwIBADANBgkqhkiG9w0BAQEFAASCBKkwggSlAgEAAoIBAQCc6EO1buA8G9cJJrrIWBrsfqOe5xwyLwLfDQZbsmGZ8RqRb2smeFeOrPAFvl7IyY_zSv8HwiX3Zy9KOR8N093XQL8yGUjc08tRz8plQY5aAFJxsPgdHs23IEVowLd97kJSZq_5sCCpLLJ-QEOrocGxIGBpukJSJpO43clGhFGg2CkTXKDN2phWduuEITW6cZwzQBmmh5ukGgTT-ngm6_b94X0j_mF60i62lC0LqcLFqvQ4JBw28LP0lVpMhAh59rwYE3wkbM7yXfYGxPhlZhxByGIiMiWsF_UcvLEBhizfCRLbsu_if6jLYwN6rSwNp2EaGIhhEFO-0Xl-jNcjsc5pAgMBAAECggEBAIBKxHnHc16SYMshuJzwtOrjTMMzMfGyUIWxr54wBu-InHGHiTPGN8j3i7UWh4dijumdS1K7orFb0-W7OLHkpkFGtk2vMM0l-tskq9cIt-zM0JwW13dv5UGzCC1zTVSRB_c58O6V3M6WNkdWIj5mHunFkC9CVNG4qxX_eX_H1rpMW3sVv1l__0jPi8DboBSWIrKsWlKi2HSlTUBGnGenrw8RgvV5Hkw2xmY1DDettPkt2TpvZpDfQl-Y3SjCeOjVWFDGx4gNNYReurHuIhx5PjYTEqa5a42jMpirIJ5SmuhQtbodLADXxj9mzaXgLnsr8Qygp41QnBt9R9f7ZhfAuQECgYEA0qUMM4bx6e9znbgHmWhp1PZhSqSNR3xNy0bfMakLe75TYDB2fbLjCaoFDwLXF-mswjsrbtwMEesVe21xcMaFQCbIs58TQU340w4QyYZ7axXq12Olp28xfglS0MToLaDL5TBo0W5B2oELhEGCoodd21f0hPVvPjF-6q2vz3d0SCECgYEAvrEni0msZArN1Pf74-75O_17mZiHbjMmcCGBKmsIv0kDAzXexhBJ09UXNLbgJXMNXJtDvs5IqYO3GpsQATlUjlIir0NnLj94WenzrhinyQm6p0zXGLd3kxFNoo_8zL7r7ZDndFG4eKsA-hxObbQoh0BAqu2A7NQaen8AImWtnUkCgYEAhhMLqxhvjkkdO_xQyfJNuoF_97S5QBD8qzBXDBLe_kpsY0M1iFh-bj5LrfxO0CeqEI783DkvbZBGQiOtGu0hD24gPUQ5S03H3P6M7NiuYcC3k5UXcXUy-VgR4FQUvEYmwaCIdxVI0T1mCS5xaeXjdaOMPbzCq8FxWQpoZxNPbkECgYAgIPUKsNUM3g0kDswv8Tmo8-J5VIus841MYzjCDtqgcArD5bWtJV1rBYItbYqChMoBil91rIftl7WoE-w0aJZojEovwWmHD0aVz6cw9BKA-tSqD3ZGQdMxwj6UXzI2xQw3MKzumj48hoNZoJ9OOIaDkz3SDsYkIPB9Jxy8ruj7kQKBgQCyORIuMdiAnk6uMHgYZZ9hhtEqsuky7SWwVUwP_euqWTqPFBvx4ns_AN67PRZ5NxZR2iEumsrCvXFbSOQLmcT0TfCdCnm4kF7L_H40P2BIWkabbJr4uPv-biwqDSIUdx37CDyv-1s98Zl6T8E1HsEeRDS2nQuxZNjrEHu5bUvNvQ";


	@Override
	public void verifyParameter(ElemeLoginRequest request) throws BizException {
		HttpReqContextLocal.get().refreshHttpStatus(HttpStatus.FOUND);
		ServletRequestAttributes requestAttributer = null ;
		try {
			requestAttributer = (ServletRequestAttributes)
					           RequestContextHolder.currentRequestAttributes();
		} catch (Exception e) {
			logger.warn("获取上下文ServletRequest对象异常" , e);
		}
		boolean isInternalValid = false ; //内部验证标记
		boolean rsaSignVerify = false ; //验证签标记
		if ( null != requestAttributer) {
			HttpServletRequest servletRequest = requestAttributer.getRequest() ;
			String requestUri = servletRequest.getRequestURI();
			if (requestUri.contains("test")) {
				isInternalValid = true ;
				rsaSignVerify = true ;
			}
		}
		String channel = HttpReqContextLocal.getChannel();
		String publicKey = systemGroup.get(channel);
		if (!isInternalValid) {
			try {
				TreeMap<String, Object> objectObjectTreeMap = new TreeMap<>();
				objectObjectTreeMap.put("timeStamp", URLEncoder.encode(request.getTimeStamp()));
				objectObjectTreeMap.put("signType",URLEncoder.encode(request.getSignType()));
				objectObjectTreeMap.put("secretKey",URLEncoder.encode(request.getSecretKey()));
				objectObjectTreeMap.put("requestId",URLEncoder.encode(request.getRequestId()));
				objectObjectTreeMap.put("uid",URLEncoder.encode(request.getUid()));
				//针对sign单独decode
				String sign = request.getSign().replaceAll(" ","+");
				objectObjectTreeMap.put("sign", sign);
				logger.info("验签的参数为：{}", JSON.toJSON(objectObjectTreeMap));
				rsaSignVerify = RsaUtil.rsaSignVerify(publicKey, objectObjectTreeMap, "SHA256WithRSA");
			} catch (Exception e) {
				logger.error(StrUtil.format("{} 渠道 uid:{} 验签异常", channel,request.getUid()),e);
			}
		}
		JSONObject channelParam = configsUtil.getChannelParam(channel);
		if (!rsaSignVerify) {
			String redirectIllegelityPage = channelParam.getString("redirect_illegelityPage");
			String token = JWTUtil.createToken(ImmutableMap.of(
					RegisteredPayload.ISSUED_AT,DateUtil.date(),//签发时间
					RegisteredPayload.EXPIRES_AT,DateUtils.addDays(DateUtil.date(), 7),//过期时间
					RegisteredPayload.NOT_BEFORE,DateUtil.date(),//生效时间
					"cid", request.getUid()), "shuoheapi".getBytes());
			UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(redirectIllegelityPage)
			     .queryParam("p_u", "").queryParam("r_c",channel).queryParam("channel",channel).queryParam("p_s", "").queryParam("p_t", token)
			     .queryParam("cid", request.getUid()).queryParam("productCd", channelParam.getString("lendProduct"))
			     .queryParam("sig_veri", "N")//验签失败
			     ;
			String url  = builder.toUriString() ;
			String errorMsg = StrUtil.format("警告 {} 渠道 uid:{} 验签失败  重定向地址:{}", channel,request.getUid(),url);
			                   logger.error(errorMsg);
			HttpHeaders responseHeaders = HttpReqContextLocal.get().getResponseHeaders();
			            responseHeaders.add(HttpHeaders.LOCATION, url);
			HttpReqContextLocal.get().refreshResponseHttpHeaders(responseHeaders);
			ElemeLoginResponse res = new ElemeLoginResponse();
			                   res.setUrl(url);
			throw new TerminationException(res);
		}
		String uid = null , timeStamp = null;
		try {
			String secretKey = RsaUtil.decrypt(request.getSecretKey(), systemPrivateKey);
			uid = AesUtil.decrypt(request.getUid(), secretKey);
			timeStamp = AesUtil.decrypt(request.getTimeStamp(), secretKey);
		} catch (Exception e) {
			logger.warn(StrUtil.format("解密异常 {} 渠道 uid:{} timeStamp:{}", channel,request.getUid(),request.getTimeStamp()) , e);
		}
		request.setUid(StringUtils.defaultString(uid, request.getUid()));
		request.setTimeStamp(StringUtils.defaultString(timeStamp, request.getTimeStamp()));
	}

	@Override
	public ElemeLoginResponse handle(ElemeLoginRequest request) throws ServiceException {
		String channel = HttpReqContextLocal.getChannel();
		String token = JWTUtil.createToken(ImmutableMap.of(
				RegisteredPayload.ISSUED_AT,DateUtil.date(),//签发时间
				RegisteredPayload.EXPIRES_AT,DateUtils.addDays(DateUtil.date(), 7),//过期时间
				RegisteredPayload.NOT_BEFORE,DateUtil.date(),//生效时间
				"cid", request.getUid()), "shuoheapi".getBytes());
		JSONObject channelParam = configsUtil.getChannelParam(channel);
		String redirectPageHome = channelParam.getString("redirect_PageHome");
		UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(redirectPageHome);
		UserInfo userinfo = userInfoWrapMapper.queryByCuidAndChannel(request.getUid(),channel);
		builder
	     .queryParam("p_u", "").queryParam("r_c",channel).queryParam("channel",channel).queryParam("p_s", "").queryParam("p_t", token)
	     .queryParam("cid", request.getUid()).queryParam("productCd", channelParam.getString("lendProduct"))
	     .queryParam("sig_veri", "Y")//验签成功
	     ;
		if (userinfo != null) {
			builder.replaceQueryParam("p_u", userinfo.getUid());
			LoginByUidReq loginByUidReq = new LoginByUidReq();
			              loginByUidReq.setLoginType(StrUtil.format("{}_AUTH", channel));
			UserVo uservo = userFeignClient.registAndLoginByMobile(userinfo.getMobile(), loginByUidReq);
			if (uservo != null) 
			     builder.replaceQueryParam("p_s", uservo.getSessionId()) ;
		}
		String url  = builder.toUriString() ;
		HttpHeaders responseHeaders = HttpReqContextLocal.get().getResponseHeaders();
        responseHeaders.add(HttpHeaders.LOCATION, url);
		HttpReqContextLocal.get().refreshResponseHttpHeaders(responseHeaders);
		ElemeLoginResponse res = new ElemeLoginResponse();
		                   res.setUrl(url);
		throw new TerminationException(res);
	}

	@Override
	public Object convertToDo(Request request) {
		return null;
	}

	@Override
	public Response convertToDto(Object value) {
		return null;
	}

}
