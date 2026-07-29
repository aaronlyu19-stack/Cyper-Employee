package cn.caijiajia.lendengine.lendcommonservice.service.dingnotice;

import cn.caijiajia.lendengine.common.bo.dingnotice.DingNoticeBaseBo;
import cn.caijiajia.lendengine.common.bo.dingnotice.FundScheduleDingNoticeConfBo;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiRobotSendRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundconfig.service.dingnotice
 * @BelongsProject: fundconfig
 * @Description：钉钉通知处理基类
 * @date 2023-10-27 16:39
 * @Version 1.0
 */
@Service
@Slf4j
public abstract class AbstractDingNoticeBaseService<T extends DingNoticeBaseBo> {

    @Autowired
    private LcConfigs configs;

    /**
     * markdown格式的钉钉通知
     *
     * @param dingNoticeInfoBo
     */
    public void markDownDingNotice(T dingNoticeInfoBo) {
        try {
            FundScheduleDingNoticeConfBo fundScheduleDingNoticeConfBo = configs.getFundScheduleDingNoticeConfBo();
            dingNoticeInfoBo.setFundScheduleDingNoticeConfBo(fundScheduleDingNoticeConfBo);

            //安全设置加签
            Long timestamp = System.currentTimeMillis();
            String sign = noticeSign(fundScheduleDingNoticeConfBo, timestamp);

            // 组装钉钉通知模板
            OapiRobotSendRequest.Markdown markDownTemplate = buildMarkDownTemplate(dingNoticeInfoBo);

            //构建消息发送Client
            DingTalkClient client = new DefaultDingTalkClient(
                    fundScheduleDingNoticeConfBo.getDingHooksUrl() + "&timestamp=" + timestamp + "&sign=" + sign);

            // 发送钉钉通知
            executeNotice(markDownTemplate, client);

        } catch (Exception e) {
            log.info("发送钉钉通知处理异常{}", e);
        }
    }

    /**
     * 发送钉钉通知
     *
     * @param markDownTemplate
     * @param client
     * @throws com.taobao.api.ApiException
     */
    private void executeNotice(OapiRobotSendRequest.Markdown markDownTemplate, DingTalkClient client) throws com.taobao.api.ApiException {
        OapiRobotSendRequest request = new OapiRobotSendRequest();
        request.setMsgtype("markdown");
        request.setMarkdown(markDownTemplate);
        client.execute(request);
    }

    /**
     * 通知加签
     *
     * @param fundScheduleDingNoticeConfBo
     * @param timestamp
     * @return
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws UnsupportedEncodingException
     */
    private String noticeSign(FundScheduleDingNoticeConfBo fundScheduleDingNoticeConfBo, Long timestamp) throws NoSuchAlgorithmException, InvalidKeyException, UnsupportedEncodingException {
        String secret = fundScheduleDingNoticeConfBo.getDingToken();
        String stringToSign = timestamp + "\n" + secret;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256"));
        byte[] signData = mac.doFinal(stringToSign.getBytes("UTF-8"));
        return URLEncoder.encode(new String(Base64.encodeBase64(signData)), "UTF-8");
    }

    /**
     * 组装钉钉通知模板
     *
     * @param dingNoticeInfoBo
     * @return
     */
    public abstract OapiRobotSendRequest.Markdown buildMarkDownTemplate(T dingNoticeInfoBo);

}
