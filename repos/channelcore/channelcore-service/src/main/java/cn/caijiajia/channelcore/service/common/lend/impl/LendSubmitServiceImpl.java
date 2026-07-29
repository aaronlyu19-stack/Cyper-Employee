package cn.caijiajia.channelcore.service.common.lend.impl;

import cn.caijiajia.applycenter.common.bo.PersonInfo;
import cn.caijiajia.applycenter.common.bo.SupplementContact;
import cn.caijiajia.applycenter.common.constant.SceneSupplymentTypeEnum;
import cn.caijiajia.applycenter.common.req.supplement.SceneSupplymentReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ContactInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.DistributedPipelineServiceImpl;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendSubmitInBo;
import cn.caijiajia.channelcore.service.common.delegator.CreditcoreDelegator;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.common.user.impl.UserBankAreaServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.processor.pipeline.LendSubmitAsyncSubmitPipeline;
import cn.caijiajia.channelcore.service.util.ContactCheckUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.MobileUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.xiaoleilu.hutool.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.JOIN_SYMBOL;

@Service
@Slf4j
public class LendSubmitServiceImpl {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IUserService userService;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Resource
    private LendSubmitAsyncSubmitPipeline lendSubmitAsyncSubmitPipeline;
    @Autowired
    private DistributedPipelineServiceImpl distributedPipelineService;
    @Autowired
    private UserBankAreaServiceImpl userBankAreaServiceImpl;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ContactCheckUtil contactCheckUtil;
    @Autowired
    private CreditcoreDelegator creditcoreDelegator;
    
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public String lendSubmit(LendSubmitInBo lendSubmitReq,LendRouteOutBo lendRouteOutBo,BindCard bindCard) {
    	String innerSerial = UUID.randomUUID().toString();
    	String channel = lendSubmitReq.getChannel() ;
    	saveLendOrderData(lendSubmitReq, lendRouteOutBo, bindCard, innerSerial);
    	LendParams lendParams = buildLendParams(lendSubmitReq, lendRouteOutBo, bindCard, innerSerial);
    	String bizSerial = lendBasicService.refreshLendBizSerial(lendSubmitReq.getChannel(), lendSubmitReq.getUid(), false);
        lendParams.setBizSerial(bizSerial);
        //校验期数
        lendBasicService.lendRouteCheckStageV2(lendRouteOutBo, lendSubmitReq.getStage(),channel);
        //设置默认卡
        UserInfo userInfo = userService.queryByUidAndChannel(lendSubmitReq.getUid(), channel);
        //重新设置为默认卡片
        if (!ApiBusinessTypeEnum.API_LIGHT.name()
        		.equals(lendParams.getBusinessType())) {
            userService.updateDefaultCard(userInfo.getCuid(), channel, bindCard, lendParams.getBank(), lendParams.getAssetId());
        }
        //保存用户所选区域
        if(StringUtils.isNotBlank(lendSubmitReq.getBankArea())
        		&& !lendSubmitReq.getBankArea().contains("以上都不是")) {
        	userBankAreaServiceImpl.addNonRepeatBankArea(userInfo, lendSubmitReq.getBankArea());
        }
        //插入提交LE pipline
        logger.info("用户uid:{},借款提交异步处理innerSerial:{},bizSerial:{}", lendSubmitReq.getUid(),innerSerial, bizSerial);
        distributedPipelineService.pushPipeline(StrUtil.format("{}{}{}", channel, JOIN_SYMBOL, innerSerial),
                innerSerial, null, JSON.toJSONString(lendParams), lendSubmitAsyncSubmitPipeline);
        //为了方便核对处理pipline，返回innerSerial
        return lendParams.getInnerSerial();
    }

