package cn.caijiajia.fundcore.service.standard.infoupload.build;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.annotation.SupportFileCollect;
import cn.caijiajia.fundcore.bo.common.FileTransferRecordBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.service.fundcore.common.FileTransferRecordService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.imagedata.common.bo.ImageInfoBO;
import cn.caijiajia.imagedata.common.resp.BusinessLicenseOcrInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.CommonConstant.TRANSFER_FILE_TYPE_LICENSE_IMAGE;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.UPLOAD_INFO_LICENSE_IMAGE_KEY;

/**
 * @author wuhw
 */
@Slf4j
@Service
@SupportFileCollect(support = DecisionInputConstant.LICENSE_IMAGE_NEED_FOR_UPLOAD)
public class LicenseImageSubTransferReqBuilder extends AbstractSubFileTransferReqBuilder {
    @Autowired
    private FileTransferRecordService fileTransferRecordService;

    /**
     * 从策略输出中取出要生成文件的配置信息，并调用上下文信息对文件名进行替换
     *
     * @param lendTransBo
     * @param facts
     * @return
     */
    @Override
    protected List<SubFileTransferReq> buildSubFileTransferReqInternal(LendTransBo lendTransBo, Map<String, Object> facts) {

        String fileConfigKey = getFileConfigKey(facts);
        // 获取需要上传影像的配置信息
        if (MapUtils.getObject(facts, fileConfigKey) == null) {
            return null;
        }
        Object uploadInfo = MapUtils.getObject(facts, fileConfigKey);
        List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigs = JSONArray.parseArray(JSON.toJSONString(uploadInfo), SparklingStrategyOutBo.FileGenerateConfig.class);
        List<SparklingStrategyOutBo.FileNameConfig> fileNameConfigs = fileGenerateConfigs.stream().filter(fileGenerateConfig -> fileGenerateConfig.getFileType().equals(UPLOAD_INFO_LICENSE_IMAGE_KEY))
                .findFirst()
                .map(fileGenerateConfig -> fileGenerateConfig.getFileNameConfigs())
                .orElse(null);
        if (!CollectionUtils.isNotEmpty(fileNameConfigs)) {
            return null;
        }
        List<SubFileTransferReq> list = new ArrayList<>();
        JSONObject dataJson = lendTransBo.getDataJson();
        BusinessLicenseOcrInfoResp ocrInfoResp = JSONObject.parseObject(dataJson.getJSONObject("licenseImageResp").toJSONString(), BusinessLicenseOcrInfoResp.class);
        ImageInfoBO licenseImageResp = ocrInfoResp.getLicenseImageInfoBO();
        if (licenseImageResp == null) {
            //如果没营业执照信息直接返回
            return null;
        }
        String licenseImagePath = String.join("/",licenseImageResp.getPath(),licenseImageResp.getFileName());
        fileNameConfigs.stream().forEach(fileNameConfig -> {
            if (StringUtils.isNotBlank(fileNameConfig.getFileNameKey())) {
                list.add(subFileTransferReq(licenseImageResp.getBucketName(), licenseImagePath, resolveValue(fileNameConfig.getFileNameValue()), fileNameConfig.getFileNameKey()));
                // 修改营业执照文文件
                try {
                    fileTransferRecordService.updateFileTransferRecord(FileTransferRecordBo.builder()
                            .bizSerial(lendTransBo.getBizSerial())
                            .stageOrderNo(lendTransBo.getStageOrderNo())
                            .fileType(TRANSFER_FILE_TYPE_LICENSE_IMAGE)
                            .filePath(licenseImagePath)
                            .build());
                } catch (Exception e) {
                    log.warn("update license image file transfer record error.", e);
                }
            }
        });
        return list;
    }
}
