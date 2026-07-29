package cn.caijiajia.channelcore.service.common.contract;

import cn.caijiajia.channelcore.entity.webvo.defaults.SignUrlResponse;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

public interface ISignService {

    /**
     * 获取用户签章协议列表
     * @param channel
     * @param inOrderNo
     * @return
     */
    List<SignUrlResponse.SignVo> getSignInfos(String channel, String inOrderNo);


    /**
     * 在线pdf 预览
     * @param response
     * @param bucketName
     * @param filePath
     * @throws Exception
     */
    void getSignForPdf(HttpServletResponse response, String bucketName, String filePath);

    /**
     * 在线pdf 预览
     *
     * @param response 输出流
     * @param channel  渠道
     * @param token    令牌
     * @throws Exception 异常
     */
    void getSignForPdfWithAuth(HttpServletResponse response, String channel, String token);


    /**
     * 协议下载
     */
    String contractDownLoad(String channel,String uid,String contractNo,String sceneCode,String orderNo);


    /**
     * 用户签章协议列表by场景
     */
    Map<String,List<SignUrlResponse.SignVo>> getSceneSigns(String channel, String inOrderNo);
}
