package cn.caijiajia.channelcoreapi.service.contract;

import cn.caijiajia.channelcoreapi.config.ContractConfig;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.contract.ContractPageScene;
import cn.caijiajia.channelcoreapi.constants.contract.PostLoanContractViewType;
import cn.caijiajia.channelcoreapi.service.JwtTokenService;
import com.google.common.collect.Maps;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.net.URLCodec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * 协议地址处理类
 *
 * @author 黄士民
 * @date 2025/2/28 16:21
 */
@Slf4j
@Setter
@Service("apiContractUrlService")
public class ContractUrlService {

    @Value("${pre.loan.contract.url}")
    private String preLoanContractPageUrl;
    @Value("${post.loan.contract.url}")
    private String postLoanContractPageUrl;
    @Value("${post.loan.contract.pdf.url:/channelcore/contract/postLoan/pdf/content/%s}")
    private String postLoanContractPdfUrl;
    @Value("${post.loan.contract.pic.url:/channelcore/contract/postLoan/pic/content/%s}")
    private String postLoanContractPicUrl;
    @Value("${contract.url.prefix}")
    private String contractUrlPrefix;
    @Value("${contract.page.url}")
    private String contractPageUrl;
    @Autowired
    private JwtTokenService jwtTokenService;

    /**
     * 构建协议页面url
     * 返回样例：/channelcore/contract/DXM/page?p_t=token
     *
     * @param channel      渠道
     * @param uid          用户id
     * @param orderNo      订单号
     * @param businessType 业务类型
     * @param contractPage 协议页面
     * @return String
     */
    public String buildContractPageUrl(String channel, String uid, String orderNo, ApiBusinessTypeEnum businessType, ContractPageScene contractPage) {
        Map<String, Object> bizData = Maps.newHashMap();
        bizData.put("channel", channel);
        bizData.put("uid", uid);
        bizData.put("orderNo", orderNo);
        bizData.put("businessType", businessType);
        bizData.put("contractScene", contractPage);
        return this.buildUrl(channel, bizData, contractPageUrl);
    }

    /**
     * 构建贷前协议预览url
     * 返回样例：/channelcore/contract/postLoan/content/DXM?p_t=token
     *
     * @param channel        渠道
     * @param uid            用户id
     * @param contractCodeId 协议模版id
     * @return String
     */
    public String buildContractPreviewUrl(String channel, String uid, String contractCodeId) {
        Map<String, Object> bizData = Maps.newHashMap();
        bizData.put("uid", uid);
        bizData.put("contractCodeId", contractCodeId);
        // 生成链接
        return this.buildUrl(channel, bizData, preLoanContractPageUrl);
    }


    /**
     * 构建贷后协议url
     * 返回样例：/channelcore/contract/postLoan/content/DXM?p_t=token
     *
     * @param channel    渠道
     * @param bucketName 文件oss桶名
     * @param filePath   文件路径
     * @param uid        用户id
     * @param contractConfig 协议配置
     * @return String
     */
    public String buildPostLoanUrl(String channel, String bucketName, String filePath, String uid, ContractConfig contractConfig) {
        // 生成token
        Map<String, Object> bizData = Maps.newHashMap();
        bizData.put("uid", uid);
        bizData.put("bucketName", bucketName);
        bizData.put("filePath", filePath);
        // 根据配置读取贷后签章协议展示类型
        final PostLoanContractViewType postLoanContractViewType = contractConfig.getPostLoanContractViewType();
        String url;
        if (PostLoanContractViewType.PDF.equals(postLoanContractViewType)) {
            url = postLoanContractPdfUrl;
        } else if (PostLoanContractViewType.PIC.equals(postLoanContractViewType)) {
            url = postLoanContractPicUrl;
        } else {
            url = postLoanContractPageUrl;
        }
        // 生成链接
        return this.buildUrl(channel, bizData, url);
    }

    /**
     * 加密 + 生成URL
     * url 拼接加密token
     *
     * @param channel   渠道
     * @param paramData 业务数据
     * @param url       url
     * @return String
     */
    @SneakyThrows
    private String buildUrl(String channel, Map<String, Object> paramData, String url) {
        String token = jwtTokenService.generateToken(channel, paramData);
        URLCodec codec = new URLCodec();
        return contractUrlPrefix + UriComponentsBuilder.fromPath(String.format(url, channel))
                .queryParam("p_t", codec.encode(token))
                .toUriString();
    }

}
