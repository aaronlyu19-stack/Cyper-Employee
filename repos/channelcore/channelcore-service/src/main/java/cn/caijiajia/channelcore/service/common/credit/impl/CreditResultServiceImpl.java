package cn.caijiajia.channelcore.service.common.credit.impl;

import cn.caijiajia.applycenter.common.constant.AccountStatusEnum;
import cn.caijiajia.card.common.req.RegisterRealNameReq;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.card.feignclient.CardUserFeignClient;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLight;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest.AuditResultDetail;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.account.AccountDetailOutBo;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.delegator.FeatureQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.consts.RaiseCreditAuditEnum;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

import static cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum.API_ASSET;
import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_ACCOUNT_NOT_EXIST;

/**
 * @author xun.wang
 * @description CreditResultServiceImpl
 * @date 2020/7/21 10:06 上午
 */
@Service
public class CreditResultServiceImpl implements ICreditResultService {
    protected final Logger log = LoggerFactory.getLogger(getClass());
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Resource
    private IAccountService accountService;
    @Resource
    private UserApplyMapper userApplyMapper;
    @Autowired
    private CreditAssetResultServiceImpl creditAssetResultServiceImpl;
    @Autowired
    private CustomerCenterGrayService customerCenterGrayService;
    @Autowired
    private CardUserFeignClient cardUserFeignClient;
    @Autowired
    private FeatureQueryService featureQueryService;
    @Autowired
    private FlowNodeUtils flowNodeUtils;

    private static final String R_RISKBIZCORE_R_API_HL_OWNER = "r_riskbizcore_r_api_hl_owner";

    @Override
    public void updateCreditStatus(long id, String auditResult, String uid, String channel) {
        UserApply persistenceUa = userApplyMapper.selectByPrimaryKey(id);
        String creditStatus = parseRaiseCreditAuditResult(auditResult).name();
        // 老渠道10008埋点
        String applyNo = Objects.nonNull(persistenceUa) ? persistenceUa.getSerial() : Constants.BLANK;
        flowNodeUtils.creditHandleResult(applyNo, channel,creditStatus);
        Integer creditLimit = null;
        UserApply record = new UserApply();
        record.setId(id);
        //调用账户查询方法获取授信额度
        if (CreditStatusEnum.ACCEPTED.name().equals(creditStatus)) {
            AccountsResp account = accountService.getAccount(uid, channel);
            if (account == null
                    || account.getLimit() == null
                    || account.getLimit() == 0) {
                record.setMessage("授信通过,开户失败");
                userApplyMapper.updateByPrimaryKeySelective(record);
                throw new ServiceException(CREDIT_ACCOUNT_NOT_EXIST);
            }
            creditLimit = account.getLimit();
            record.setAssetAccountExpireDate(account.getExpiredAt());
        }
//        int rs=userApplyWrapMapper.updateApplyStatus(id,creditStatus,creditLimit);
        record.setStatus(creditStatus);
        record.setCreditLimit(creditLimit);
        record.setAssetAuditStatus(creditStatus);
        record.setAssetLimit(creditLimit);
        //更新外部合作风险标识
        record.setOuterRiskCode(getValueByFeatureKey(uid,channel, R_RISKBIZCORE_R_API_HL_OWNER));
        int rs = userApplyMapper.updateByPrimaryKeySelective(record);

        log.info("修改授信结果uid:{} channel:{} 结果:{}..", uid, channel, rs);
    }


    @Override
    public UserApply insertApplyCredit(String cuid, String uid, String lawid, String channel, String serial, String firstBusType) {
        UserApply ua = new UserApply();
        ua.setSerial(serial);
        ua.setCuid(cuid);
        ua.setUid(uid);
        ua.setChannel(channel);
        ua.setLawid(lawid);
        ua.setStatus(CreditStatusEnum.AUDITING.name());
//        ua.setMessage();
//        ua.setSource();
//        ua.setExtInfo();
        Date cur = new Date();
        ua.setCreatedAt(cur);
        ua.setUpdatedAt(cur);
        ua.setFirstBusType(StringUtils.defaultIfBlank(firstBusType, API_ASSET.name()));
        userApplyWrapMapper.insertSelective(ua);
        return ua;
    }

