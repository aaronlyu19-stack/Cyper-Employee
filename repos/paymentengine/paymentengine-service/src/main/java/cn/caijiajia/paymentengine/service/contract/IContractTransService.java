package cn.caijiajia.paymentengine.service.contract;

import cn.caijiajia.paymentengine.common.enums.ContractStatusEnum;
import cn.caijiajia.paymentengine.domain.bo.contract.ContractTrans;

import java.util.List;

/**
 * 绑卡协议
 * @description: 绑卡协议
 * @author: wuqingwu
 * @create: 2024/07/01 17:54
 */
public interface IContractTransService {

    /**
     * 插入协议生成记录
     * @param contractTrans 协议对象
     * @return 插入结果
     */
    boolean insert(ContractTrans contractTrans);

    /**
     * 更新协议
     * @param contractSerial 协议流水号
     * @param contractTrans 协议对象
     */
    void updateByContractSerial(String contractSerial,ContractTrans contractTrans);

    /**
     * 查询协议列表
     * @param uid 用户标识
     * @param identificationNo 身份证号
     * @param contractStatusEnumList 协议状态
     * @param channel 协议渠道
     * @return 协议列表
     */
    List<ContractTrans> selectByUid(String uid, String identificationNo, List<ContractStatusEnum> contractStatusEnumList,String channel);

    /**
     * 查询协议列表
     * @param TransSerialList 流水号列表
     * @return 协议记录列表
     */
    List<ContractTrans> selectByTransSerialList(List<String> TransSerialList);

    /**
     * 更新协议
     * @param transSerial 业务流水号
     * @param build 协议对象
     */
    void updByTransSerial(String transSerial, ContractTrans build);

    /**
     * 查询协议列表
     * @param size 数据量
     * @param dayNum 天数
     * @param contractStatus 协议状态
     * @return 协议列表
     */
    List<ContractTrans> selectForShardingJob(Integer size,Integer dayNum,ContractStatusEnum contractStatus);
}
