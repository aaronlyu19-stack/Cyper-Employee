package cn.caijiajia.channelcore.service.common.lend.impl;

import cn.caijiajia.applycenter.common.constant.AccountStatusEnum;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderRebuildBO;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.coupon.CouponFrontDelegator;
import cn.caijiajia.channelcore.integration.http.feign.loancore.LoanCoreDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo.AssetBankBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo.StageBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteV3BO;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.couponfront.common.req.CouponFilterReq;
import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.redis.client.impl.DefaultStringRedisTemplate;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <strong>提供基础的借款相关的查询方法</strong>
 *
 * @author shaowei.duan
 */
@Service
public class LendBasicServiceImpl implements ILendBasicService {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    //// 借款业务序列号
    private static final String REDIS_KEY_HASH = "channelcore:hash:lendBizSerial";
    @Resource
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Resource
    private ConfigsUtil configsUtil;

    @Resource
    private LendFeignClient lendFeignClient;

    @Resource
    private LendEngineRouteFeignClient lendEngineRouteFeignClient;

    @Autowired(required = false)
    @Qualifier("redisClientService")
    private RedisClient redisClientService;

    @Autowired
    private LendOrderMapper lendOrderMapper;

    @Autowired
    private LendOrderExtMapper lendOrderExtMapper;

    @Autowired
    private CouponFrontDelegator couponFrontDelegator;

    @Autowired
    private List<ILendResultService> lendResultServiceList;

    @Autowired
    private LoanCoreDelegator loanCoreDelegator;

    /*
     * 根据渠道交易号和channel查询借款订单
     * */
    @Override
    public LendOrder queryBySerialAndChannel(String serial, String channel) {
        return lendOrderWrapMapper.queryBySerialAndChannel(serial, channel);
    }

    /*
     * 根据订单号和channel查询借款订单
     * */
    @Override
    public LendOrder queryByOrderNoAndChannel(String orderNo, String channel) {
        return lendOrderWrapMapper.queryByOrderNoAndChannel(orderNo, channel);
    }

    @Override
    public LendOrder queryByOrderNo(String orderNo) {
        return lendOrderWrapMapper.queryByOrderNo(orderNo);
    }

    @Override
    public List<LendOrder> queryLendingOrdersByUid(String uid) {
        return lendOrderWrapMapper.queryLendingOrdersByUid(uid);
    }

    @Override
    public List<LendOrder> findAllByLendingOrderASC(String uid, String channel) {
        return lendOrderWrapMapper.findAllByLendingOrderASC(uid, channel);
    }

    @Override
    public List<LendOrder> findProcessingOrder(String uid, String channel) {
        return lendOrderWrapMapper.findProcessingOrder(uid, channel);
    }

    @Override
    public LendOrderExt queryExtBySerialAndChannel(String serial, String channel) {
        return lendOrderExtWrapMapper.queryExtBySerialAndChannel(serial, channel);
    }

    @Override
    public LendOrderExt queryExtByChannelEquityOrderNoAndChannel(String channelEquityOrderNo, String channel) {
        return lendOrderExtWrapMapper.queryExtByChannelEquityOrderNoAndChannel(channelEquityOrderNo, channel);
    }

    @Override
    public LendOrderExt queryExtByEquityOrderNo(String equityOrderNo) {
        return lendOrderExtWrapMapper.queryExtByEquityOrderNo(equityOrderNo);
    }

    /*
     * 保存借款提交记录
     * */
    @Override
    public void saveLendOrder(LendOrder lendOrder) {
        lendOrderWrapMapper.insertSelective(lendOrder);
    }

    @Override
    public void saveOrUpdateById(LendOrder lendOrder) {
        if (lendOrder.getId() == null) {
            this.saveLendOrder(lendOrder);
        } else lendOrderWrapMapper.updateByPrimaryKeySelective(lendOrder);
    }

    /*
     * 根据渠道交易号和channel更新借款订单号和状态
     * */
    @Override
    public void updateOrderNoAndStatusBySerialAndChannel(String serial, String channel, String orderNo, String status) {
        lendOrderWrapMapper.updateOrderNoAndStatusBySerialAndChannel(serial, channel, orderNo, status);
    }

    @Override
    public void updateOrderNoAndStatusBySerialAndChannel(String serial, String channel, String orderNo, String status, String auditStatus) {
        lendOrderWrapMapper.updateOrderNoAndStatusAndAuditStatusBySerialAndChannel(serial, channel, orderNo, status, auditStatus);
    }

    /*
     * 根据渠道交易号和channel更新借款订单状态和错误信息
     * */
    @Override
    public void updateStatusAndMessageBySerialAndChannel(String serial, String channel, String status, String message) {
        lendOrderWrapMapper.updateStatusAndMessageBySerialAndChannel(serial, channel, status, message);
    }

    @Override
    public void updateStatusAndMessageBySerialAndChannel(String serial, String channel, String status, String auditStatus, String message) {
        lendOrderWrapMapper.updateStatusAndAuditStatusAndMessageBySerialAndChannel(serial, channel, status, auditStatus, message);
    }


    @Override
    public void updateStatusAndMessageByOrderNo(String orderNo, String status, String message) {
        lendOrderWrapMapper.updateStatusAndMessageByOrderNo(orderNo, status, message);
    }

    @Override
    public void payOffByOrderNo(String orderNo, Date payOffTime) {
        lendOrderWrapMapper.payOffByOrderNo(orderNo, payOffTime);
    }

