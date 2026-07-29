package cn.caijiajia.fundcore.service.fundcore.ultra.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.req.UltraOrderRebuildReq;
import cn.caijiajia.bankgateway.common.req.UltraOrderResetStatusReq;
import cn.caijiajia.bankgateway.common.resp.UltraOrderRebuildResp;
import cn.caijiajia.bankgateway.common.resp.UltraOrderResetStatusResp;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.bizflow.process.util.BizFlowProcessConverter;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.FundConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.UltraOrderFixLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.ultra.IUltraOrderFixService;
import cn.caijiajia.fundcore.service.fundcore.common.UltraOrderFixDbService;
import cn.caijiajia.fundcore.service.pipeline.v2.esign.EsignAsyncFlowProcess;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

import static java.util.stream.Collectors.toList;

/**
 * 超放订单修复Service
 *
 * @Author wangjingyuan
 * @Date 2020-03-06 15:51
 * @Version 1.0
 **/
@Slf4j
@Component
public class UltraOrderFixService implements IUltraOrderFixService {

    @Autowired
    private UltraOrderFixDbService ultraOrderFixDbService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BfTaskThreadFactory bfTaskThreadFactory;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private Configs configs;


    /**
     * 修复订单状态
     *
     * @param req 请求报文
     * @return 响应报文
     */
    @Override
    public UltraOrderResetStatusResp resetStatus(UltraOrderResetStatusReq req, FundsPartner fundsPartner, StageOrder order) {
        // 检查是否已存在相关记录
        UltraOrderFixLog curLog = ultraOrderFixDbService.insertFixLogOrGet(req);
        if (curLog != null
                && !StatusEnum.INIT.name().equalsIgnoreCase(curLog.getStatus())) {
            return build(curLog.getStatus(), curLog.getRetCode(), curLog.getRetMsg(), curLog.getBizSerial());
        } else {
            try {
                if (Objects.equals("lightAsset", fundsPartner.getAssetsAttribute())) {
                    execSync(order, ultraOrderFixDbService::fixUltraLightOrderFlow, req, curLog);
                } else {
                    executeHeavyFundHandle(req, curLog, order);
                }
            } catch (Exception ex) {
                log.warn(req.getBizSerial() + "订单修复失败", ex);
                ultraOrderFixDbService.fail(req.getBizSerial(), ex);
            }
            // 查询并封装返回结果
            UltraOrderFixLog newLog = ultraOrderFixDbService.queryUltraOrderFixLog(req.getBizSerial());
            return build(newLog.getStatus(), newLog.getRetCode(), newLog.getRetMsg(), newLog.getBizSerial());
        }
    }