	public LendParams buildLendParams(LendSubmitInBo lendSubmitReq, LendRouteOutBo lendRouteOutBo, BindCard bindCard,
			String innerSerial) {
		LendParams lendParams = new LendParams();
        lendParams.setSerial(lendSubmitReq.getSerial());
        lendParams.setInnerSerial(innerSerial);
        lendParams.setExtInfo(lendSubmitReq.getExtInfo());
        lendParams.setExtendInfo(lendSubmitReq.getExtendInfo());
        lendParams.setUid(lendSubmitReq.getUid());
        lendParams.setCuid(lendSubmitReq.getCuid());
        lendParams.setMobile(lendSubmitReq.getMobile());
        lendParams.setStage(lendSubmitReq.getStage());
        lendParams.setPrincipal(lendSubmitReq.getPrincipal());
        lendParams.setLendPurpose(lendSubmitReq.getLendPurpose());
        lendParams.setRepayCardId(bindCard.getCardId());
        lendParams.setLendCardId(bindCard.getCardId());
        lendParams.setChannel(lendSubmitReq.getChannel());
        lendParams.setName(lendSubmitReq.getName());
        lendParams.setBusinessType(lendRouteOutBo.getLendAccountType());
        lendParams.setBank(lendRouteOutBo.getAssetBank());
        lendParams.setAssetId(lendRouteOutBo.getAssetProductId());
        lendParams.setLendReq(lendSubmitReq);
        lendParams.setOriginRequest(lendSubmitReq.getOriginRequest());
        lendParams.setCouponId(lendRouteOutBo.getCouponId());
        lendParams.setFundLendMode(lendRouteOutBo.getFundLendMode());
        lendParams.setUserBaseInfoBO(lendSubmitReq.getUserBaseInfoBO());
        lendParams.setContactInfoBO(lendSubmitReq.getContactInfoBO());
        lendParams.setLbsInfoBO(lendSubmitReq.getLbsInfoBO());
        lendParams.setIdentificationInfoBO(lendSubmitReq.getIdentificationInfoBO());
        lendParams.setLoanLifeToken(lendSubmitReq.getLoanLifeToken());
        lendParams.setRouteBizSerial(lendRouteOutBo.getRouteBizSerial());
        lendParams.setProductCode(lendSubmitReq.getProductCode());
        lendParams.setEquityCode(lendSubmitReq.getEquityCode());
        lendParams.setEquityToken(lendSubmitReq.getEquityToken());
        lendParams.setChooseEquityLend(lendSubmitReq.getChooseEquityLend());
        lendParams.setLendToken(lendSubmitReq.getLendToken());
        lendParams.setChannelEquityOrderNo(lendSubmitReq.getChannelEquityOrderNo());
		return lendParams;
	}

	public void saveLendOrderData(LendSubmitInBo lendSubmitReq, LendRouteOutBo lendRouteOutBo, BindCard bindCard,
			String innerSerial) {
        saveLendOrderExt(lendSubmitReq,lendRouteOutBo,innerSerial);
        saveOrUpdateLendOrder(lendSubmitReq,bindCard);
	}

    private void saveLendOrderExt(LendSubmitInBo lendSubmitReq, LendRouteOutBo lendRouteOutBo,String innerSerial) {
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setSerial(lendSubmitReq.getSerial());
        lendOrderExt.setChannel(lendSubmitReq.getChannel());
        lendOrderExt.setUid(lendSubmitReq.getUid());
        lendOrderExt.setInnerSerial(innerSerial);
        lendOrderExt.setBusinessType(lendRouteOutBo.getLendAccountType());
        lendOrderExt.setBank(lendRouteOutBo.getAssetBank());
        lendOrderExt.setAssetId(lendRouteOutBo.getAssetProductId());
        lendOrderExt.setStatus(LendOrderExtStatusEnum.INIT.name());
        lendOrderExt.setExtInfo(lendSubmitReq.getExtInfo());
        lendOrderExt.setCouponId(lendRouteOutBo.getCouponId());
        lendOrderExtWrapMapper.insertSelective(lendOrderExt);
    }

