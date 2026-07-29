package cn.caijiajia.channelcore.service.common;

import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.integration.http.feign.egressgateway.EgressgatewayFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ParamUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtilsFactoryImpl;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author xun.wang
 * @description CommonService
 * @date 2020/7/21 10:24 上午
 */
@Service
@Slf4j
public class CommonService {
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private EgressgatewayFeignClient egressgatewayFeignClient;
    @Autowired
    private CryptServiceUtilsFactoryImpl cryptServiceUtilsFactoryImpl;
    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    public <T> T egressPost(String channel, String functionCode,Request body ,Class<T> cls){
    	T t = egressPost(channel,functionCode,body, Maps.newHashMap(),cls) ;
    	if (t != null) return t ;
    	else{
    		if (cls != null) {
        		try {
    				t = cls.newInstance() ;
    				return t ;
    			} catch (Exception e) {
    				log.warn("instance err!", e);
    			} ;
        	}
    	};
        return t;
    }

    public <T> T egressPost(String channel, String functionCode,Request body , Map<String,String> headers,Class<T> cls){
    	CryptServiceUtils service = cryptServiceUtilsFactoryImpl.findCryptService(channel);
        //获取渠道配置参数
        JSONObject channelParam=configsUtil.getChannelParam(channel);
        String egressAlias=channelParam.getString("egressAlias");
        String uri=channelParam.getString(functionCode);
        if(StringUtils.isBlank(egressAlias) || StringUtils.isBlank(uri))
        {
            //针对没有配置回调地址的渠道不调用，防止报错
            return null;
        }
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().getArguments().put("HttpException-Request_Path", uri);
        HttpReqContextLocal.get().getArguments().put("HttpException-Request_FunctionCode",functionCode);
        //转换加密对象
        log.info("推送明文报文是：{}", JSON.toJSONString(body));
        Request requestBody = service.notificationEncrypt(channel, body);
        headers = ( null == headers )? Maps.newHashMap():headers ;
        log.info("推送加密报文是：{}", JSON.toJSONString(requestBody));
        String respData=egressgatewayFeignClient.post(egressAlias,uri,headers, requestBody);
        log.info("响应报文是：{}",respData);
        if(StringUtils.isBlank(respData)){
            return null;
        }
        //解密响应报文
        respData=service.notificationDecrypt(channel,respData);
        log.info("解密后报文是：{}",respData);
        if(null!=cls){
            return JSON.parseObject(respData,cls);
        }
        return null;
    }


    /**
     * 以form表单形式提交post请求
     * @param channel
     * @param functionCode
     * @param body
     * @param headers
     * @param cls
     * @param <T>
     * @return
     */
    public <T> T egressPostForm(String channel, String functionCode, Request body, Map<String, String> headers, Class<T> cls) {
        CryptServiceUtils service = cryptServiceUtilsFactoryImpl.findCryptService(channel);
        //获取渠道配置参数
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        String egressAlias = channelParam.getString("egressAlias");
        String uri = channelParam.getString(functionCode);
        if (StringUtils.isBlank(egressAlias) || StringUtils.isBlank(uri)) {
            //针对没有配置回调地址的渠道不调用，防止报错
            return null;
        }
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().getArguments().put("HttpException-Request_Path", uri);
        HttpReqContextLocal.get().getArguments().put("HttpException-Request_FunctionCode", functionCode);
        //转换加密对象
        log.info("推送明文报文是：{}", JSON.toJSONString(body));
        Request requestBody = service.notificationEncrypt(channel, body);
        headers = (null == headers) ? Maps.newHashMap() : headers;
        log.info("推送加密报文是：{}", JSON.toJSONString(requestBody));
        Map<String, String> param = ParamUtil.beanToMapStr(requestBody);
        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        String respData = httpClientServiceTemplate.doPostForm("egressgateway", "/" + egressAlias + uri, param, headers, mediaType);
        log.info("响应报文是：{}", respData);
        if (StringUtils.isBlank(respData)) {
            return null;
        }
        //解密响应报文
        respData = service.notificationDecrypt(channel, respData);
        log.info("解密后报文是：{}", respData);
        if (null != cls) {
            return JSON.parseObject(respData, cls);
        }
        return null;
    }

    /**
     * egress post下载文件
     * @param channel
     * @param functionCode
     * @param headers
     * @param body
     * @return
     */
    public Response egressPostDownload(String channel, String functionCode,Map<String,String> headers,Request body){
        CryptServiceUtils service = cryptServiceUtilsFactoryImpl.findCryptService(channel);
        //获取渠道配置参数
        JSONObject channelParam=configsUtil.getChannelParam(channel);
        String egressAlias=channelParam.getString("egressAlias");
        String uri=channelParam.getString(functionCode);

        if(StringUtils.isBlank(egressAlias)||StringUtils.isBlank(uri)){
            //针对没有配置回调地址的渠道不调用，防止报错
            return null;
        }
        HttpReqContextLocal.get().getArguments().put("HttpException-Request_Path", uri);
        HttpReqContextLocal.get().getArguments().put("HttpException-Request_FunctionCode",functionCode);
        log.info("下载文件推送明文是：{}", JSON.toJSONString(body));
        //转换加密对象
        Request requestBody = service.notificationEncrypt(channel, body);
        if(null==headers){
            headers=Maps.newHashMap();
        }
        log.info("下载文件推送密文是：{}", JSON.toJSONString(requestBody));
        Response respData=egressgatewayFeignClient.postDownloadFile(egressAlias,uri,headers, requestBody);
        log.info("下载文件响应报文是：{}", JSON.toJSONString(respData));
        return respData;
    }

}
