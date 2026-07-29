package cn.caijiajia.channelcoreapi.processor.credit.apply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.constants.access.AccessFactor;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.access.AccessExtendFacts;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyExtendFacts;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import cn.caijiajia.channelcoreapi.processor.credit.BaseCreditApplyProcess;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.imagedata.ImageDataService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 进件初始化
 *
 * @author wagntaotao
 * @date 2024/12/25 11:02
 */
@Service
public class CreditApplyInit extends BaseCreditApplyProcess {

    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private CreditApplyService creditApplyService;
    @Autowired
    private ImageDataService imageDataService;

    /**
     * 1.加载渠道配置(撞库 + 进件)
     * 3.进件资料校验(注解 + 代码)
     * 4.构建撞库子流程上下文
     * 5.初始化进件记录
     *
     * @param processContext     业务流上下文
     * @param creditApplyContext 进件上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<CreditApplyContext> processContext, CreditApplyContext creditApplyContext) {
        final String channel = creditApplyContext.getChannel();
        final CreditApplyBO creditApplyBO = creditApplyContext.getCreditApplyBO();

        // 加载渠道配置
        final CreditConfig creditConfig = channelConfigService.getCreditConfig(channel);
        creditApplyContext.setCreditConfig(creditConfig);
        creditApplyContext.setAccessConfig(channelConfigService.getAccessConfig(channel));
        // 如是base64场景的进件，则先保存图片
        imageDataService.saveCreditImageByBase64(creditApplyBO, creditConfig);
        // 初始化进件记录
        creditApplyService.initCreditApplyRecord(creditApplyBO);
        // 进件资料校验
        ValidateUtil.validate(creditApplyContext);
        creditApplyService.checkCreditApplyData(creditApplyBO);
        // 构建撞库请求入参
        creditApplyContext.setAccessBO(this.buildAccessBO(creditApplyBO));

        return createSuccessProcessResult();
    }


    /**
     * 构建撞库流程入参
     *
     * @param creditApplyBO 进件上下文
     * @return AccessReq
     */
    private AccessBO buildAccessBO(CreditApplyBO creditApplyBO) {
        AccessBO accessInBo = new AccessBO();
        accessInBo.setChannel(creditApplyBO.getChannel());
        accessInBo.setCuid(creditApplyBO.getCuid());
        accessInBo.setUid(creditApplyBO.getUid());
        accessInBo.setChannelAccessSerial(creditApplyBO.getLawId());
        accessInBo.setAccessScene(AccessScene.CREDIT_APPLY);
        accessInBo.setLawId(creditApplyBO.getLawId());
        accessInBo.setMobileMd5(Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getMobile).map(DigestUtils::md5Hex).orElse(null));
        accessInBo.setIdNoMd5(Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getIdentificationNo).map(DigestUtils::md5Hex).orElse(null));
        // 姓名+身份证MD5
        accessInBo.setNameIdNoMd5(Optional.ofNullable(creditApplyBO.getUserBaseInfo())
                .map(userBaseInfo -> userBaseInfo.getName() + userBaseInfo.getIdentificationNo())
                .map(DigestUtils::md5Hex).orElse(null));
        accessInBo.setName(Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getName).orElse(null));
        accessInBo.setMobile(Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getMobile).orElse(null));
        accessInBo.setIdNo(Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getIdentificationNo).orElse(null));
        AccessExtendFacts accessExtendFacts = new AccessExtendFacts();

        final CreditApplyExtendFacts creditApplyExtendFacts = creditApplyBO.getCreditApplyExtendFacts();
        if (creditApplyExtendFacts != null) {
            accessExtendFacts.setAuditPpdCreditScore(creditApplyExtendFacts.getAuditPpdCreditScore());
            accessExtendFacts.setAuditBrycPid(creditApplyExtendFacts.getAuditBrycPid());
            accessExtendFacts.setAgentId(creditApplyExtendFacts.getAgentId());
            accessExtendFacts.setAgentName(creditApplyExtendFacts.getAgentName());
            accessExtendFacts.setAuditApplyVivoBlueScoreV44(creditApplyExtendFacts.getAuditApplyVivoBlueScoreV44());
            accessExtendFacts.setAuditLoanVivoBlueScoreV4(creditApplyExtendFacts.getAuditLoanVivoBlueScoreV4());
        }
        accessExtendFacts.setIdNoMd5(Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getIdentificationNo).map(DigestUtils::md5Hex).orElse(null));
        accessExtendFacts.setMobileMd5(Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getMobile).map(DigestUtils::md5Hex).orElse(null));
        accessExtendFacts.setUserName(Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getName).orElse(null));
        accessExtendFacts.setUserNameLength(Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getName).map(String::length).map(String::valueOf).orElse("0"));
        accessExtendFacts.setLawId(creditApplyBO.getLawId());
        accessExtendFacts.setChannelIdNo(Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getIdentificationNo).orElse(null));
        accessExtendFacts.setChannelMobile(Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getMobile).orElse(null));
        accessInBo.setAccessExtendFacts(accessExtendFacts);
        accessInBo.setChannelAccessTime(Optional.ofNullable(creditApplyBO.getCreditSubmitTime()).orElse(LocalDateTime.now()));
        return accessInBo;
    }


    @Override
    public String getName() {
        return "进件初始化";
    }
}
