package cn.caijiajia.lendengine.service.equity;


import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.bo.LendEquityBo;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.req.EquityNoticeReq;
import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.EquityConf;
import cn.caijiajia.lendengine.controller.util.LERespUtil;
import cn.caijiajia.lendengine.domain.TLendEquity;
import cn.caijiajia.lendengine.domain.TLendEquityExample;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.ILendBizFlowClient;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.mapper.TLendEquityMapper;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.service.extend.IExtendService;
import cn.caijiajia.lendengine.service.impl.cache.CacheService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.csp.sentinel.util.AssertUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService.FEE_PACKAGE_PRODUCT_CLASS;

/**
 * 权益操作Service
 *
 * @author 付晓飞
 * @date 2025/6/7 11:31
 */
@Slf4j
@Service
public class EquityService {

    @Autowired
    private TLendEquityMapper tLendEquityMapper;

    @Autowired
    private ILendBizFlowClient lendBizFlowClient;

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private ModelMapper mapper;

    @Autowired
    protected DistributedLock distributedLock;

    @Autowired
    private Configs configs;

    @Autowired
    private IExtendService extendService;

    @Autowired
    private CacheService cacheService;

    /**
     * 权益配置缓存key - 优化为具体权益类型粒度，减少缓存空间浪费
     * 格式：LE:equityConf:heavy:{equityType}:{uid}
     */
    private final String EQUITY_CONF_CACHE_KEY = "LE:equityConf:heavy:%s:%s:%s";

    /**
     * 权益通知结果处理
     *
     * @param equityNoticeInfo 权益通知结果
     * @param lendApplyBo  借款信息
     * @param input  提交参数
     */
    public void equityNoticeProcess(LendApplyBo.EquityInfo equityNoticeInfo, LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        LendApplyBo.EquityInfo equityInfo = lendApplyBo.fetchEquityInfo();
        // 如果当前不支持权益，或者已使用权益，则不处理
        if (!equityInfo.isCanUseEquity() || equityInfo.isHasUsedEquity()) {
            return;
        }
        // 权益通知为空，不处理
        if (equityNoticeInfo == null) {
            return;
        }
        lendApplyBo.fetchEquityInfo().setEquityNotice(true);
        // 如果权益通知结果存在，且可以使用权益，则更新
        if (equityNoticeInfo.isHasUsedEquity()) {
            lendApplyBo.fetchEquityInfo().setHasUsedEquity(equityNoticeInfo.isHasUsedEquity());
            lendApplyBo.fetchEquityInfo().setEquityProductCd(equityNoticeInfo.getEquityProductCd());
            lendApplyBo.fetchEquityInfo().setEquityToken(equityNoticeInfo.getEquityToken());
            lendApplyBo.fetchEquityInfo().setSceneType(equityNoticeInfo.getSceneType());
            // 更新输入
            input.setHasUsedEquity(equityNoticeInfo.isHasUsedEquity());
            input.setEquityProductCd(equityNoticeInfo.getEquityProductCd());
            input.setEquityToken(equityNoticeInfo.getEquityToken());
            input.setSceneType(equityNoticeInfo.getSceneType());
        }
    }

    /**
     * 判断是否命中权益
     *
     * @param uid         用户uid
     * @param bizSerial   流水号
     * @param lendSource  借款来源
     * @param supportEquity 是否支持权益
     * @return 是否命中权益
     */
    public boolean isHitEquityFlag(String uid, String bizSerial, String lendSource, boolean supportEquity) {
        // api 渠道直接返回上游传入的值
        if (LendSourceService.isApi(lendSource)) {
            return supportEquity;
        }
        // 主营渠道
        if (!supportEquity) {
            return false;
        }
        // 根据缓存获取重资产权益配置
        EquityConf equityConf = this.getHeavyEquityConf(bizSerial, uid, FEE_PACKAGE_PRODUCT_CLASS);
        return BooleanUtils.isTrue(equityConf.getIsOpen());
    }