    @Override
    public void overdueOrder(String orderNo) {
        lendOrderWrapMapper.overdueOrderNo(orderNo);
    }


    /**
     * 根据uid，channel，借款金额和期数获取中台用户轻重资产，然后获取借款路由信息
     */
    @Override
    public LendRouteV3Resp getLendRoute(LendRouteV3BO lendRouteV3BO) {
        String uid = lendRouteV3BO.getUid();
        String channel = lendRouteV3BO.getChannel();
        Integer lendAmount = lendRouteV3BO.getLendAmount();
        Integer stage = lendRouteV3BO.getStage();
        String couponId = lendRouteV3BO.getCouponId();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        /////20211201 候俊给出结论 API_AESST资产不存在轻资产
        AccountStatusEnum accountStatusEnum = AccountStatusEnum.HEAVY_ASSET; // 重资产
        Map<String, String> lendRouteReq = new HashMap<>();
        lendRouteReq.put("uid", uid);
        lendRouteReq.put("bizType", channelConfig.getChannelBaseConfig().getBusinessType());
        lendRouteReq.put("lendSource", channelConfig.getLendConfig().getLendSource());
        if (lendAmount != null) {
            lendRouteReq.put("lendAmount", lendAmount.toString());
        }
        if (stage != null) {
            lendRouteReq.put("stage", stage.toString());
        }
        //// 侯俊20210827要求调用LE系统接口添加‘productCd’字段
        // 借款产品
        if (StringUtils.isNotBlank(channelConfig.getLendConfig().getLendProduct())) {
            lendRouteReq.put("productCd", channelConfig.getLendConfig().getLendProduct());
        }
        //目前除了老渠道头条是随借随还，其他都是分期还款
        lendRouteReq.put("repayType", RepayTypeEnum.PLAN_REPAY.name());
        String bizSerial = this.refreshLendBizSerial(channel, uid, false);
        final boolean randomRefreshLendBizSerial = configsUtil.commonInGray(CommonGraySwitch.RANDOM_REFRESH_LEND_BIZ_SERIAL, channel, uid);
        if (randomRefreshLendBizSerial) {
            lendRouteV3BO.setRouteBizSerial(bizSerial);
        }
        lendRouteReq.put("bizSerial", bizSerial);
        lendRouteReq.put("assetType", accountStatusEnum == AccountStatusEnum.LIGHT_ASSET ? "LIGHT" : "HEAVY");
        lendRouteReq.put("couponId", couponId);
        if (Indicator.isTrue(lendRouteV3BO.getChooseEquityLend())) {
            lendRouteReq.put("supportEquity", Boolean.TRUE.toString());
        }
        LendRouteV3Resp lendRouteV3Resp;
        try {
            lendRouteV3Resp = lendEngineRouteFeignClient.lendRoute(lendRouteReq);
        } catch (Exception e) {
            logger.error("获取用户资方路由信息出现异常：", e);
            throw new ServiceException(ChannelBusinessErrorEnum.USER_LEND_ROUTE_ERROR.getCode(), ChannelBusinessErrorEnum.USER_LEND_ROUTE_ERROR.getMsg());
        }

        if (lendRouteV3Resp == null || lendRouteV3Resp.getRespCode() != 200) {
            if (lendRouteV3Resp == null) {
                throw new ServiceException(ChannelBusinessErrorEnum.USER_LEND_ROUTE_ERROR.getCode(), ChannelBusinessErrorEnum.USER_LEND_ROUTE_ERROR.getMsg());
            }
            // 22000:无击中列表,不可借款
            if (22000 == lendRouteV3Resp.getRespCode()) {
                LendRouteV3Resp lendRouteV3Resp2;
                try {
                    lendRouteReq.remove("lendAmount");
                    lendRouteReq.remove("stage");
                    lendRouteV3Resp2 = lendEngineRouteFeignClient.lendRoute(lendRouteReq);
                } catch (Exception e) {
                    logger.warn("获取用户资方路由信息出现异常2：", e);
                    throw new ServiceException(ChannelBusinessErrorEnum.USER_LEND_ROUTE_ERROR.getCode(), ChannelBusinessErrorEnum.USER_LEND_ROUTE_ERROR.getMsg());
                }
                if (null == lendRouteV3Resp2 || lendRouteV3Resp2.getRespCode() != 200) {
                    throw new ServiceException(ChannelBusinessErrorEnum.USER_LEND_ROUTE_ERROR.getCode(), lendRouteV3Resp2 != null ? lendRouteV3Resp2.getRespMsg() : ChannelBusinessErrorEnum.USER_LEND_ROUTE_ERROR.getMsg());
                }
                if (null != lendAmount && null != lendRouteV3Resp2.getMaxLend() && lendAmount > lendRouteV3Resp2.getMaxLend()) {
                    throw new ServiceException(ChannelBusinessErrorEnum.NOT_SUPPORT_AMOUNT.getCode(), String.format(configsUtil.getMsgByScene(VcodeTemplateEnum.LEND.name(), "choose_amount_msg"), lendRouteV3Resp2.getMaxLend() / 100));
                }
                //校验期数
                this.lendRouteCheckStage(lendRouteV3Resp2, stage, channel);
                //若 检验通过,说明用户提交金额与期数符合。直接返回对应话术
                throw new ServiceException(ChannelBusinessErrorEnum.USER_LEND_ROUTE_NOT_FIND.getCode(), configsUtil.getMsgByScene(VcodeTemplateEnum.LEND.name(), "no_match_msg"));
            } else if (21000 == lendRouteV3Resp.getRespCode()) {
                //21000:资方准入过滤结果为空
                throw new ServiceException(ChannelBusinessErrorEnum.USER_LEND_ROUTE_NOT_FIND.getCode(), configsUtil.getMsgByScene(VcodeTemplateEnum.LEND.name(), "no_match_msg"));
            } else {
                throw new ServiceException(ChannelBusinessErrorEnum.USER_LEND_ROUTE_ERROR.getCode(), lendRouteV3Resp.getRespMsg());
            }
        }
        return lendRouteV3Resp;
    }

