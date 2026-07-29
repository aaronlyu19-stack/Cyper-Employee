package cn.caijiajia.channelcore.difference.vivo.service;

import cn.caijiajia.channelcore.integration.http.feign.esign.EsignFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.micrometer.core.instrument.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class SignService {

    @Autowired
    private EsignFeignClient esignFeignClient;
    @Resource
    private Configs configs;
    @Autowired
    private OssService ossService;


    /**
     * 获取用户签章协议列表
     * @param uid
     * @param inOrderNo
     * @return
     */
    public List<SnapshotResponse> getSigns(String uid,String inOrderNo){
        String channel= HttpReqContextLocal.getChannel();
        JSONObject channelParams=configs.getChannelParams().get(channel);
        List<String> sceneCodes= JSONArray.parseArray(channelParams.getJSONArray("sceneCodes").toJSONString(),String.class);
        List<SnapshotResponse> result=new ArrayList<>();
        for(String sceneCode:sceneCodes) {
            String serial = null;
            // 获取签章协议
            List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", serial, null,uid,
                    sceneCode, "api", channel);
            log.info("uploadLendFile getSnapshotsByScene...inOrderNo={},uid={},snapshotResponseList={}", inOrderNo, uid, JSONObject.toJSONString(snapshotResponseList));
            if (CollectionUtils.isNotEmpty(snapshotResponseList)) {
                for (SnapshotResponse snapshotResponse : snapshotResponseList) {
                    Map paramsMap = JSONObject.parseObject(snapshotResponse.getParams(), Map.class);
                    if (StringUtils.isNotEmpty(snapshotResponse.getBizSerial())
                            && !inOrderNo.equals(snapshotResponse.getBizSerial())
                            && null != paramsMap.get("contractNoNew")
                            && !inOrderNo.equals(paramsMap.get("contractNoNew"))) {
                        log.info("非本订单协议，忽略... bizSerial={},inOrderNo={},contractNoNew={}", snapshotResponse.getBizSerial(), inOrderNo, paramsMap.get("contractNoNew"));
                        continue;
                    }
                    result.add(snapshotResponse);
                }
            }
        }
        return result;

    }

    /**
     * 在线pdf 预览
     * @param response
     * @param bucketName
     * @param filePath
     * @throws Exception
     */
    public void getSignForPdf(HttpServletResponse response,String bucketName,String filePath) throws Exception{
        response.setContentType("application/pdf");
        InputStream inputStream=null;
        OutputStream outputStream =null;
        try {
            inputStream = ossService.downloadFile(bucketName,filePath);
            outputStream = response.getOutputStream();
            byte[] b = new byte[1024];
            while ((inputStream.read(b))!=-1) {
                outputStream.write(b);
            }
            outputStream.flush();
            inputStream.close();
            outputStream.close();
            log.info("获取签章协议pdf内容成功...bucketName={},filePath={}",bucketName,filePath);
        } catch (IOException e) {
            log.error("获取签章协议pdf内容异常...bucketName={},filePath={}",bucketName,filePath,e);
            throw new RuntimeException("获取签章协议pdf内容异常",e);
        }finally {
            try {
                if(null!=inputStream){
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error("关闭inputStream异常",e);
            }

            try {
                if(null!=outputStream){
                    outputStream.close();
                }
            } catch (IOException e) {
                log.error("关闭outputStream异常",e);
            }
        }

    }


    // 获取文件信息（文件oss路径、文件名等）
    public List<SnapshotResponse> getSnapshotsByScene(String source, String serial, String templateCode,
                                                      String uid, String sceneCode, String fromApp, String channel){
        return esignFeignClient.snapshotsByScene(source,serial,
                templateCode,uid,sceneCode,fromApp,channel);
    }

}
