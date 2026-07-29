package cn.caijiajia.fundcore.service.pipeline.v2.file.builder;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.PropertyPlaceholderHelper;
import org.springframework.util.SystemPropertyUtils;

import java.util.List;
import java.util.Optional;
import java.util.Properties;

/**
 * 抽象文件网关传输子类
 *
 * @Author wangjingyuan
 * @Date 2020/5/19 5:15 下午
 * @Version 1.0
 **/
@Slf4j
public abstract class AbstractFileGwSubTransferReqBuilder implements IFileGwSubTransferReqBuilder {

    private static final PropertyPlaceholderHelper helper = new PropertyPlaceholderHelper(SystemPropertyUtils.PLACEHOLDER_PREFIX,
            SystemPropertyUtils.PLACEHOLDER_SUFFIX);

    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private CreditInfoService creditInfoService;

    private static final ThreadLocal<Properties> LOCAL_PROPERTIES = ThreadLocal.withInitial(() -> new Properties());

    /**
     * 传输子类
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public List<SubFileTransferReq> buildSubFileTransferReq(LendTransBo lendTransBo) {
        try {
            log.info("buildSubFileTransferReq.lendTransBo = {}",JSONObject.toJSONString(lendTransBo));
            getProperties(lendTransBo);

            BizSupportEnum bizSupport = lendTransBo.getBizSupport();
            //提供spi接口来支持文件集体上传服务 并且保存路口
            JSONObject jsonObject = obtainDataFlowService.obtainDate(lendTransBo.getBank() + "/" + bizSupport.name(),
                    ObtainTypeEnum.COLLECTION_FILE_UPLOAD, lendTransBo);
            log.info("上传内容：{}", jsonObject == null ? null : jsonObject.toJSONString());
            if(lendTransBo.isFixEsignFlag() && jsonObject == null){
                jsonObject =new JSONObject();
            }
            return buildSubFileTransferReqInternal(lendTransBo, jsonObject);
        } finally {
            LOCAL_PROPERTIES.remove();
        }
    }

    /**
     * 解析字符串
     *
     * @param rawString
     * @return
     */
    protected String resolveValue(String rawString) {
        return helper.replacePlaceholders(rawString, LOCAL_PROPERTIES.get());
    }

    /**
     * 补充对应解析值
     *
     * @param lendTransBo
     * @return
     */
    protected Properties getProperties(LendTransBo lendTransBo) {
        Properties properties = LOCAL_PROPERTIES.get();
        String creditApplyNo = Optional.ofNullable(lendTransBo).map(LendTransBo::getCreditApplyNo)
                .orElseGet(() -> {
                    CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                    return creditInfo != null ? creditInfo.getCreditNo() : null;
                });
        if (!Strings.isNullOrEmpty(creditApplyNo)) {
            properties.setProperty("creditApplyNo", creditApplyNo);
        }
        Optional<String> lendApplyNo = Optional.ofNullable(lendTransBo).map(LendTransBo::getLendApplyNo);
        if (lendApplyNo.isPresent()) {
            log.info("Properties::lendApplyNo = {}", lendApplyNo.get());
            properties.setProperty("lendApplyNo", lendApplyNo.get());
        }
        Optional<String> idNo = Optional.ofNullable(lendTransBo.getLendForm()).map(LendForm::getIdNo);
        if (idNo.isPresent()) {
            properties.setProperty("idNo", idNo.get());
        }
        String stageOrderNo = Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getStageOrder)
                .orElse(null);
        if (!Strings.isNullOrEmpty(stageOrderNo)) {
            properties.setProperty("stageOrderNo", stageOrderNo);
            log.info("Properties::stageOrderNo = {}", stageOrderNo);
        }
        return properties;
    }

    /**
     * 封装内容
     *
     * @param imageBucket
     * @param fileId
     * @param detFileName
     * @return
     */
    protected SubFileTransferReq subFileTransferReq(String imageBucket, String fileId, String detFileName, String srcFileExt) {
        log.info("subFileTransferReq.detFileName:{}", detFileName);
        return SubFileTransferReq.builder()
                .s3Bucket(imageBucket)
                .srcFileId(fileId)
                .dstFileName(detFileName)
                .srcFileExt(srcFileExt)
                .build();
    }

    /**
     * 处理传输子类
     *
     * @param lendTransBo
     * @param jsonObject
     * @return
     */
    protected abstract List<SubFileTransferReq> buildSubFileTransferReqInternal(LendTransBo lendTransBo, JSONObject jsonObject);
}