    @Override
    public LendRouteOutBo getLendRoute(String uid, String channel, Integer lendAmount, Integer stage, String busType, String leafNodeChannel, String couponId, Indicator chooseEquityLend) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);

        LendRouteOutBo lendRouteOutBo = new LendRouteOutBo();
        lendRouteOutBo.setUid(uid);
        LendRouteV3Resp lendRouteV3 = null;
        if (StringUtils.isBlank(busType) || ApiBusinessTypeEnum.API_ASSET.name().equals(busType) ||
                ApiBusinessTypeEnum.CASH.name().equals(busType)) {
            String availableCouponId = this.availableCouponFilter(channel, uid, lendAmount, stage, couponId);
            LendRouteV3BO lendRouteV3BO = LendRouteV3BO.assembleLendRouteV3BO(uid, channel, lendAmount, stage, availableCouponId, chooseEquityLend);
            lendRouteV3 = this.getLendRoute(lendRouteV3BO);
            lendRouteOutBo.setRouteBizSerial(lendRouteV3BO.getRouteBizSerial());
            if (lendRouteV3 != null) {
                availableCouponId = this.availableCouponFilter(channel, uid, lendAmount, stage, couponId, lendRouteV3.getAssetBank(), lendRouteV3.getAssetProductId());
                lendRouteOutBo.setCouponId(availableCouponId);
            }
        } else {
            LightLendRouteReq lightLendReq = new LightLendRouteReq();
            lightLendReq.setUid(uid);
            lightLendReq.setLendSource(channelConfig.getLendConfig().getLendSource());
            lightLendReq.setBizType(busType);
            lightLendReq.setAssetType("LIGHT");
            lightLendReq.setBizSerial(this.refreshLendBizSerial(channel, uid, false));
            lendRouteV3 = lendEngineRouteFeignClient.lendRoute(lightLendReq);
        }
        if (lendRouteV3 == null)
            throw new ServiceException(ChannelBusinessErrorEnum.USER_LEND_ROUTE_NOT_FIND.getCode(),
                    configsUtil.getMsgByScene(VcodeTemplateEnum.LEND.name(), "no_match_msg"));

        lendRouteOutBo.setAssetBank(lendRouteV3.getAssetBank());
        lendRouteOutBo.setAssetProductId(lendRouteV3.getAssetProductId());
        lendRouteOutBo.setFundLendMode(lendRouteV3.getFundLendMode());
        Boolean canUseEquity = lendRouteV3.getCanUseEquity();
        if (canUseEquity != null && canUseEquity) {
            lendRouteOutBo.setCanUseEquity(Indicator.Y);
        } else {
            lendRouteOutBo.setCanUseEquity(Indicator.N);
            if (Indicator.isTrue(chooseEquityLend)) {
                logger.info("channel[{}]用户[{}]le路由用户无权益资方", channel, uid);
            }
        }
        if (ApiBusinessTypeEnum.API_LIGHT.name().equals(busType)) {
            lendRouteOutBo.setLendAccountType(ApiBusinessTypeEnum.API_LIGHT.name());
            lendRouteOutBo.setLoanAllow(lendRouteV3.getLoanAllow());
            String filterKey = StringUtils.defaultIfBlank(leafNodeChannel, lendRouteV3.getAssetBank());
            List<BankInfoBo> bankInfos = lendRouteV3.getBanksInfo().stream()
                    .filter(banksinfo -> filterKey.equals(banksinfo.getBank()) && banksinfo.isEnable())
                    .collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(bankInfos)) {
                BankInfoBo bankInfo = bankInfos.get(0);
                lendRouteOutBo.setAssetBank(bankInfo.getBank());//轻资产需要根据入参 leafNodeChannel 字段过滤
                lendRouteOutBo.setAssetProductId(bankInfo.getAssetId());//轻资产需要根据入参 leafNodeChannel 字段过滤
                lendRouteOutBo.setMaxLend(bankInfo.getAvailableLimit());
                lendRouteOutBo.setAvailableLimit(bankInfo.getAvailableLimit());
                lendRouteOutBo.setMinLend(bankInfo.getMinLoanAmount());
                for (StageBoV3 stageBov3 : bankInfo.getStageBos()) {
                    StageBo stageBo = new StageBo();
                    BeanUtils.copyProperties(stageBov3, stageBo);
                    if (stageBo.isEnable()) {
                        lendRouteOutBo.getStageList().add(stageBo);
                    }
                }
            }
            lendRouteOutBo.setResultNo(lendRouteV3.getResultNo());
            lendRouteOutBo.setBanksInfo(JSON.parseArray(JSON.toJSONString(lendRouteV3.getBanksInfo()), AssetBankBo.class));
        } else {
            lendRouteOutBo.setLendAccountType(ApiBusinessTypeEnum.API_ASSET.name());
            if (StringUtils.isNotBlank(busType))
                lendRouteOutBo.setLendAccountType(ApiBusinessTypeEnum.valueOf(busType).name());
            lendRouteOutBo.setMaxLend(lendRouteV3.getMaxLend());
            ////轻资产有可用额度,重资产取MaxLend额度
            lendRouteOutBo.setAvailableLimit(lendRouteV3.getMaxLend());
            lendRouteOutBo.setMinLend(lendRouteV3.getMinLend());
            for (StageBoV3 stageBov3 : lendRouteV3.getStageList()) {
                StageBo stageBo = new StageBo();
                BeanUtils.copyProperties(stageBov3, stageBo);
                if (stageBo.isEnable()) {
                    lendRouteOutBo.getStageList().add(stageBo);
                }
            }
        }
        ///// 倒序排序
        if (CollectionUtils.isNotEmpty(lendRouteOutBo.getStageList())) {
            //如果传递了期数，根据期数过滤取最大最小可借，没传期数取最大一期
            List<StageBo> stageList = null;
            if (stage != null) {
                stageList = lendRouteOutBo.getStageList().stream().filter(stageBo -> {
                    return stage.equals(stageBo.getStage());
                }).collect(Collectors.toList());
            }
            if (stage == null || CollectionUtils.isEmpty(stageList)) {
                stageList = lendRouteOutBo.getStageList().stream()
                        .sorted(Comparator.comparing(StageBo::getStage)
                                .reversed()).collect(Collectors.toList());
            }
            StageBo maxStageBo = stageList.get(0);
            Integer maxLend = (stage == null) ? lendRouteOutBo.getAvailableLimit()
                    : maxStageBo.getMax();
            lendRouteOutBo.setMaxLend(maxLend);
            lendRouteOutBo.setMinLend(maxStageBo.getMin());
            //需要返回路由出来的所有期数
            lendRouteOutBo.setStageList(lendRouteOutBo.getStageList());
        }
        logger.info("借款路由结果:{}", JSON.toJSON(lendRouteOutBo));
        return lendRouteOutBo;
    }

    /*
     * 根据借款结果消息处理的订单和扩展信息
     * */
    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public LendOrder dealLendResult(LendResultRabbitMqRequest lendResultMsg) {
        LendOrderExt lendOrderExt;
        if (StringUtils.isNotBlank(lendResultMsg.getInnerSerial())) {
            //借款异步提交失败超过最大次数根据innerSerial获取记录
            lendOrderExt = lendOrderExtWrapMapper.queryExtByInnerSerial(lendResultMsg.getInnerSerial());
        } else {
            lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(lendResultMsg.getOrderNo());
        }
        //如果返回的firstOrderNo和orderNo不一样，那么发生了订单重建，需要更新translog的orderNo和firstOrderNo
        if (lendOrderExt == null && !lendResultMsg.getOrderNo().equals(lendResultMsg.getFirstOrderNo())) {
            //根据第一次生成的订单号获取订单扩展信息
            lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(lendResultMsg.getFirstOrderNo());
        }
        if (null == lendOrderExt) {
            logger.warn("API用户:{}在还呗APP借款，订单号为：{}", lendResultMsg.getUid(), lendResultMsg.getOrderNo());
            HttpReqContextLocal.getArgs().put("lendOrderExtIsNull", true);
            return null;
        }
        //如果订单已经处理完毕返回null，上次不在处理放款结果消息
        if (LendOrderExtStatusEnum.SUCCESS.name().equals(lendOrderExt.getStatus()) || LendOrderExtStatusEnum.FAIL.name().equals(lendOrderExt.getStatus())) {
            //处理完毕有退汇时需要继续更新状态
            if(!Constants.FAIL_MSG_REMITTANCE.equals(lendResultMsg.getFailedReason())){
                logger.warn("用户:{}，订单号：{}借款订单已经处理完毕不再重复处理", lendResultMsg.getUid(), lendResultMsg.getOrderNo());
                return null;
            }
        }
        LendStatusCode lendStatus = lendResultMsg.getLendStatus();
        String lendOrderStatus = null,
                lendOrderExtStatus = null, lendOrderMsg = null;
        Date lentTime = null;
        switch (lendStatus) {
            case rejected:
                lendOrderStatus = LendOrderStatusEnum.LEND_FAIL.name();
                lendOrderExtStatus = LendOrderExtStatusEnum.FAIL.name();
                lendOrderMsg = lendResultMsg.getFailedReason();
                break;
            case lent:
                lendOrderStatus = LendOrderStatusEnum.LEND_SUCCESS.name();
                lendOrderExtStatus = LendOrderExtStatusEnum.SUCCESS.name();
                lendOrderMsg = LendStatusCode.lent.getCaption();
                lentTime = lendResultMsg.getLendResultTime();
                break;
            case lendFailed:
                lendOrderStatus = LendOrderStatusEnum.LEND_FAIL.name();
                lendOrderExtStatus = LendOrderExtStatusEnum.FAIL.name();
                lendOrderMsg = lendResultMsg.getFailedReason();
                break;
            default:
                logger.warn("借款结果消息依然是处理中： " + JSONObject.toJSON(lendResultMsg));
                break;
        }
        String extInfo = StringUtils.defaultIfBlank(lendOrderExt.getExtInfo(), "{}");
        if (StringUtils.isNotBlank(lendResultMsg.getFailedReason())) {
            JSONObject jsonObjEXTinfo = JSON.parseObject(extInfo);
            jsonObjEXTinfo.put("failedReason", lendResultMsg.getFailedReason());
            extInfo = jsonObjEXTinfo.toJSONString();
        }
        //更新订单扩展信息的orderNo，firstOrderNo和状态
        lendOrderExtWrapMapper.updateOrderNoAndFirstOrderNoAndStatusAndmsgAndextInfAndBankAndAssetIdByInerSerial(lendOrderExt.getInnerSerial(), lendResultMsg.getOrderNo(), lendResultMsg.getFirstOrderNo(), lendOrderExtStatus,
                lendOrderMsg, extInfo, lendResultMsg.getAssetBank(), lendResultMsg.getAssetProductId());
        //更新订单信息的orderNo和状态
        //同时刷新放款时间
        lendOrderWrapMapper.updateOrderNoAndLoanStatusAndMsgByChannelAndSerial(lendOrderExt.getSerial(), lendOrderExt.getChannel(), lendResultMsg.getOrderNo(), lendOrderStatus,
                lendOrderMsg, lentTime);
        return lendOrderWrapMapper.queryBySerialAndChannel(lendOrderExt.getSerial(), lendOrderExt.getChannel());

    }


    @Override
    public String refreshLendBizSerial(String channel, String uid, boolean isDel) {
        final boolean randomRefreshLendBizSerial = configsUtil.commonInGray(CommonGraySwitch.RANDOM_REFRESH_LEND_BIZ_SERIAL, channel, uid);
        if (randomRefreshLendBizSerial) {
            return UUID.randomUUID().toString();
        }
        long beginTime = System.currentTimeMillis();
        Map<String, Long> logMap = new HashMap<>();
        DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate)
                redisClientService.getRedisOps();
        HashOperations<String, String, String> hashOper = redisTemp.opsForHash();
        String hashKeyFiled = CharSequenceUtil.format("{}_{}", channel, uid);
        if (isDel) {
            long beginDelete = System.currentTimeMillis();
            hashOper.delete(REDIS_KEY_HASH, hashKeyFiled);
            logMap.put("delete", System.currentTimeMillis() - beginDelete);
            return null;
        }
        long beginget = System.currentTimeMillis();
        String valu = hashOper.get(REDIS_KEY_HASH, hashKeyFiled);
        logMap.put("get", System.currentTimeMillis() - beginget);
        if (StringUtils.isBlank(valu)) {
            valu = UUID.randomUUID().toString();
            long beginput = System.currentTimeMillis();
            hashOper.put(REDIS_KEY_HASH, hashKeyFiled, valu);
            logMap.put("put", System.currentTimeMillis() - beginput);
        }
        logMap.put("total", System.currentTimeMillis() - beginTime);
        String cosLog = StrUtil.format("totCos:{total},delCos:{delete},getCos:{get},putCos:{put}", logMap);
        logger.info(cosLog);
        return valu;
    }

    @Override
    public void lendRouteCheckStage(LendRouteV3Resp lendRouteV3Resp, Integer stage, String channel) {
        List<Integer> enableList = Lists.newArrayList();
        List<Integer> defaultEnableList = Lists.newArrayList();
        List<StageBoV3> stageBos = lendRouteV3Resp.getStageList();
        for (StageBoV3 stageBo : stageBos) {
            if (stageBo.isEnable()) {
                enableList.add(stageBo.getStage());
                if (stageBo.isDefaultStage()) {
                    defaultEnableList.add(stageBo.getStage());
                }
            }
        }

        if (stage == null || !enableList.contains(stage)) {
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
            //支持的期数
            List<Integer> channelDefaultStages = channelConfig.getLendConfig().getStageList();
            List<Integer> defaultEnableStages = new ArrayList<>();
            for (Integer defaultEnableStage : defaultEnableList) {
                if (channelDefaultStages.contains(defaultEnableStage)) {
                    defaultEnableStages.add(defaultEnableStage);
                }
            }
            if (!CollectionUtils.isEmpty(defaultEnableStages)) {
                throw new ServiceException(ChannelBusinessErrorEnum.NOT_SUPPORT_STAGE.getCode(), String.format(configsUtil.getMsgByScene(VcodeTemplateEnum.LEND.name(), "choose_stage_msg"), defaultEnableStages));
            }

            List<Integer> enableStages = new ArrayList<>();
            for (Integer enableStage : enableList) {
                if (channelDefaultStages.contains(enableStage)) {
                    enableStages.add(enableStage);
                }
            }
            if (!CollectionUtils.isEmpty(enableStages)) {
                throw new ServiceException(ChannelBusinessErrorEnum.NOT_SUPPORT_STAGE.getCode(), String.format(configsUtil.getMsgByScene(VcodeTemplateEnum.LEND.name(), "choose_stage_msg"), enableStages));
            }
            throw new ServiceException(ChannelBusinessErrorEnum.NOT_SUPPORT_STAGE.getCode(), configsUtil.getMsgByScene(VcodeTemplateEnum.LEND.name(), "no_match_msg"));
        }
    }

    @Override
    public void lendRouteCheckStageV2(LendRouteOutBo lendRouteOutBo, Integer stage, String channel) {
        List<Integer> enableList = Lists.newArrayList();
        List<Integer> defaultEnableList = Lists.newArrayList();
        List<StageBo> stageBos = lendRouteOutBo.getStageList();
        for (StageBo stageBo : stageBos) {
            if (stageBo.isEnable()) {
                enableList.add(stageBo.getStage());
                if (stageBo.isDefaultStage()) {
                    defaultEnableList.add(stageBo.getStage());
                }
            }
        }

        if (stage == null || !enableList.contains(stage)) {
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
            //支持的期数
            List<Integer> channelDefaultStages = channelConfig.getLendConfig().getStageList();
            List<Integer> defaultEnableStages = new ArrayList<>();
            for (Integer defaultEnableStage : defaultEnableList) {
                if (channelDefaultStages.contains(defaultEnableStage)) {
                    defaultEnableStages.add(defaultEnableStage);
                }
            }
            if (!CollectionUtils.isEmpty(defaultEnableStages)) {
                throw new ServiceException(ChannelBusinessErrorEnum.NOT_SUPPORT_STAGE.getCode(), String.format(configsUtil.getMsgByScene(VcodeTemplateEnum.LEND.name(), "choose_stage_msg"), defaultEnableStages));
            }

            List<Integer> enableStages = new ArrayList<>();
            for (Integer enableStage : enableList) {
                if (channelDefaultStages.contains(enableStage)) {
                    enableStages.add(enableStage);
                }
            }
            if (!CollectionUtils.isEmpty(enableStages)) {
                throw new ServiceException(ChannelBusinessErrorEnum.NOT_SUPPORT_STAGE.getCode(), String.format(configsUtil.getMsgByScene(VcodeTemplateEnum.LEND.name(), "choose_stage_msg"), enableStages));
            }
            throw new ServiceException(ChannelBusinessErrorEnum.NOT_SUPPORT_STAGE.getCode(), configsUtil.getMsgByScene(VcodeTemplateEnum.LEND.name(), "no_match_msg"));
        }
    }

    @Override
    public void saveOrUpdateExtById(LendOrderExt lendOrderExt) {
        if (Objects.isNull(lendOrderExt.getId())) {
            lendOrderExtWrapMapper.insertSelective(lendOrderExt);
        } else {
            lendOrderExtWrapMapper.updateByPrimaryKey(lendOrderExt);
        }
    }

    @Override
    public List<LendOrderExt> queryLendOrderExtsByOrderNos(List<String> orderNos) {
        return lendOrderExtMapper.queryByOrderNos(orderNos);
    }

    @Override
    public List<LendOrderExt> queryLendOrderExts(String channel, String status, Date startTime, Date endTime, Long startId, Integer limits) {
        return lendOrderExtMapper.queryLendOrderExts(channel, status, startTime, endTime, startId, limits);
    }

    /**
     * 校验优惠券是否可用(无资方)
     *
     * @param channel     渠道
     * @param uid         用户id
     * @param transAmount 交易金额
     * @param transStage  交易期数
     * @return
     */
    private String availableCouponFilter(String channel, String uid, Integer transAmount, Integer transStage, String couponId) {
        if (StringUtils.isBlank(couponId)) {
            return null;
        }
        return this.availableCoupon(channel, uid, transAmount, transStage, null, null, couponId);
    }

    /**
     * 校验优惠券是否可用(有资方)
     *
     * @param channel        渠道
     * @param uid            用户id
     * @param transAmount    交易金额
     * @param transStage     交易期数
     * @param assetBank      资金方
     * @param assetProductId 资金方产品
     * @return
     */
    private String availableCouponFilter(String channel, String uid, Integer transAmount, Integer transStage, String couponId, String assetBank, String assetProductId) {
        if (StringUtils.isAnyBlank(couponId, assetBank, assetProductId)) {
            return null;
        }
        return this.availableCoupon(channel, uid, transAmount, transStage, assetBank, assetProductId, couponId);
    }

    /**
     * 校验优惠券是否可用
     *
     * @param channel        渠道
     * @param uid            用户id
     * @param transAmount    交易金额
     * @param transStage     交易期数
     * @param assetBank      资金方
     * @param assetProductId 资金方产品
     * @return
     */
    private String availableCoupon(String channel, String uid, Integer transAmount, Integer transStage, String assetBank, String assetProductId, String couponId) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        CouponFilterReq couponFilterReq = new CouponFilterReq();
        couponFilterReq.setUid(uid);
        couponFilterReq.setType(channelConfig.getLendConfig().getSupportCouponTypes());
        couponFilterReq.setBusinessType(channelConfig.getChannelBaseConfig().getBusinessType());
        couponFilterReq.setBizType(CommonConsts.API_COUPON_FRONT_BIZ_TYPE);
        couponFilterReq.setTransAmount(transAmount);
        couponFilterReq.setTransStage(transStage);
        couponFilterReq.setAssetBank(assetBank);
        couponFilterReq.setAssetProductId(assetProductId);
        couponFilterReq.setMaxAmount(transAmount);
        if (StringUtils.isNotBlank(channelConfig.getLendConfig().getLendProduct())) {
            couponFilterReq.setProductCd(channelConfig.getLendConfig().getLendProduct());
        }
        couponFilterReq.setRepaymentWayType(RepayTypeEnum.PLAN_REPAY.name());
        final List<CouponInfoVo> couponInfoVos = couponFrontDelegator.availableCoupons(couponFilterReq);
        if (CollectionUtils.isNotEmpty(couponInfoVos)) {
            final CouponInfoVo couponInfoVo = couponInfoVos.stream()
                    .filter(vo -> vo.getCouponId().equals(couponId))
                    .findFirst().orElse(null);
            if (couponInfoVo != null && Boolean.TRUE.equals(couponInfoVo.getEffective())) {
                return couponInfoVo.getCouponId();
            }
        }
        logger.warn("couponId {} not available", couponId);
        return null;
    }

    @Override
    public PageInfo<LendOrder> queryPageListByCuidAndChannel(String cuid, String channel, List<String> statusList, Integer page, Integer pageSize) {
        PageMethod.startPage(page, pageSize);
        List<LendOrder> list = lendOrderWrapMapper.queryListByCuidAndChannelAndStatus(cuid, channel, CollectionUtils.isEmpty(statusList) ? null : statusList);
        return new PageInfo<>(list);
    }

    /**
     * 根据用户ID、渠道和状态查询借书订单列表。
     *
     * 本方法通过调用lendOrderWrapMapper的queryListByCuidAndChannelAndStatus方法，
     * 来查询指定用户ID、渠道和状态下的借书订单列表。如果状态列表为空，
     * 则会查询所有状态的订单。这种方法的设计允许灵活地根据不同的条件组合来查询订单，
     * 以便提供更个性化的服务或进行特定的订单管理操作。
     *
     * @param cuid 用户ID，用于指定查询哪个用户的借书订单。
     * @param channel 渠道标识，用于指定订单来源的渠道，例如网页、APP等。
     * @param statusList 订单的状态列表，用于筛选特定状态的订单。如果为空，则查询所有状态的订单。
     * @return 返回一个借书订单列表，这些订单符合指定的用户ID、渠道和状态条件。
     */
    @Override
    public List<LendOrder> queryListByCuidAndChannel(String cuid, String channel, List<String> statusList) {
        // 根据cuid, channel和statusList查询借书订单列表。如果statusList为空，则不传入statusList参数。
        return lendOrderWrapMapper.queryListByCuidAndChannelAndStatus(cuid, channel, CollectionUtils.isEmpty(statusList) ? null : statusList);
    }


    @Override
    public List<LendOrder> queryUnPayOffOrdersByCuidAndChannel(String cuid, String channel) {
        return lendOrderWrapMapper.queryUnPayOffOrdersByCuidAndChannel(cuid, channel);
    }

    @Override
    public List<LendOrder> queryLendSuccessOrdersByCuidAndChannel(String cuid, String channel) {
        return lendOrderWrapMapper.queryLendSuccessOrdersByCuidAndChannel(cuid, channel);
    }

    @Override
    public void handleLendOrderAndExtSubmitFail(String serial, String channel, String message, String innerSerial, String extInfo) {
        updateStatusAndMessageBySerialAndChannel(serial, channel, LendOrderStatusEnum.SUBMIT_FAIL.name(), LendAuditStatusEnum.REJECTED.getCode(), message);

        // 更新 bus_lend_order_ext
        lendOrderExtWrapMapper.updateStatusAndMessageAndExtInfoByInnerSerial(innerSerial, LendOrderExtStatusEnum.FAIL.name(), innerSerial, extInfo);
    }

    @Override
    public void lendAuditResultNotify(String serial, String channel) {
        ILendResultService iLendResultService = getILendResultService(channel);
        if (Objects.isNull(iLendResultService)) {
            return;
        }
        iLendResultService.lendAuditResultNotify(serial, channel);
    }

    private ILendResultService getILendResultService(String channel) {
        for (int i = 0; (lendResultServiceList != null
                && i < lendResultServiceList.size()); i++) {
            if (channel.equals(lendResultServiceList.get(i).getCreditChannel())) {
                return lendResultServiceList.get(i);
            }
        }
        return null;
    }

    /**
     * 根据用户ID、渠道、状态和序列号查询借款订单的分页列表。
     *
     * @param serials    序列号列表，用于精确查询借款订单。
     * @param cuid       用户ID，用于查询指定用户的借款订单。
     * @param channel    渠道标识，用于查询指定渠道的借款订单。
     * @param statusList 借款订单的状态列表，用于查询指定状态的借款订单。
     * @param page       当前页码，用于分页查询。
     * @param pageSize   每页显示的记录数，用于分页查询。
     * @return 返回借款订单的分页信息。
     */
    @Override
    public PageInfo<LendOrder> queryPageListByCuidAndChannel(List<String> serials, String cuid, String channel, List<String> statusList, Integer page, Integer pageSize) {
        // 初始化分页信息
        PageMethod.startPage(page, pageSize);
        // 根据用户ID、渠道、状态和序列号查询借款订单列表
        // 如果状态列表或序列号列表为空，则查询所有状态或序列号的借款订单
        List<LendOrder> list = lendOrderWrapMapper.queryListByCuidAndChannelAndStatusAndSerials(cuid, channel,
                CollectionUtils.isEmpty(statusList) ? null : statusList, CollectionUtils.isEmpty(serials) ? null : serials);
        // 返回借款订单的分页信息
        return new PageInfo<>(list);
    }


    /**
     * 根据用户ID、序列号、状态列表和渠道查询借款订单。
     *
     * 此方法旨在通过用户的唯一标识符、一系列序列号、订单状态和渠道信息，
     * 来精确查询用户的借款订单。它允许不传入序列号或状态列表，
     * 在这种情况下，查询将不基于这些参数进行过滤。
     *
     * @param cuid 用户的唯一标识符，用于定位订单的归属。
     * @param serials 序列号列表，用于进一步筛选订单。
     *                如果为空或null，则不基于序列号进行筛选。
     * @param statusList 订单状态列表，用于筛选特定状态的订单。
     *                   如果为空或null，则不基于状态进行筛选。
     * @param channel 渠道标识，用于区分不同来源的订单。
     * @return 返回匹配查询条件的借款订单列表。
     */
    @Override
    public List<LendOrder> queryBySerialsAndStatusAndChannel(String cuid, List<String> serials, List<String> statusList, String channel) {
        // 调用底层Mapper方法进行查询，动态地根据参数是否存在来决定查询条件，
        // 通过这种方式来优化查询效率，避免不必要的查询条件。
        return lendOrderWrapMapper.queryListByCuidAndChannelAndStatusAndSerials(cuid, channel,
                CollectionUtils.isNotEmpty(statusList) ? statusList : null,
                CollectionUtils.isNotEmpty(serials) ? serials : null);
    }

    /**
     * 重建订单
     * 以下场景忽略
     * 1.重建订单已存在,跳过
     * 2.核心还未重建,跳过
     * 3.原始订单不存在,跳过
     *
     * @param orderRebuildBO 重建订单对象
     */
    @Override
    public void rebuildOrder(OrderRebuildBO orderRebuildBO) {
        final String rebuildOrderNo = orderRebuildBO.getRebuildOrderNo();
        LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNo(rebuildOrderNo);
        if (lendOrder != null) {
            logger.warn("{} 重建订单已存在,跳过", rebuildOrderNo);
            return;
        }

        final String originOrderNo = orderRebuildBO.getOriginOrderNo();
        LendOrder originLendOrder = lendOrderWrapMapper.queryByOrderNo(originOrderNo);
        if (originLendOrder == null) {
            logger.warn("{} 原始订单不存在,跳过", originOrderNo);
            return;
        }
        // 查询核心订单明细
        final LoanInfoNewItemFeignV2 loanInfo = loanCoreDelegator.tnqBill(originLendOrder.getUid(), rebuildOrderNo, false);
        if (loanInfo == null) {
            logger.warn("{} 核心还未重建,跳过", rebuildOrderNo);
            return;
        }


        // 新增lendOrder
        lendOrder = new LendOrder();
        lendOrder.setSerial(orderRebuildBO.getChannelLoanSerial());
        lendOrder.setChannel(loanInfo.getChannel());
        lendOrder.setCuid(originLendOrder.getCuid());
        lendOrder.setUid(loanInfo.getUid());
        lendOrder.setOrderNo(loanInfo.getBillNo());
        lendOrder.setAmount(Long.valueOf(loanInfo.getLoanPrin()));
        lendOrder.setStage(loanInfo.getLoanTerm());
        lendOrder.setPurpose(originLendOrder.getPurpose());
        lendOrder.setLoanStatus(originLendOrder.getLoanStatus());
        lendOrder.setAuditStatus(originLendOrder.getAuditStatus());
        lendOrder.setMessage(originLendOrder.getMessage());
        lendOrder.setBankCardNo(originLendOrder.getBankCardNo());
        lendOrder.setBankName(originLendOrder.getBankName());
        lendOrder.setLendDate(originLendOrder.getLendDate());
        lendOrder.setLentTime(loanInfo.getCreatedAt());
        lendOrder.setPayOffTime(loanInfo.getPaidOutDate());
        lendOrder.setVcode(originLendOrder.getVcode());
        lendOrder.setExtInfo(originLendOrder.getExtInfo());
        lendOrder.setCode(originLendOrder.getCode());
        this.saveLendOrder(lendOrder);

        // 新增lendOrderExt
        final LendOrderExt originLendOrderExt = this.queryExtBySerialAndChannel(originLendOrder.getSerial(), originLendOrder.getChannel());
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setSerial(lendOrder.getSerial());
        lendOrderExt.setChannel(lendOrder.getChannel());
        lendOrderExt.setUid(lendOrder.getUid());
        lendOrderExt.setInnerSerial(loanInfo.getExBizOrderId());
        lendOrderExt.setFirstOrderNo(lendOrder.getOrderNo());
        lendOrderExt.setBusinessType(loanInfo.getBusinessType());
        lendOrderExt.setBank(loanInfo.getBank());
        lendOrderExt.setAssetId(loanInfo.getAssetId());
        lendOrderExt.setOrderNo(lendOrder.getOrderNo());
        lendOrderExt.setStatus(originLendOrderExt.getStatus());
        lendOrderExt.setCode(originLendOrderExt.getCode());
        lendOrderExt.setMessage(originLendOrderExt.getMessage());
        lendOrderExt.setExtInfo(originLendOrderExt.getExtInfo());
        lendOrderExt.setCouponId(originLendOrderExt.getCouponId());
        lendOrderExt.setTradeModel(originLendOrderExt.getTradeModel());
        lendOrderExt.setRequestInfo(originLendOrderExt.getRequestInfo());
        this.saveOrUpdateExtById(lendOrderExt);
    }
}


