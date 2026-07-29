package cn.caijiajia.fundcore.service.standard.infoupload.build;

import cn.caijiajia.aliyun.service.core.AccessType;
import cn.caijiajia.aliyun.service.oss.AliOssService;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.awsservice.client.OssProperty;
import cn.caijiajia.filegw.common.req.FileUrlReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileUrlResp;
import cn.caijiajia.filegw.feignclient.FilegwFeignClient;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.fundcore.annotation.SupportFileCollect;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.joda.time.DateTime;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author wuhw
 */
@Slf4j
@Service
@SupportFileCollect(support = DecisionInputConstant.APPLY_FILE_GENERATE_URL)
public class ApplyFileSubUrlReqBuilder extends AbstractSubFileTransferReqBuilder {
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private FilegwFeignClient filegwFeignClient;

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
        // 获取需要上传协议的code
        if (MapUtils.getObject(facts, fileConfigKey) == null) {
            return null;
        }

        Object uploadInfo = MapUtils.getObject(facts, fileConfigKey);
        List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigs = JSONArray.parseArray(JSON.toJSONString(uploadInfo), SparklingStrategyOutBo.FileGenerateConfig.class);
        List<SparklingStrategyOutBo.FileNameConfig> imgNameConfigs = fileGenerateConfigs.stream().filter(fileGenerateConfig -> fileGenerateConfig.getFileType().equals("idImage"))
                .findAny()
                .map(fileGenerateConfig -> fileGenerateConfig.getFileNameConfigs())
                .orElse(null);
        List<SparklingStrategyOutBo.FileNameConfig> signNameConfigs = fileGenerateConfigs.stream().filter(fileGenerateConfig -> fileGenerateConfig.getFileType().equals("contract"))
                .findAny()
                .map(fileGenerateConfig -> fileGenerateConfig.getFileNameConfigs())
                .orElse(null);

        if (CollectionUtils.isEmpty(imgNameConfigs)) {
            return null;
        }

        List<SubFileTransferReq> list = new ArrayList<>();
        JSONObject dataJson = lendTransBo.getDataJson();
        // 从授信取数里面取值
        String bucketName = dataJson.getString("bucketName");
        //设置url链接有效期
        Date expire = DateTime.now().plusHours(24).toDate();
        //处理影像文件
        String livePhoto = livePhotoPath(dataJson);
        List<String> fileNameKeys = Lists.newArrayList("idCardFont", "idCardBack", "livePhoto1");
        imgNameConfigs.stream().forEach(fileNameConfig -> {
            String s = fileNameKeys.stream().filter(str -> str.equals(fileNameConfig.getFileNameKey())).findFirst().orElse(null);
            if (s != null) {
                if (s.equals("livePhoto1") && !Strings.isNullOrEmpty(livePhoto)) {
                    FileUrlReq fileUrlReq = new FileUrlReq();
                    fileUrlReq.setBucket(bucketName);
                    fileUrlReq.setFileId(livePhoto);
                    fileUrlReq.setExpirationTime(expire);
                    fileUrlReq.setInstId(DbKeyThreadlocalStore.getBankThreadLocal());
                    fileUrlReq.setMaxReqNum(3);
                    fileUrlReq.setCheckInstSign(false);
                    FileUrlResp fileUrlResp = filegwFeignClient.genFileUrl(fileUrlReq);
                    list.add(subFileTransferReq(bucketName, livePhoto, fileUrlResp.getUrl(), s));
                } else {
                    FileUrlReq fileUrlReq = new FileUrlReq();
                    fileUrlReq.setBucket(bucketName);
                    fileUrlReq.setFileId(dataJson.getString(s));
                    fileUrlReq.setExpirationTime(expire);
                    fileUrlReq.setInstId(DbKeyThreadlocalStore.getBankThreadLocal());
                    fileUrlReq.setMaxReqNum(3);
                    fileUrlReq.setCheckInstSign(false);
                    FileUrlResp fileUrlResp = filegwFeignClient.genFileUrl(fileUrlReq);
                    list.add(subFileTransferReq(bucketName, dataJson.getString(s), fileUrlResp.getUrl(), s));
                }
            }
        });
        //处理协议文件
        if (CollectionUtils.isNotEmpty(signNameConfigs)){
            signNameConfigs.stream().forEach(fileNameConfig -> {
                    ContractLog contractLog = contractLogService.queryContractLogByState(lendTransBo.getLendForm().getStageOrderNo(),fileNameConfig.getFileNameKey(), ESignStateEnum.SUCCESS.toString());
                    FileUrlReq fileUrlReq = new FileUrlReq();
                    fileUrlReq.setBucket(contractLog.getS3Bucket());
                    fileUrlReq.setFileId(contractLog.getS3Path());
                    fileUrlReq.setExpirationTime(expire);
                    fileUrlReq.setInstId(DbKeyThreadlocalStore.getBankThreadLocal());
                    fileUrlReq.setMaxReqNum(3);
                    fileUrlReq.setCheckInstSign(false);
                    FileUrlResp fileUrlResp = filegwFeignClient.genFileUrl(fileUrlReq);
                    list.add(subFileTransferReq(contractLog.getS3Bucket(), contractLog.getS3Path(), fileUrlResp.getUrl(), fileNameConfig.getFileNameKey()));
            });
        }
        Map<String,String> fileUrl = new HashMap<>(8);
        for (SubFileTransferReq subReq : list) {
            fileUrl.put(subReq.getSrcFileExt(),subReq.getDstFileName());
        }
        lendTransBo.getLendProcess().setApplyFileUrl(fileUrl);
        return null;
    }

    /**
     * 获取活体照片路径
     *
     * @param jsonObject
     * @return
     */
    private String livePhotoPath(JSONObject jsonObject) {
        JSONArray livePhotos = jsonObject.getJSONArray("livePhotos");
        if (CollectionUtils.isNotEmpty(livePhotos)){
            return livePhotos.get(0).toString();
        }
        return null;
    }
}
