package cn.caijiajia.channelcore.service.img;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.enums.OcrSupplierEnum;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.CreditCoreDelegator;
import cn.caijiajia.channelcore.integration.http.feign.creditcore.IdCardOcrResp;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import cn.caijiajia.imagedata.common.resp.QueryImageInfoResp;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;

/**
 * <pre>
 * 进件影像件相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/9/14
 */
@Slf4j
@Service
public class ApplyImageService {

    private static final String UN_KNOW_ADDRESS = "未知";

    @Autowired
    private CreditCoreDelegator creditCoreDelegator;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private FileService fileService;
    @Resource
    private IFileTransferService fileTransferService;
    @Autowired
    private ImageDataService imageDataService;

    @Autowired
    private ApplyCenterDelegator applyCenterDelegator;

    /**
     * 通过身份证ocr获取地址
     *
     * @param uid
     * @param applyNo
     * @param channel
     * @param identificationAddress
     * @return
     */
    public String ocrIdentificationAddress(String uid, String applyNo, String channel, String identificationAddress) {
        if (StringUtils.isBlank(identificationAddress) || identificationAddress.contains(UN_KNOW_ADDRESS)) {
            log.info("uid {} identificationAddress illegal start ocr", uid);
            List<UserApplyFile> userApplyFiles = fileTransferService.findBySerialAndChannel(applyNo, channel);
            if (CollectionUtils.isNotEmpty(userApplyFiles)) {
                UserApplyFile idFrontFile = userApplyFiles.stream()
                        .filter(userApplyFile -> FileTypeEnum.idCardFront.name().equals(userApplyFile.getType()))
                        .filter(userApplyFile -> userApplyFile.getUpdatedAt() != null)
                        .max(Comparator.comparing(UserApplyFile::getUpdatedAt))
                        .orElse(null);
                if (idFrontFile != null) {
                    ImageInfoReq imgInfo = JSONObject.parseObject(idFrontFile.getExtInfo(), ImageInfoReq.class);
                    try (InputStream is = fileService.downOssFile(imgInfo)) {
                        String positive = Base64Utils.inputStream2Base64(is);
                        final String address = this.getOcrIdentificationAddress(uid, applyNo, channel, positive);
                        log.info("uid {} identificationAddress illegal get ocr address is {}", uid, address);
                        if (StringUtils.isNotBlank(address)) {
                            return address;
                        }
                    } catch (Exception e) {
                        log.error("下载文件上传到oss失败..imageAddress:" + idFrontFile.getAddress(), e);
                    }
                }
            }
        }
        return identificationAddress;
    }

    /**
     * 存量历史数据身份证地址修复
     *
     * @param uid
     * @param channel
     * @param applyNo
     */
    public void fixIdentificationAddress(String uid, String channel, String applyNo) {
        final List<QueryImageInfoResp> queryImageInfoResps = imageDataService.queryIdCardImageInfo(uid);
        if (CollectionUtils.isEmpty(queryImageInfoResps)) {
            log.warn("uid {} fixIdentificationAddress ignore by queryIdCardImageInfo null", uid);
            return;
        }
        final QueryImageInfoResp imageInfoResp = queryImageInfoResps.stream()
                .filter(queryImageInfoResp -> "IDCARD_FRONT".equals(queryImageInfoResp.getImgType()))
                .findFirst().orElse(null);
        if (imageInfoResp == null) {
            log.warn("uid {} fixIdentificationAddress ignore by id_card_front null", uid);
            return;
        }
        final String address = this.getOcrIdentificationAddress(uid, applyNo, channel, imageInfoResp.getImgBase64());
        log.info("identificationAddress fix get ocr address is {}", address);
        if (StringUtils.isBlank(address)) {
            log.info("uid {} fixIdentificationAddress ignore by address null", uid);
            return;
        }

        // 构建用户申请信息保存请求
        UserApplyInfoSaveReq userApplyInfoSaveReq = UserApplyInfoSaveReq.builder()
                .uid(uid)
                .identAddress(address)
                .build();
        applyCenterDelegator.saveUserApplyInfo(userApplyInfoSaveReq, channel);
    }

    /**
     * 调资信身份证ocr
     *
     * @param uid
     * @param applyNo
     * @param channel
     * @param positive
     * @return
     */
    private String getOcrIdentificationAddress(String uid, String applyNo, String channel, String positive) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(channel, applyNo, CommonGraySwitch.CREDIT_CONFIG);
        CreditConfig creditConfig = channelConfig.getCreditConfig();
        final String supplier = creditConfig.getSupplier();
        final String creditCoreTokenId = creditConfig.getCreditCoreTokenId();
        final IdCardOcrResp idCardOcrResp = creditCoreDelegator.idCardFrontOcr(uid, creditCoreTokenId, OcrSupplierEnum.valueFrom(supplier).name(), positive);
        return idCardOcrResp.getAddress();
    }
}
