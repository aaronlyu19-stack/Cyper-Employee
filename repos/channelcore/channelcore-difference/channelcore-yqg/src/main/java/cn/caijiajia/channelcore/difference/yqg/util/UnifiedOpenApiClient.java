package cn.caijiajia.channelcore.difference.yqg.util;

import cn.caijiajia.channelcore.difference.yqg.constants.YqgConstants;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.util.Optional;

/**
 * 统一OpenApi请求Client，使用OkHttpClient 处理请求
 * <p>
 * 需要联系平台获取appId ，各个环境openApiHost，已经生成自己的密钥对，其中将私钥作为UnifiedOpenApiClient 的参数
 *
 * @author wangtaotao
 */
@Slf4j
public class UnifiedOpenApiClient {

    private final String privateKey;

    private final String appId;

    private final String openApiHost;

    private final OkHttpClient httpClient;

    public UnifiedOpenApiClient(String appId, String openApiHost, String privateKey) {
        this.appId = appId;
        this.openApiHost = openApiHost;
        this.privateKey = privateKey;
        this.httpClient = new OkHttpClient().newBuilder().build();
    }

    /**
     * 远程调用
     *
     * @param jsonData
     * @param path
     * @return
     */
    public String remoteCall(String jsonData, String path) {
        log.info("remoteCall request is {}", jsonData);
        Request request = buildRequest(jsonData, path);
        try (Response response = httpClient.newBuilder().build().newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body() != null ? response.body().string() : null;
                log.info("remoteCall responseBody is {}", responseBody);
                return responseBody;
            }
            log.warn("remoteCall failed, httpCode {} and response {}" , response.code(),  response.body() != null ? response.body().string() : null);
            throw new RuntimeException("call failed, httpCode:" + response.code());
        } catch (IOException e) {
            throw new RuntimeException("call error", e);
        }
    }

    /**
     * 远程下载图片
     *
     * @param jsonData
     * @param path
     * @return
     */
    public String remoteDownloadPic(String jsonData, String path) {
        log.info("remoteDownloadPic request is {}", jsonData);
        Request request = buildRequest(jsonData, path);
        try (Response response = httpClient.newBuilder().build().newCall(request).execute()) {
            final String contentType = response.header("Content-Type");
            if (response.isSuccessful()
                    && org.springframework.http.MediaType.IMAGE_PNG_VALUE.equals(contentType)) {
                return Base64Utils.inputStream2Base64(response.body() != null ? response.body().byteStream() : null);
            }
            log.warn("remoteDownloadPic failed, httpCode {} and response {}" , response.code(), response.body() != null ? response.body().string() : null);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } catch (Exception e) {
            throw new ServiceException("call error", e);
        }
    }

    private Request buildRequest(String jsonData, String path) {
        String signature = UnifiedRsaUtils.signWithPriKey(jsonData, this.privateKey);
        return new Request.Builder()
                .url(this.openApiHost + path)
                .post(RequestBody.create(MediaType.parse("application/json"), jsonData))
                .addHeader(YqgConstants.B_APP_ID, appId)
                .addHeader(YqgConstants.B_SIGNATURE, signature)
                .addHeader(YqgConstants.B_SIGNATURE, String.valueOf(System.currentTimeMillis()))
                .build();
    }

}
