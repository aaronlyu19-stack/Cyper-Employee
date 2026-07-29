package cn.caijiajia.fundcore.service.standcert.filenotify;

import cn.caijiajia.bankgateway.common.req.FileGwFileMoveNotifyReq;
import cn.caijiajia.bankgateway.common.req.PullCertFileReq;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.cert.context.CertFilePullContext;
import cn.caijiajia.fundcore.bo.filegwnotify.CertFileMoveNotifyContext;
import cn.caijiajia.fundcore.bo.filegwnotify.FileMoveNotifyContext;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.FileMoveTypeEnum;
import cn.caijiajia.fundcore.enums.cert.CertFilePullModeEnum;
import cn.caijiajia.fundcore.service.standcert.FundStandCertFilePullHandler;
import cn.caijiajia.fundcore.service.standcert.pullfile.FundCertFile2OrderProcessor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

/**
 * 文件通知 处理器
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
@Slf4j
@Component
public class CertFileNotifyProcessor implements FileNotifyProcessor {


    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private FundCertFile2OrderProcessor file2OrderProcessor;
    @Autowired
    private FundStandCertFilePullHandler fundStandCertFilePullHandler;


    /**
     * 文件路径分隔符
     */
    public static final String FILE_PATH_SEPARATOR = "/";

    /**
     * 执行文件处理
     *
     * @param notifyContext
     */
    @Override
    public void processNotify(FileMoveNotifyContext notifyContext) {
        CertFileMoveNotifyContext context = new CertFileMoveNotifyContext();
        BeanUtils.copyProperties(notifyContext,context);
        // 解析路径 设置上下文数据,并校验是否符合规则
        if (!parsePath2Context(context)) {
            return;
        }
        boolean ifPath = context.getDstPath().endsWith(FILE_PATH_SEPARATOR);
        if (ifPath) {
            PullCertFileReq pullCertFileReq = PullCertFileReq.builder()
                    .bank(context.getBank())
                    .bizDate(DateUtils.dateToString(context.getBizDate(), DateStyle.YYYYMMDD))
                    .certType(context.getCertTypeEnum().name())
                    .build();
            fundStandCertFilePullHandler.pullCertFile(pullCertFileReq);
            return;
        }
        CertFilePullContext certFilePullContext = new CertFilePullContext();
        certFilePullContext.setBizDate(context.getBizDate());
        certFilePullContext.setCertType(context.getCertTypeEnum());
        certFilePullContext.setBank(context.getBank());
        certFilePullContext.setCertConfigBo(context.getCertConfigBo());

        file2OrderProcessor.parseFile2Order(certFilePullContext).accept(context.getDstPath());

    }


    /**
     * 解析路径 获取上下文数据
     * 校验是否文件是否符合规则
     *
     * @param context 上下文
     */
    private boolean parsePath2Context(CertFileMoveNotifyContext context) {
        FileGwFileMoveNotifyReq fileGwFileMoveNotifyReq = context.getFileGwFileMoveNotifyReq();
        // 目标文件路径
        // 路径规则  CERT_${bank}/${cert_type}/${bizDate}/${fileNameRule}.pdf
        String dstPath = fileGwFileMoveNotifyReq.getDstPath();
        String[] filePathParseArr = dstPath.split(FILE_PATH_SEPARATOR);

        String certType = filePathParseArr[1];
        Date bizDate = fileGwFileMoveNotifyReq.getBizDate();
        context.setDstPath(dstPath);
        context.setCertTypeEnum(CertTypeEnum.getByName(certType));
        context.setBizDate(bizDate);
        // 根据银行代码获取证书配置映射
        Map<String, CertConfigBo> stringCertConfigBoMap = commonConfigs.getFund2CertType2ConfigMap().get(context.getBank());
        // 如果该银行没有对应的证书配置，则记录警告日志并返回
        if (stringCertConfigBoMap == null || !stringCertConfigBoMap.containsKey(certType)) {
            log.warn("FundStandCertFilePullHandler,bank:{} not support", context.getBank());
            return false;
        }
        CertConfigBo certConfigBo = stringCertConfigBoMap.get(certType);
        if (CertFilePullModeEnum.FILE_2_ORDER.equals(certConfigBo.getPullMode())) {
            log.warn("FundStandCertFilePullHandler,config:{} not support", JSONObject.toJSONString(certConfigBo));
            return false;
        }
        context.setCertConfigBo(certConfigBo);
        return true;
    }

    /**
     * 文件转移类型
     *
     * @return
     */
    @Override
    public FileMoveTypeEnum fileMoveType() {
        return FileMoveTypeEnum.CERT;
    }


}
