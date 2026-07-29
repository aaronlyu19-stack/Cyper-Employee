package cn.caijiajia.channelcore.components.integration.contract;

import cn.caijiajia.channelcore.components.common.ResponseEnum;
import cn.caijiajia.channelcore.components.domain.contract.ContractRechargeBO;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.service.contract.ContractConverter;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.esign.common.bo.CreateSnapshotBySceneResp;
import cn.caijiajia.esign.common.req.ContractRechargeReq;
import cn.caijiajia.esign.feignclient.ContractSnapshotFeignClient;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.hutool.core.date.DateUtil;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 协议代理服务
 *
 * @author xiayu
 * @date 2024/9/29
 */
@Service
@Slf4j
public class ContractProxy {

    /**
     * Esign 协议回灌成功响应码
     * 注意: Esign 没有标准枚举值，与志诚约定固定 code=100 表示成功
     */
    public static final int ESIGN_SUCCESS_CODE = 100;

    @Autowired
    private ContractConverter contractConverter;
    @Resource
    private ContractSnapshotFeignClient contractSnapshotFeignClient;
    @Autowired
    private EsignFeignDelegator esignFeignDelegator;

    /**
     * 同步协议到协议系统
     *
     * @param lendApplyInfoBo 放款申请信息
     */
    public void syncContract(LendApplyInfoBo lendApplyInfoBo) {
        try {
            ContractRechargeReq contractRechargeReq = contractConverter.buildApplyReq(lendApplyInfoBo);
            contractSnapshotFeignClient.rechargeContract(contractRechargeReq);
        } catch (FeignException e) {
            log.error("同步协议 Feign 调用异常, lendSerial={}, error={}",
                lendApplyInfoBo.getLendSerial(), e.getMessage(), e);
            Checker.throwSeverException(ChannelBusinessErrorEnum.CALL_EXTERNAL_ERROR,
                "同步协议调用失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("同步协议系统异常, lendSerial={}", lendApplyInfoBo.getLendSerial(), e);
            Checker.throwSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR,
                "同步协议请求异常: " + e.getMessage());
        }
    }

    /**
     * 协议回灌到小贷协议系统
     *
     * @param rechargeList 协议回灌请求列表
     * @return 协议回灌结果列表
     */
    public List<ContractRechargeBO> contractRecharge(List<ContractRechargeBO> rechargeList) {
        CreateSnapshotBySceneResp resp;
        try {
            List<cn.caijiajia.esign.common.bo.ContractRechargeReq> req = contractConverter.convertContractRecharge(rechargeList);
            // 设置时间字段
            Date now = DateUtil.date();
            if (CollectionUtils.isNotEmpty(req)) {
                req.forEach(contract -> {
                    contract.setAuthTime(now);
                    contract.setSealTime(now);
                });
            }
            resp = esignFeignDelegator.contractRecharge(req);
        } catch (FeignException e) {
            log.error("协议回灌 Feign 调用异常, reqSize={}, error={}",
                rechargeList.size(), e.getMessage(), e);
            return buildFailedResults(rechargeList, ResponseEnum.CALL_EXTERNAL_ERROR);
        } catch (Exception e) {
            log.error("协议回灌系统异常, reqSize={}", rechargeList.size(), e);
            return buildFailedResults(rechargeList, ResponseEnum.SYS_ERROR);
        }

        // 检查响应结果
        if (resp == null || ESIGN_SUCCESS_CODE != resp.getResCode()) {
            log.warn("协议回灌返回失败, respCode={}, respMsg={}",
                resp == null ? "null" : resp.getResCode(),
                resp == null ? "null" : resp.getResMsg());
            return buildFailedResults(rechargeList, ResponseEnum.CALL_EXTERNAL_ERROR);
        }

        // 转换成功结果
        List<ContractRechargeBO> rechargeBo = contractConverter.convertContractRechargeResp(resp.getContractInfoList());
        return buildSuccessResults(rechargeBo);
    }

    /**
     * 构建失败结果列表
     *
     * @param rechargeList 原始请求列表
     * @param errorCode 错误码
     * @return 失败结果列表
     */
    private List<ContractRechargeBO> buildFailedResults(List<ContractRechargeBO> rechargeList, ResponseEnum errorCode) {
        return rechargeList.stream()
            .map(contract -> {
                ContractRechargeBO result = new ContractRechargeBO();
                result.setBizSerial(contract.getBizSerial());
                result.setCode(errorCode);
                result.setMsg(errorCode.getMsg());
                return result;
            })
            .collect(Collectors.toList());
    }

    /**
     * 构建成功结果列表
     *
     * @param rechargeBo 协议回灌响应列表
     * @return 成功结果列表
     */
    private List<ContractRechargeBO> buildSuccessResults(List<ContractRechargeBO> rechargeBo) {
        return rechargeBo.stream()
            .map(contract -> {
                contract.setCode(ResponseEnum.SUCCESS);
                contract.setMsg(ResponseEnum.SUCCESS.getMsg());
                return contract;
            })
            .collect(Collectors.toList());
    }
}