    private void saveOrUpdateLendOrder(LendSubmitInBo lendSubmitReq,BindCard bindCard){
        LendOrder lendOrder = lendBasicService
                .queryBySerialAndChannel(lendSubmitReq.getSerial(), lendSubmitReq.getChannel());
        if (lendOrder == null) lendOrder = new LendOrder();
        lendOrder.setSerial(lendSubmitReq.getSerial());
        lendOrder.setChannel(lendSubmitReq.getChannel());
        lendOrder.setCuid(lendSubmitReq.getCuid());
        lendOrder.setUid(lendSubmitReq.getUid());
        lendOrder.setAmount(Long.valueOf(lendSubmitReq.getPrincipal()));
        lendOrder.setStage(lendSubmitReq.getStage());
        lendOrder.setPurpose(lendSubmitReq.getLendPurpose());
        lendOrder.setLoanStatus(LendOrderStatusEnum.CREATED.name());
        lendOrder.setAuditStatus(LendAuditStatusEnum.AUDITING.getCode());
        lendOrder.setMessage(LendOrderStatusEnum.CREATED.getDescribe());
        lendOrder.setBankCardNo(bindCard.getBankCardNo());
        lendOrder.setBankName(StringUtils.defaultIfBlank(bindCard.getBankName(), bindCard.getBankCode()));
        lendOrder.setLendDate(DateUtil.getNewDate());
        lendOrder.setVcode(lendSubmitReq.getVerifyCode());
        lendOrder.setUpdatedAt(new Date());
        lendOrder.setCreatedAt(new Date());
        //bus_end_order 存入标准信息 ，非标准信息统一存入bus_lend_order_ext
        lendBasicService.saveOrUpdateById(lendOrder);
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public void lendSubmitV2(LendSubmitInBo lendSubmitReq,LendRouteOutBo lendRouteOutBo,BindCard bindCard,
                             ProcessContext<BizContext> processContext) {
        String innerSerial = processContext.getBizSerial();
        String channel = lendSubmitReq.getChannel();
        // 保存借款订单
        saveOrUpdateLendOrderData(lendSubmitReq, lendRouteOutBo, bindCard, innerSerial);
        LendParams lendParams = buildLendParams(lendSubmitReq, lendRouteOutBo, bindCard, innerSerial);
        String bizSerial = lendBasicService.refreshLendBizSerial(lendSubmitReq.getChannel(), lendSubmitReq.getUid(), false);
        lendParams.setBizSerial(bizSerial);
        //校验期数
        lendBasicService.lendRouteCheckStageV2(lendRouteOutBo, lendSubmitReq.getStage(),channel);
        //设置默认卡
        UserInfo userInfo = userService.queryByUidAndChannel(lendSubmitReq.getUid(), channel);
        //重新设置为默认卡片
        if (!ApiBusinessTypeEnum.API_LIGHT.name().equals(lendParams.getBusinessType())) {
            userService.updateDefaultCard(userInfo.getCuid(), channel, bindCard, lendParams.getBank(), lendParams.getAssetId());
        }
        //保存用户所选区域
        if(StringUtils.isNotBlank(lendSubmitReq.getBankArea())
                && !lendSubmitReq.getBankArea().contains("以上都不是")) {
            userBankAreaServiceImpl.addNonRepeatBankArea(userInfo, lendSubmitReq.getBankArea());
        }
        logger.info("用户uid:{},借款提交异步处理innerSerial:{},bizSerial:{}", lendSubmitReq.getUid(),innerSerial, bizSerial);
        processContext.getRequestParam().setLendParams(lendParams);
    }

    private void saveOrUpdateLendOrderData(LendSubmitInBo lendSubmitReq, LendRouteOutBo lendRouteOutBo, BindCard bindCard, String innerSerial) {
        saveOrUpdateLendOrderExt(lendSubmitReq,lendRouteOutBo,innerSerial);
        saveOrUpdateLendOrder(lendSubmitReq,bindCard);
    }

    private void saveOrUpdateLendOrderExt(LendSubmitInBo lendSubmitReq, LendRouteOutBo lendRouteOutBo, String innerSerial) {
        LendOrderExt lendOrderExt = lendBasicService
                .queryExtBySerialAndChannel(lendSubmitReq.getSerial(), lendSubmitReq.getChannel());
        if(Objects.isNull(lendOrderExt)){
            lendOrderExt = new LendOrderExt();
        }
        lendOrderExt.setSerial(lendSubmitReq.getSerial());
        lendOrderExt.setChannel(lendSubmitReq.getChannel());
        lendOrderExt.setUid(lendSubmitReq.getUid());
        lendOrderExt.setInnerSerial(innerSerial);
        lendOrderExt.setBusinessType(lendRouteOutBo.getLendAccountType());
        lendOrderExt.setBank(lendRouteOutBo.getAssetBank());
        lendOrderExt.setAssetId(lendRouteOutBo.getAssetProductId());
        lendOrderExt.setStatus(LendOrderExtStatusEnum.INIT.name());
        lendOrderExt.setExtInfo(lendSubmitReq.getExtInfo());
        lendOrderExt.setCouponId(lendRouteOutBo.getCouponId());
        lendOrderExt.setChannelEquityOrderNo(lendSubmitReq.getChannelEquityOrderNo());
        lendOrderExt.setEquityCode(lendSubmitReq.getEquityCode());
        lendOrderExt.setEquityToken(lendSubmitReq.getEquityToken());
        lendOrderExt.setProductCode(lendSubmitReq.getProductCode());
        lendOrderExt.setLendToken(lendSubmitReq.getLendToken());
        lendBasicService.saveOrUpdateExtById(lendOrderExt);
    }

    /**
     * 获取提现联系人信息
     * @param channel channel
     * @param uid uid
     * @param lendParams lendParams
     * @return lendParams
     */
    public SceneSupplymentReq getWithdrawContactInfo(String channel, String uid, LendParams lendParams) {
        SceneSupplymentReq sceneSupplymentReq = new SceneSupplymentReq();
        sceneSupplymentReq.setUid(uid);
        sceneSupplymentReq.setChannel(channel);
        sceneSupplymentReq.setSupplymentScene("LOAN");
        sceneSupplymentReq.setSupplymentType(SceneSupplymentTypeEnum.PERSONINFO);
        //补件信息
        Map<String, Object> userApplyInfo = new HashMap<>();
        UserBaseInfoReq userBaseInfoBO = lendParams.getUserBaseInfoBO();
        LBSInfoReq lbsInfoBO = lendParams.getLbsInfoBO();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        if (Objects.nonNull(lbsInfoBO) && !StringUtils.isAllBlank(lbsInfoBO.getDetailAddress(), lbsInfoBO.getProvince(), lbsInfoBO.getCity(), lbsInfoBO.getCountryTown())) {

            creditcoreDelegator.dataCollect(uid,channel,lbsInfoBO.getDetailAddress(),lbsInfoBO.getProvince(),lbsInfoBO.getCity(),
                    lbsInfoBO.getCountryTown(), userApplyInfo,channelConfig.getCreditConfig().getCreditCoreTokenId());

            //省、市、区
            userApplyInfo.put("province", lbsInfoBO.getProvince());

            userApplyInfo.put("city", lbsInfoBO.getCity());

            userApplyInfo.put("countryTown", lbsInfoBO.getCountryTown());

            //申请人地址
            userApplyInfo.put("address", lbsInfoBO.getDetailAddress());
        }

        //基本信息构建

        //婚姻状况
        userApplyInfo.put("marriage",userBaseInfoBO.getMarriageEnum().getDesc());

        //职业
        userApplyInfo.put("workType", userBaseInfoBO.getWorkType());

//		//月收入
        userApplyInfo.put("monthlyIncome",userBaseInfoBO.getMonthlyIncome());

        //学历
        userApplyInfo.put("academic", userBaseInfoBO.getEducationEnum().getDesc());

        //公司名称
        // userApplyInfo.put("companyName",userInfo.getUnitName());

        // 公司地址
        userApplyInfo.put("companyAddress",userBaseInfoBO.getCompanyAddress());

        //联系人
        List<SupplementContact> supplementContacts = new ArrayList<>();
        if (Objects.nonNull(lendParams.getContactInfoBO())) {
            ContactInfoReq contactInfoBO = lendParams.getContactInfoBO();
            if (!MobileUtil.checkMobile(contactInfoBO.getCloseMobile()) || !MobileUtil.checkMobile(contactInfoBO.getCommonMobile())) {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_MOBILE_INVALID);
            }
            contactCheckUtil.checkMobileNotEqual(contactInfoBO.getCloseMobile(),lendParams.getMobile());
            contactCheckUtil.checkMobileNotEqual(contactInfoBO.getCommonMobile(),lendParams.getMobile());
            contactCheckUtil.checkMoblieRepeat(Lists.newArrayList(contactInfoBO.getCloseMobile(),contactInfoBO.getCommonMobile()));

            contactCheckUtil.contactNameCheck(contactInfoBO.getCloseName());
            contactCheckUtil.contactNameCheck(contactInfoBO.getCommonName());

            supplementContacts.add(
                    SupplementContact.builder()
                            .order(String.valueOf(1))
                            .name(contactInfoBO.getCloseName())
                            .mobile(contactInfoBO.getCloseMobile())
                            .contactRel(contactInfoBO.getContactRelFst())
                            .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                            .build());
            supplementContacts.add(
                    SupplementContact.builder()
                            .order(String.valueOf(2))
                            .name(contactInfoBO.getCommonName())
                            .mobile(contactInfoBO.getCommonMobile())
                            .contactRel(contactInfoBO.getContactRelSec())
                            .infoType("O")  //联系人信息获取方式(R:通讯录获取,O:非通讯录)
                            .build());

        }


        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(supplementContacts)) {
            // 亲密联系人
            userApplyInfo.put("closeMobile", supplementContacts.get(0).getMobile());
            userApplyInfo.put("closeName", supplementContacts.get(0).getName());
            if (supplementContacts.size() > 1) {
                // 一般联系人
                userApplyInfo.put("commonMobile", supplementContacts.get(1).getMobile());
                userApplyInfo.put("commonName", supplementContacts.get(1).getName());
            }
        }
        sceneSupplymentReq.setPersonInfo(
                PersonInfo.builder()
                        .userApplyInfo(userApplyInfo)
                        .supplementContacts(supplementContacts)
                        .build()
        );

        return sceneSupplymentReq;
    }
}