    /**
     * 重资产修复流程
     *
     * @param req
     * @param curLog
     * @param order
     */
    private void executeHeavyFundHandle(UltraOrderResetStatusReq req, UltraOrderFixLog curLog, StageOrder order) {
        // 订单存在且状态为失败则执行修复
        if (StageOrderStatus.FAILED.name().equalsIgnoreCase(order.getHbStatus())) {
            // 执行流程修复
            execSync(order, ultraOrderFixDbService::fixUltraOrderFlow, req, curLog);
        } else {
            throw new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, "该订单状态不为失败");
        }
    }

    /**
     * 同步执行该方法，防止重复处理
     *
     * @param order    订单信息
     * @param fun      业务流
     * @param req      请求报文
     * @param ultraLog 修复流水日志
     */
    public void execSync(StageOrder order, BiConsumer<UltraOrderResetStatusReq, UltraOrderFixLog> fun,
                          UltraOrderResetStatusReq req, UltraOrderFixLog ultraLog) {
        String redisKey = String.format(BfTaskThreadFactory.LOCK_PREFIX, order.getBizSerial());
        // 尝试获取并发锁控制并发，超时时间60秒，key有效期1小时
        boolean isLocked = false;
        try {
            isLocked = distributedLock.tryLock(redisKey, 60, 3600);
            if (isLocked) {
                fun.accept(req, ultraLog);
            } else {
                throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, String.format("%s获取分布式锁失败", redisKey));
            }
        } catch (InterruptedException e) {
            log.warn(String.format("%s获取分布式锁失败", redisKey), e);
            throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, String.format("%s获取分布式锁失败", redisKey));
        } finally {
            if (isLocked) {
                distributedLock.unlock(redisKey);
            }
        }
    }

    /**
     * 构建返回报文
     *
     * @param status    状态
     * @param retCode   错误码
     * @param retMsg    错误描述
     * @param bizSerial 业务流水号
     * @return 返回报文¬
     */
    private UltraOrderResetStatusResp build(String status, String retCode, String retMsg, String bizSerial) {
        return UltraOrderResetStatusResp.builder().status(status)
                .retCode(retCode)
                .retMsg(retMsg)
                .bizSerial(bizSerial)
                .build();
    }

    /**
     * 重建订单
     *
     * @param req 请求报文
     * @return 返回报文
     */
    @Override
    public UltraOrderRebuildResp rebuildOrder(UltraOrderRebuildReq req) {
        // 查询订单对应的所有记录
        List<UltraOrderFixLog> ultraOrderFixLogs = ultraOrderFixDbService.queryUltraOrderFixLog(req.getStageOrderNo(), StatusEnum.SUCCESS);
        if (ultraOrderFixLogs == null || ultraOrderFixLogs.isEmpty()) {
            return buildRebuildResp(StatusEnum.FAIL, ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE + "", "未执行订单重置无法重建订单");
        }
        // 检测订单是否已修复成对应订单号
        List<String> changedUltras = ultraOrderFixLogs.stream()
                .map(UltraOrderFixLog::getStageOrderNoNew)
                .filter(Strings::isNotEmpty)
                .collect(toList());
        // 订单未修复
        if (changedUltras.isEmpty()) {
            execRebuildAsync(req);
            return buildRebuildResp(StatusEnum.SUCCESS, null, null);
        }
        // 订单已修复且修复订单号与请求中的订单号一致，返回成功
        else if (changedUltras.contains(req.getNewStageOrderNo())) {
            return buildRebuildResp(StatusEnum.SUCCESS, null, null);
        }
        // 订单已修复但修复订单号与请求中的订单号不一致，返回失败
        else {
            return buildRebuildResp(StatusEnum.FAIL, ErrorResponse.NOT_SUPPORTED_CODE + "", "订单已修复成功，无法多次修复");
        }
    }

    /**
     * 执行订单修复流程
     *
     * @param req 订单修复请求
     */
    private void execRebuildAsync(UltraOrderRebuildReq req) {

        String bsKey = getEsignFixBsKey();
        String bizSerial = "fundcore_esign_fix_" + req.getNewStageOrderNo();
        LendTransBo lendTransBo = getLendTransBo(req.getStageOrderNo(), req.getNewStageOrderNo());
        lendTransBo.setFixEsignFlag(true);
        // 执行订单号修复
        ultraOrderFixDbService.rebuildOrder(req,
                obj -> bizFlowFactory.runBizFlow(req.getBank(), bsKey, bizSerial, Maps.newHashMap(), lendTransBo));
    }

    /**
     * 通过初始业务流获取对应的内容
     *
     * @param stageOrderNo
     * @return
     */
    private LendTransBo getLendTransBo(String stageOrderNo, String newStageOrderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        String bizSerial = order.getBizSerial();
        String lendBsKey = configs.getLendBsKey().get(DbKeyThreadlocalStore.getBankThreadLocal());
        BfFlowInfoExample example = new BfFlowInfoExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial).andBizKeyEqualTo(lendBsKey);
        List<BfFlowInfo> bfs = bfFlowInfoMapper.selectByExample(example);
        BfFlowInfo bf = bfs.stream().findAny().orElseThrow(() -> new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, "未查询到对应的记录"));
        String originStr = bf.getRequestParam();
        originStr = originStr.replaceAll(stageOrderNo, newStageOrderNo);
        return (LendTransBo) BizFlowProcessConverter.deserializeFromJsonWithTypeInfo(originStr);
    }

    /**
     * 获取esign指定可以
     *
     * @return esign修复的业务流Key
     */
    private String getEsignFixBsKey() {
        return EsignAsyncFlowProcess.ESIGN_BIZ_FLOW;
    }

    /**
     * 封装重建订单结果
     *
     * @param curStatus 当前状态
     * @param retCode   错误码
     * @param retMsg    错误信息
     * @return 返回报文
     */
    private UltraOrderRebuildResp buildRebuildResp(StatusEnum curStatus, String retCode, String retMsg) {
        return UltraOrderRebuildResp.builder()
                .status(curStatus.name())
                .retCode(retCode)
                .retMsg(retMsg)
                .build();
    }
}