    /**
     * 通过缓存获取权益配置（优化版）
     * 优化点：缓存粒度从整个Map改为单个权益类型，减少缓存空间占用
     *
     * @param bizSerial 流水号（用于日志追踪）
     * @param uid       用户uid
     * @param equityType  权益类型
     * @return 权益配置
     */
    public EquityConf getHeavyEquityConf(String bizSerial, String uid, String equityType) {
        if (!EquitySystemRpcService.isFeePackageProduct(equityType)) {
            // 非价值权益未配置
            return new EquityConf();
        }
        // 缓存key包含equityType，实现细粒度缓存
        String key = String.format(EQUITY_CONF_CACHE_KEY, bizSerial, equityType, uid);
        String value = cacheService.get(key);

        if (StringUtils.isBlank(value)) {
            // 缓存未命中，从配置中心获取
            ParameterThreadLocal.setUid(uid);
            EquityConf equityConf = configs.getEquityHoldConf();
            // 只缓存当前权益类型的配置，而不是整个Map
            cacheService.set(key, JSON.toJSONString(equityConf), 10, TimeUnit.MINUTES);
            return equityConf;
        }

        // 缓存命中，直接反序列化为EquityConf对象
        EquityConf equityConf = JSON.parseObject(value, EquityConf.class);
        if (equityConf == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("权益配置缓存反序列化失败", bizSerial, "equityType", equityType));
            return new EquityConf();
        }
        return equityConf;
    }

    /**
     * 获取首次路由是否使用权益
     *
     * @param uid       用户uid
     * @return 是否默认使用权益
     */
    public boolean firstLendRouteUsedEquity(String uid) {
        ParameterThreadLocal.setUid(uid);
        Integer firstTrialSchemeSelected = configs.getFirstTrialSchemeSelectedEquity();
        return firstTrialSchemeSelected != null && firstTrialSchemeSelected == 1;
    }

    /**
     * 获取权益配置
     *
     * @param bank       资方bank
     * @param uid        用户uid
     * @param equityType  权益类型
     * @return 权益配置
     */
    public EquityConf getEquityConf(String bank, String uid, String equityType) {
        ParameterThreadLocal.setUid(uid);
        boolean lightAsset = LendUtils.isLightAsset(bank, configs);
        if (!lightAsset) {
            if (!EquitySystemRpcService.isFeePackageProduct(equityType)) {
                // 非价值权益未配置
                return new EquityConf();
            }
            return configs.getEquityHoldConf();
        }
        EquityConf equityHoldConf = configs.getLightEquityHoldConfMap().get(bank);
        if (equityHoldConf == null) {
            return configs.getLightEquityHoldConfMap().get("default");
        }
        return equityHoldConf;
    }

    /**
     * 根据借款申请单创建权益订单
     *
     * @param uid        用户id
     * @param applyOrder 借款申请单
     */
    public void createOrUpdateEquity(String uid, LendApplyBo applyOrder) {
        LendApplyBo.EquityInfo equityInfo = applyOrder.fetchEquityInfo();
        TLendEquity tLendEquity = new TLendEquity();
        tLendEquity.setBizSerial(applyOrder.getParentBizSerial());
        tLendEquity.setEquityOrderNo(equityInfo.getEquityOrderNo());
        tLendEquity.setEquityProductCode(equityInfo.getEquityProductCd());
        tLendEquity.setEquityValue(equityInfo.getEquityValue());
        tLendEquity.setUid(uid);
        tLendEquity.setOrderNo(applyOrder.getStageOrderNo());
        this.createOrUpdateEquity(tLendEquity);
    }

    /**
     * 创建或更新权益
     * 如果存在则更新，不存在则插入
     *
     * @param lendEquity 借款权益
     */
    public void createOrUpdateEquity(TLendEquity lendEquity) {
        AssertUtil.notNull(lendEquity, "lendEquity不能为空");
        AssertUtil.notNull(lendEquity.getBizSerial(), "bizSerial不能为空");
        String bizSerial = lendEquity.getBizSerial();
        String lockKey = "lock:equity:" + bizSerial;
        try {
            distributedLock.lock(lockKey);
            TLendEquity tLendEquity = tLendEquityMapper.selectByBizSerial(bizSerial);
            if (tLendEquity != null) {
                if (tLendEquity.equals(lendEquity)) {
                    return;
                }
                lendEquity.setId(tLendEquity.getId());
                tLendEquityMapper.updateByPrimaryKeySelective(lendEquity);
                return;
            }
            tLendEquityMapper.insertSelective(lendEquity);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 更新权益金额
     *
     * @param equityOrderNo 权益订单号
     * @param equityAmount  权益金额
     * @return 是否成功
     */
    public boolean updateEquityAmount(String equityOrderNo, int equityAmount) {
        AssertUtil.notNull(equityOrderNo, "权益订单不能为空");
        TLendEquity tLendEquity = tLendEquityMapper.selectByEquityOrderNo(equityOrderNo);
        if (tLendEquity == null) {
            return false;
        }
        tLendEquity.setEquityValue(equityAmount);
        tLendEquity.setUpdatedAt(new Date());
        tLendEquityMapper.updateByPrimaryKeySelective(tLendEquity);
        return true;
    }

    /**
     * 查询借款权益
     *
     * @param orderNos 借款订单号
     * @return LendEquitiesResp
     */
    public List<LendEquityBo> queryEquity(List<String> orderNos) {
        TLendEquityExample example = new TLendEquityExample();
        TLendEquityExample.Criteria criteria = example.createCriteria();
        criteria.andOrderNoIn(orderNos);
        List<TLendEquity> tLendEquity = tLendEquityMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tLendEquity)) {
            return new ArrayList<>();
        }
        return tLendEquity.stream().map(x -> mapper.map(x, LendEquityBo.class)).collect(Collectors.toList());
    }

    /**
     * 权益通知：拉起订单处理流程，并使用权益
     *
     * @param req 权益通知请求
     * @return 通知结果
     */
    public LendengineBaseResp equityNotice(EquityNoticeReq req) {
        // 1. 查看订单是否使用权益
        LendApply lendApply = lendApplyService.getByBizSerial(req.getBizSerial(), true);
        boolean lendHasUsedEquity = StringUtils.contains(lendApply.getBizTypeTag(), BizTypeTagCode.USED_EQUITY.getTag());
        if (lendHasUsedEquity == BooleanUtils.isTrue(req.getHasUsedEquity())) {
            if (!BooleanUtils.isTrue(req.getHasUsedEquity())) {
                try {
                    // 拉起 bizflow
                    resumeLendProcess(req);
                } catch (Exception e) {
                    LELog.warn(log, e, () -> LogPayLoad.of("拉起借款流程，执行失败", req.getBizSerial()));
                }
            }
            // 1-1. 订单是否使用了权益状态和请求的使用权益状态一致，直接返回
            return LERespUtil.respSuccess(new LendengineBaseResp());
        }
        if (lendHasUsedEquity) {
            // 1-2. 订单已使用权益，通知不使用权益
            LELog.warn(log, null, () -> LogPayLoad.of("订单已使用权益,无法取消", req.getBizSerial()));
            return LERespUtil.respFail(new LendengineBaseResp(), ErrorRspCode.ENE_HAS_USED_EQUITY_ERROR);
        }
        if (!LendApplyStatus.isInit(lendApply.getApplyStatus()) && !LendApplyStatus.isConfirmed(lendApply.getApplyStatus())
                && !LendApplyStatus.isEquityHold(lendApply.getApplyStatus())) {
            // 1-3. 当订单状态非初始化、订单hold状态下，不能使用权益
            LELog.warn(log, null, () -> LogPayLoad.of("订单状态非初始化、订单hold状态下，不能使用权益", req.getBizSerial()));
            return LERespUtil.respFail(new LendengineBaseResp(), ErrorRspCode.ENE_LEND_ORDER_CONFIRMED_ERROR);
        }
        // 2. 保存权益通知结果到扩展字段表
        LendApplyBo.EquityInfo equityInfo = new LendApplyBo.EquityInfo();
        equityInfo.setEquityProductCd(req.getEquityProductCd());
        equityInfo.setEquityToken(req.getEquityToken());
        equityInfo.setHasUsedEquity(req.getHasUsedEquity());
        lendApply.getExtField().put(BizFlowFactEnum.EQUITY_NOTICE_RESULT.getKey(), equityInfo);
        extendService.update(lendApply.getExtNo(), JSON.toJSONString(lendApply.getExtField()));
        try {
            // 3. 拉起 bizflow
            resumeLendProcess(req);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("拉起借款流程，执行失败", req.getBizSerial()));
        }
        return LERespUtil.respSuccess(new LendengineBaseResp());
    }

    /**
     * 获取权益通知结果
     *
     * @param bizSerial 业务流水
     * @return EquityNoticeReq      权益通知结果
     */
    public LendApplyBo.EquityInfo getEquityNotice(String bizSerial) {
        LendApply lendApply = lendApplyService.getByBizSerial(bizSerial, true);
        Object equityNotice = lendApply.getExtField().get(BizFlowFactEnum.EQUITY_NOTICE_RESULT.getKey());
        return equityNotice == null ? null : JSON.parseObject(equityNotice.toString(), LendApplyBo.EquityInfo.class);
    }

    /**
     * 恢复借款处理
     *
     * @param req 权益通知
     */
    private void resumeLendProcess(EquityNoticeReq req) {
        LendApplyBo.EquityInfo equityInfo = new LendApplyBo.EquityInfo();
        equityInfo.setHasUsedEquity(req.getHasUsedEquity());
        equityInfo.setEquityProductCd(req.getEquityProductCd());
        equityInfo.setEquityToken(req.getEquityToken());
        equityInfo.setSceneType(req.getSceneType());
        Map<String, Object> facts = new HashMap<>();
        facts.put(BizFlowFactEnum.EQUITY_NOTICE_RESULT.getKey(), equityInfo);
        try {
            lendBizFlowClient.resumeRun(BizFlowKeyEnum.LEND_APPLY_HEAVY_ASSET_COMMIT, req.getBizSerial(), facts);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("权益通知拉起借款流程，执行失败", req.getBizSerial()));
        }
    }

}
