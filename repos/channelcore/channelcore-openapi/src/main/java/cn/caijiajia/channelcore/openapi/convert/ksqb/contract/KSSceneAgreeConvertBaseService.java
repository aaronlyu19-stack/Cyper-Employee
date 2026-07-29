package cn.caijiajia.channelcore.openapi.convert.ksqb.contract;

import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeRequest;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.framework.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

/**
 * 快手协议列表转换服务
 *
 * @author liuchenglong
 * @date 2025-05-15 21:36
 */
@Slf4j
@Service
public class KSSceneAgreeConvertBaseService {

    /**
     * 贷后协议查询场景
     */
    private static final List<String> POST_LOAN_SCENES = Lists.newArrayList(
            SceneCodeEnum.APPLY_STEP.name(),
            SceneCodeEnum.BINDCARD_STEP.name(),
            SceneCodeEnum.LOAN_STEP.name()
    );

    /**
     * 重新格式化贷后协议url
     *
     * @param channel 渠道
     * @param request 请求
     * @param resp    贷后协议查询响应
     * @return 重新格式化后的贷后协议查询响应
     */
    public Object reFormatUrlFromLoanSignContractResp(String channel, Request request, Object resp) {
        try {
            SceneAgreeRequest sceneAgreeRequest = (SceneAgreeRequest) request;
            if (request == null ||
                    CollectionUtils.isEmpty(sceneAgreeRequest.getScenes())) {
                return resp;
            }
            List<String> scenes = sceneAgreeRequest.getScenes();
            // 判断是否是贷后协议查询场景
            boolean isPostLoanScenes = CollectionUtils.isEqualCollection(scenes, POST_LOAN_SCENES);
            if (!isPostLoanScenes) {
                return resp;
            }
            Object result = JSONPath.eval(resp, "$.data.agreement_list");
            if (result == null) {
                log.warn("$.data.agreement_list is null");
                return resp;
            }
            JSONArray jsonArray = JSON.parseObject(JSON.toJSONString(result), JSONArray.class);
            for (int i = 0; i < jsonArray.size(); i++) {
                Object urlObject = JSONPath.eval(resp, "$.data.agreement_list[" + i + "].agreement_url");
                String url = urlObject == null ? "" : urlObject.toString();
                if (StringUtils.isBlank(url) || !url.startsWith("http")) {
                    continue;
                }
                url = reFormatUrl(url, channel);
                if (StringUtils.isNotBlank(url)) {
                    JSONPath.set(resp, "$.data.agreement_list[" + i + "].agreement_url", url);
                }
            }
            return resp;
        } catch (Exception e) {
            log.warn("SCENE_AGREE_CONVERT_ERROR, channel:{}, resp:{}", channel, JSON.toJSON(resp), e);
            return resp;
        }
    }

    /**
     * 重新格式化url
     *
     * @param url     url地址
     * @param channel 渠道
     * @return 重新格式化后的url
     * @throws URISyntaxException url格式错误
     */
    private String reFormatUrl(String url, String channel) throws URISyntaxException {
        if (StringUtils.isBlank(url)) {
            throw new CjjClientException(500, "url is blank");
        }

        // 解析URL
        URI uri = new URI(url);
        if (StringUtils.isBlank(uri.getScheme()) || StringUtils.isBlank(uri.getHost())) {
            throw new CjjClientException(500, "url is invalid");
        }
        // 提取域名（包括协议）
        String domainWithProtocol = uri.getScheme() + "://" + uri.getHost();
        // 提取 p_t 参数值
        String query = uri.getQuery();
        String ptValue = null;
        if (query == null) {
            throw new CjjClientException(500, "query is null");
        }
        for (String param : query.split("&")) {
            if (param.startsWith("p_t=")) {
                ptValue = param.substring("p_t=".length());
                break;
            }
        }
        if (StringUtils.isBlank(ptValue)) {
            throw new CjjClientException(500, "ptValue is blank");
        }
        return String.format("%s/%s?p_t=%s",
                domainWithProtocol,
                "channelcore/contract/postLoan/content/" + channel,
                ptValue);
    }
}