    private static CreditStatusEnum parseRaiseCreditAuditResult(String auditResult) {
        if (StringUtils.isBlank(auditResult)) {
            return CreditStatusEnum.DENIED;
        }
        ;
        //// 目前只支持‘重资产’
        /// DD:重资产、轻资产都拒绝 ; DA:重资产拒绝，轻资产通过 ;
        if (RaiseCreditAuditEnum.AA.name().equals(auditResult) ||
                RaiseCreditAuditEnum.AD.name().equals(auditResult)) {
            return CreditStatusEnum.ACCEPTED;
        } else {
            return CreditStatusEnum.DENIED;
        }
    }

    /**
     * 更新授信结果
     * @param mqReq MQ消息体
     * @param persistenceUa 表记录数据
     * @return UserApiAccountOutBo
     */
    @Transactional(transactionManager = "transactionManager")
    @Override
    public UserApiAccountOutBo auditResultMqProcess(CreditAssetResultRabbitMqRequest mqReq, UserApply persistenceUa) {
        UserApiAccountOutBo userApiAccountOutBo = new UserApiAccountOutBo();
        String lightSta = null;
        String assetSta = null;
        String auditResult = CreditStatusEnum.valueOf(mqReq.getResult()).name();
        //新渠道10008埋点
        flowNodeUtils.creditHandleResult(persistenceUa.getSerial(), persistenceUa.getChannel(),auditResult);
        List<String> lightAssetChannel = new ArrayList<>();
        List<UserApplyLight> assetInfos = new ArrayList<>();
        for (int i = 0; (CollectionUtils.isNotEmpty(mqReq.getAuditResultDetail())
                && i < mqReq.getAuditResultDetail().size()); i++) {
            AuditResultDetail auditResultDetail = mqReq.getAuditResultDetail().get(i);
            //轻资产授信状态
            if (AccountStatusEnum.LIGHT_ASSET.name().equals(auditResultDetail.getAssetType())) {
                if (CreditStatusEnum.ACCEPTED.name().equals(auditResultDetail.getStatus())) {
                    lightAssetChannel.add(auditResultDetail.getBankCode());
                }
                if (CreditStatusEnum.ACCEPTED.name().equals(lightSta)) {
                    continue;
                }
                lightSta = auditResultDetail.getStatus();
            }

            //重资产授信状态
            if (AccountStatusEnum.HEAVY_ASSET.name().equals(auditResultDetail.getAssetType())) {
                if (CreditStatusEnum.ACCEPTED.name().equals(assetSta)) {
                    continue;
                }
                assetSta = auditResultDetail.getStatus();
            }
        }
        //// 获取账户信息
        if (CreditStatusEnum.ACCEPTED.name().equals(mqReq.getResult())) {
            userApiAccountOutBo = accountService.getAccount(mqReq.getUid(), persistenceUa.getChannel(), null, lightAssetChannel);
        }
        if (CreditStatusEnum.ACCEPTED.name().equals(persistenceUa.getStatus()) ||
                CreditStatusEnum.DENIED.name().equals(persistenceUa.getStatus())) {
            log.info("授信记录已经终态,无需处理。uid:{}", persistenceUa.getUid());
            return userApiAccountOutBo;
        }
        for (int i = 0; (CollectionUtils.isNotEmpty(mqReq.getAuditResultDetail())
                && i < mqReq.getAuditResultDetail().size()); i++) {
            AuditResultDetail auditResultDetail = mqReq.getAuditResultDetail().get(i);
            if (AccountStatusEnum.HEAVY_ASSET.name().equals(auditResultDetail.getAssetType()))
                continue;
            UserApplyLight userApplyLight = new UserApplyLight();
            userApplyLight.setUid(mqReq.getUid());
            userApplyLight.setCuid(persistenceUa.getCuid());
            userApplyLight.setLawid(mqReq.getLawId());
            userApplyLight.setChannel(persistenceUa.getChannel());
            userApplyLight.setAccountChannel(auditResultDetail.getBankCode());
            userApplyLight.setAssetId(StringUtils.defaultIfBlank(auditResultDetail.getAssetId(), auditResultDetail.getBankCode()));
            userApplyLight.setAccountAuditStatus(auditResultDetail.getStatus());
            userApplyLight.setCreatedAt(new Date());
            userApplyLight.setUpdatedAt(userApplyLight.getCreatedAt());
            if (userApiAccountOutBo != null) {
                Optional<AccountDetailOutBo> firstAccount = userApiAccountOutBo.getAccounts().stream()
                        .filter(account -> account.getLastNodeChannel().equals(auditResultDetail.getBankCode())).findFirst();
                if (firstAccount.isPresent()) {
                    AccountDetailOutBo accountDetailBo = firstAccount.get();
                    userApplyLight.setAccountLimit(accountDetailBo.getLimit());
                }
            }
            assetInfos.add(userApplyLight);
        }

        if (CollectionUtils.isNotEmpty(assetInfos)) {
            /////保存轻资产渠道信息
            creditAssetResultServiceImpl.insertCreditAssetResult(assetInfos);
        }
        String message = null;
        if (CreditStatusEnum.ACCEPTED.name().equals(auditResult) && userApiAccountOutBo == null) {
            message = "授信通过,开户为空";
            auditResult = CreditStatusEnum.DENIED.name();
        }
        UserApply record = new UserApply();
        record.setId(persistenceUa.getId());
        record.setCreditLimit(userApiAccountOutBo == null ? 0 : userApiAccountOutBo.getAclLimit());
        record.setStatus(auditResult);
        record.setLightLimit(userApiAccountOutBo == null ? 0 : userApiAccountOutBo.getLightLimit());
        record.setLightAuditStatus(lightSta);
        record.setAssetLimit(userApiAccountOutBo == null ? 0 : userApiAccountOutBo.getAssetLimit());
        record.setAssetAuditStatus(assetSta);
        record.setUpdatedAt(new Date());
        record.setMessage(message);
        //更新外部合作风险标识
        record.setOuterRiskCode(getValueByFeatureKey(persistenceUa.getUid(),persistenceUa.getChannel(), R_RISKBIZCORE_R_API_HL_OWNER));
        if (CreditStatusEnum.ACCEPTED.name().equals(auditResult)) {
            record.setAssetAccountExpireDate(userApiAccountOutBo.getAccoExpireDate());
        }
        userApplyMapper.updateByPrimaryKeySelective(record);
        /////兜底实名业务逻辑
        do {
            if (userApiAccountOutBo == null || !CreditStatusEnum.ACCEPTED.name().equals(lightSta)) {
                break;
            }
            UserRealInfo userReal = customerCenterGrayService.getUserInfoByUid(persistenceUa.getChannel(),persistenceUa.getUid());//身份证判断是否实名
            if (userReal == null) {//身份证判断是否实名
                if (StringUtils.isBlank(userApiAccountOutBo.getIdentificationNo())) {
                    //////////账户身份证为空 默认获取ualog表记录
                    UserApplyLog ualog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest
                            (persistenceUa.getSerial(), persistenceUa.getChannel());
                    JSONObject jsonObj = JSON.parseObject(ualog.getApplyInfo());///ualog记录 userBaseInfoBO是必须的
                    JSONObject userBaseInfoBO = jsonObj.getJSONObject("userBaseInfoBO");
                    String ualogName = userBaseInfoBO.getString("name");
                    log.info(" ualog_name:{} , account_name:{} {}", ualogName, userApiAccountOutBo.getName(),
                            ualogName.equals(userApiAccountOutBo.getName()) ? "" : "警告,姓名不一致");
                    userApiAccountOutBo.setName(ualogName);
                    userApiAccountOutBo.setIdentificationNo(userBaseInfoBO.getString("identificationNo"));
                }
                userReal = customerCenterGrayService.getUserInfoByCertInfo(persistenceUa.getChannel(),userApiAccountOutBo.getIdentificationNo(), 1);
            }
            if (userReal == null) {
                cardUserFeignClient.registerRealNameInfo(RegisterRealNameReq.builder().uid(persistenceUa.getUid())
                        .realNameSource(persistenceUa.getChannel())//20220621 湛键要求传 渠道
                        .name(userApiAccountOutBo.getName())
                        .fromAppName(persistenceUa.getChannel()).identificationNo(userApiAccountOutBo.getIdentificationNo())
                        .build());
            }
        } while (false);
        return userApiAccountOutBo;
    }

    @Override
    public void updateOuterRiskCode(String uid, Long id) {
        UserApply record = userApplyWrapMapper.selectByPrimaryKey(id);
        if(Objects.nonNull(record)){
            String outerRiskCode = getValueByFeatureKey(uid,record.getChannel(), R_RISKBIZCORE_R_API_HL_OWNER);
            if (StringUtils.isNotBlank(outerRiskCode)) {
                UserApply userApply = new UserApply();
                userApply.setId(id);
                userApply.setOuterRiskCode(outerRiskCode);
                userApplyWrapMapper.updateByPrimaryKeySelective(userApply);
            }
        }
    }

    @Override
    public String getValueByFeatureKey(String uid,String channel, String featureKey) {
        return featureQueryService.featureQuery(uid,channel,featureKey);
    }
}
