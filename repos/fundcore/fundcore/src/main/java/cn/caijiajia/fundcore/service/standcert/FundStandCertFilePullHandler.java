package cn.caijiajia.fundcore.service.standcert;


import cn.caijiajia.bankgateway.common.req.PullCertFileReq;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.cert.context.CertFilePullContext;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.cert.CertFilePullModeEnum;
import cn.caijiajia.fundcore.service.standcert.pullfile.AbsCertFileProcessor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * 凭证拉取 处理器
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
@Slf4j
@Component
public class FundStandCertFilePullHandler {

    @Autowired
    private List<AbsCertFileProcessor> certFileProcessorList;
    @Autowired
    private CommonConfigs commonConfigs;

    /**
     * 根据请求参数拉取凭证文件
     * 该方法根据银行和业务日期等条件，从预配置中获取相应的证书配置，并委托给具体的凭证文件处理器进行处理
     * 支持 asset 维度配置
     *
     * @param pullCertFileReq 拉取凭证文件的请求对象，包含银行代码、业务日期、资产ID等信息
     */
    public void pullCertFile(PullCertFileReq pullCertFileReq) {

        String bank = pullCertFileReq.getBank();
        String assetId = pullCertFileReq.getAssetId();

        // 根据银行代码获取证书配置映射 如果设置了assetId 则表示需要按照assetId进行配置 否则为资方维度配置
        Map<String, CertConfigBo> stringCertConfigBoMap;
        if (StringUtils.isNotBlank(assetId)) {
            stringCertConfigBoMap = commonConfigs.getFund2CertType2ConfigMap().get(assetId);
        } else {
            stringCertConfigBoMap = commonConfigs.getFund2CertType2ConfigMap().get(bank);
        }

        // 如果该银行没有对应的证书配置，则记录警告日志并返回
        if (stringCertConfigBoMap == null) {
            log.warn("FundStandCertFilePullHandler,bank:{} not support", bank);
            return;
        }
        // 如果请求的业务日期为空，则设置为当前日期的前一天
        if (StringUtils.isBlank(pullCertFileReq.getBizDate())) {
            pullCertFileReq.setBizDate(DateUtils.dateToString(DateUtils.addDay(new Date(), -1), DateStyle.YYYYMMDD));
        }

        // 遍历每个证书类型，根据其配置进行处理
        stringCertConfigBoMap.keySet().forEach(certType -> {
            // 如果指定了凭证类型，只处理匹配的类型
            if (StringUtils.isNotBlank(pullCertFileReq.getCertType()) && !pullCertFileReq.getCertType().equals(certType)) {
                return;
            }
            CertConfigBo certConfigBo = stringCertConfigBoMap.get(certType);
            if (certConfigBo == null) {
                log.warn("FundStandCertFilePullHandler,bank:{},assetId:{},certType:{} no config found", bank, assetId, certType);
                return;
            }
            // 根据证书配置获取对应的凭证文件处理器
            AbsCertFileProcessor certFileProcessor = getCertFileProcessor(certConfigBo);
            // 如果凭证文件处理器为空，则记录警告日志并返回
            if (certFileProcessor == null) {
                log.warn("FundStandCertFilePullHandler,bank:{} not support AbsCertFileProcessor，参数：{}", bank, JSONObject.toJSONString(certConfigBo));
                return;
            }
            // 构建凭证文件拉取上下文对象，包含处理所需的所有信息
            CertFilePullContext context = CertFilePullContext.builder()
                    .bank(bank)
                    .assetId(assetId)
                    .bizDate(DateUtils.stringToDate(pullCertFileReq.getBizDate(), DateStyle.YYYYMMDD))
                    .certType(CertTypeEnum.getByName(certType))
                    .certConfigBo(certConfigBo)
                    .stageOrderNo(pullCertFileReq.getStageOrderNo())
                    .stageNo(pullCertFileReq.getStageNo())
                    .filePullModeEnum(CertFilePullModeEnum.valueOf(certConfigBo.getPullMode()))
                    .ifForceUpdate(Boolean.TRUE.equals(pullCertFileReq.getIfForceUpdate()))
                    .build();
            // 使用凭证文件处理器处理当前证书类型
            if (StringUtils.isNotBlank(assetId)) {
                log.info("FundStandCertFilePullHandler,开始执行凭证拉取(asset维度),bank:{},assetId:{},certType:{}", bank, assetId, certType);
            } else {
                log.info("FundStandCertFilePullHandler,开始执行凭证拉取(fund维度),bank:{},certType:{}", bank, certType);
            }
            certFileProcessor.process(context);
        });
    }

    private AbsCertFileProcessor getCertFileProcessor(CertConfigBo bo) {
        return certFileProcessorList.stream().filter(a -> a.filePullMode().name().equals(bo.getPullMode())).findFirst().orElse(null);
    }


}
