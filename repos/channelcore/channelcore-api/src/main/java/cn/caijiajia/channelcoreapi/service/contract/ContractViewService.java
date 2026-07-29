package cn.caijiajia.channelcoreapi.service.contract;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.contract.*;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.oss.OssDelegator;
import cn.caijiajia.channelcoreapi.service.JwtTokenService;
import cn.caijiajia.channelcoreapi.util.IoUtil;
import com.alibaba.fastjson.JSONObject;
import com.amazonaws.util.IOUtils;
import com.google.common.base.Splitter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import java.util.Base64;

/**
 * 协议展示处理类
 *
 * @author 黄士民
 * @date 2025/2/28 16:21
 */
@Slf4j
@Setter
@Service("apiContractViewService")
public class ContractViewService {

    @Autowired
    private JwtTokenService jwtTokenService;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private OssDelegator ossDelegator;
    @Autowired
    private ContractQueryService contractQueryService;

    /**
     * 协议页面展示
     *
     * @param channel 渠道
     * @param token   加密参数
     * @return 协议业务对象
     */
    public ContractListQueryBO contractPageView(String channel, String token) {
        Map<String, Object> objectMap = jwtTokenService.verifyToken(channel, token);
        ContractListQueryBO contractListQueryBO = JSONObject.parseObject(JSONObject.toJSONString(objectMap), ContractListQueryBO.class);
        List<ContractInfoBO> contractInfoBOList = contractQueryService.queryContractList(contractListQueryBO);
        contractListQueryBO.setContractInfoBOList(contractInfoBOList);
        return contractListQueryBO;
    }

    /**
     * 贷前协议预览
     *
     * @param channel 渠道
     * @param token   token
     * @return ContractViewBO
     */
    public ContractViewBO preLoanContractView(String channel, String token) {
        try {
            // 解密token
            Map<String, Object> objectMap = jwtTokenService.verifyToken(channel, token);
            // 协议模版ID,解析协议模版ID，以，号做分割
            String contractCodeId = objectMap.get("contractCodeId").toString();
            List<Long> templateIdList = Splitter.on(",").splitToList(contractCodeId).stream().map(Long::valueOf).collect(Collectors.toList());
            // 获取解密后的uid
            final String uid = Optional.ofNullable(objectMap.get("uid")).map(Object::toString).orElse(StringUtils.EMPTY);
            // 设置协议预览对象
            PreLoanContractPreviewBO preLoanContractPreviewBO = new PreLoanContractPreviewBO()
                    .setTemplateIdList(templateIdList)
                    .setUid(uid)
                    .setChannel(channel);
            // 调用协议系统，获取合同参数，协议系统默认是已经合并了多协议，正常这边只会返回一条
            ContractPreviewBO contractPreviewBO = delegatorFactory.getContractDelegator().staticContractByIds(preLoanContractPreviewBO);
            // 转换协议参数
            return (ContractViewBO) new ContractViewBO()
                    .setPageTitle(contractPreviewBO.getTemplateRespList().get(0).getName())
                    .setContractText(contractPreviewBO.getContent())
                    .setCode(ResponseEnum.SUCCESS);
        } catch (Exception e) {
            log.error("贷前协议预览 内容异常...channel={}", channel, e);
            return (ContractViewBO) new ContractViewBO().setCode(ResponseEnum.SYS_ERROR);
        }
    }

    /**
     * 贷后签章协议预览
     *
     * @param channel 渠道
     * @param token   加密参数
     */
    public void postLoanSignContractPdfView(String channel, String token, HttpServletResponse response) {
        response.setContentType("application/pdf;charset=UTF-8");
        response.setHeader("Access-Control-Allow-Headers", "*");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE");
        response.setHeader("Access-Control-Expose-Headers", "Accept-Ranges, Content-Encoding, Content-Length, Content-Rang, Content-Disposition");
        response.setHeader("Content-Disposition", "inline");
        try {
            // 解密 token
            Map<String, Object> bizData = jwtTokenService.verifyToken(channel, token);
            String bucketName = bizData.get("bucketName").toString();
            String filePath = bizData.get("filePath").toString();
            log.info("在线 pdf 预览 doing...channel={},bucketName={},filePath={}", channel, bucketName, filePath);
            // 获取 oss 文件流
            try (
                    InputStream inputStream = ossDelegator.downloadFile(bucketName, filePath);
                    OutputStream outputStream = response.getOutputStream()
            ) {
                outputStream.write(IOUtils.toByteArray(inputStream));
                outputStream.flush();
            }
        } catch (Exception e) {
            log.error("获取签章协议 pdf 内容异常...channel={}", channel, e);
        }
    }

    /**
     * 贷后签章协议预览
     *
     * @param channel 渠道
     * @param token   加密参数
     */
    public ContractViewBO postLoanSignContractView(String channel, String token) {
        try {
            // 解密 token
            Map<String, Object> bizData = jwtTokenService.verifyToken(channel, token);
            String bucketName = bizData.get("bucketName").toString();
            String filePath = bizData.get("filePath").toString();
            log.info("在线 pdf 预览 doing...channel={},bucketName={},filePath={}", channel, bucketName, filePath);
            // 获取 oss 文件流
            try (InputStream ossInputStream = ossDelegator.downloadFile(bucketName, filePath)) {
                String contractText = IoUtil.inputStream2Base64(ossInputStream);
                return (ContractViewBO) new ContractViewBO()
                        .setContractText(contractText)
                        .setCode(ResponseEnum.SUCCESS);
            }
        } catch (Exception e) {
            log.error("获取签章协议 pdf 内容异常...channel={}", channel, e);
            return (ContractViewBO) new ContractViewBO().setCode(ResponseEnum.SYS_ERROR);
        }
    }

    /**
     * 贷后签章协议预览
     *
     * @param channel 渠道
     * @param token   加密参数
     */
    public ContractViewBO postLoanSignContractPictView(String channel, String token) {
        try {
            // 解密 token
            Map<String, Object> bizData = jwtTokenService.verifyToken(channel, token);
            String bucketName = bizData.get("bucketName").toString();
            String filePath = bizData.get("filePath").toString();
            log.info("在线 pdf 预览 doing...channel={},bucketName={},filePath={}", channel, bucketName, filePath);
            // 获取 oss 文件流
            try (
                    InputStream ossInputStream = ossDelegator.downloadFile(bucketName, filePath);
                    PDDocument document = PDDocument.load(ossInputStream)
            ) {
                PDFRenderer pdfRenderer = new PDFRenderer(document);
                List<String> base64Images = new ArrayList<>();
                for (int page = 0; page < document.getNumberOfPages(); page++) {
                    BufferedImage bim = pdfRenderer.renderImageWithDPI(page, 300, ImageType.RGB);
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(bim, "png", baos);
                    byte[] imageBytes = baos.toByteArray();
                    String base64Image = Base64.getEncoder().encodeToString(imageBytes);
                    base64Images.add(base64Image);
                }
                return (ContractViewBO) new ContractViewBO()
                        .setBase64Images(base64Images)
                        .setCode(ResponseEnum.SUCCESS);
            }
        } catch (Exception e) {
            log.error("获取签章协议 pdf 内容异常...channel={}", channel, e);
            return (ContractViewBO) new ContractViewBO().setCode(ResponseEnum.SYS_ERROR);
        }
    }

}
