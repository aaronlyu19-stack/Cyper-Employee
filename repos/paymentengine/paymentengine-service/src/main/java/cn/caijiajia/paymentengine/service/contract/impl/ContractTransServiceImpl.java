package cn.caijiajia.paymentengine.service.contract.impl;

import cn.caijiajia.paymentengine.common.enums.ContractStatusEnum;
import cn.caijiajia.paymentengine.domain.bo.contract.ContractExtInfo;
import cn.caijiajia.paymentengine.domain.bo.contract.ContractTrans;
import cn.caijiajia.paymentengine.repository.dto.TContractTrans;
import cn.caijiajia.paymentengine.repository.dto.TContractTransExample;
import cn.caijiajia.paymentengine.repository.master.TContractTransMapper;
import cn.caijiajia.paymentengine.service.contract.IContractTransService;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.tradecommon.tradeutil.Args;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 绑卡协议
 * @description: 绑卡协议
 * @author: wuqingwu
 * @create: 2024/07/01 17:55
 */
@Service
@Slf4j
public class ContractTransServiceImpl implements IContractTransService {
    @Autowired
    private TContractTransMapper contractTransMapper;
    @Autowired
    private ModelMapper modelMapper;

    /**
     * 插入协议生成记录
     * @param contractTrans 协议对象
     * @return 插入结果
     */
    @Override
    public boolean insert(ContractTrans contractTrans) {
        Args.notNull(contractTrans, "contractTrans");
        TContractTrans record = new TContractTrans();
        modelMapper.map(contractTrans, record);
        record.setExtInfo(safetyExtInfo(contractTrans.getExtInfo()));
        int count = contractTransMapper.insertSelective(record);
        return count > 0;
    }

    /**
     * 更新协议
     * @param contractSerial 协议流水号
     * @param contractTrans 协议对象
     */
    @Override
    public void updateByContractSerial(String contractSerial, ContractTrans contractTrans) {
        Args.notEmpty(contractSerial, "contractSerial");
        TContractTransExample example = new TContractTransExample();
        example.createCriteria().andContractSerialEqualTo(contractSerial);
        TContractTrans updRecord = new TContractTrans();
        modelMapper.map(contractTrans, updRecord);
        contractTransMapper.updateByExampleSelective(updRecord,example);
    }

    /**
     * 查询协议列表
     * @param uid 用户标识
     * @param identificationNo 身份证号
     * @param contractStatusEnumList 协议状态
     * @param channel 协议渠道
     * @return 协议列表
     */
    @Override
    public List<ContractTrans> selectByUid(String uid, String identificationNo, List<ContractStatusEnum> contractStatusEnumList, String channel) {
        TContractTransExample example = new TContractTransExample();
        TContractTransExample.Criteria criteria = example.createCriteria().andUidEqualTo(uid);
        if(StringUtils.isNotBlank(identificationNo)){
            criteria.andCertificateNoEqualTo(identificationNo);
        }
        if(CollectionUtils.isNotEmpty(contractStatusEnumList)){
            criteria.andContractStatusIn(contractStatusEnumList.stream().map(item -> item.name()).collect(Collectors.toList()));
        }
        if(StringUtils.isNotBlank(channel)){
            criteria.andChannelEqualTo(channel);
        }
        List<TContractTrans> tContractTransList = contractTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tContractTransList)) {
            return null;
        }
        return buildFromDb(tContractTransList);
    }

    /**
     * 查询协议列表
     * @param transSerialList 流水号列表
     * @return 协议记录列表
     */
    @Override
    public List<ContractTrans> selectByTransSerialList(List<String> transSerialList) {
        TContractTransExample example = new TContractTransExample();
        example.createCriteria().andTransSerialIn(transSerialList);
        List<TContractTrans> tContractTransList = contractTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tContractTransList)) {
            return null;
        }
        return buildFromDb(tContractTransList);
    }

    /**
     * 更新协议
     * @param transSerial 业务流水号
     * @param contractTrans 协议对象
     */
    @Override
    public void updByTransSerial(String transSerial, ContractTrans contractTrans) {
        Args.notNull(contractTrans, "contractTrans");
        Args.notEmpty(transSerial, "transSerial");
        TContractTransExample example = new TContractTransExample();
        example.createCriteria().andTransSerialEqualTo(transSerial);
        TContractTrans tContractTrans = new TContractTrans();
        modelMapper.map(contractTrans, tContractTrans);
        if(contractTrans.getExtInfo() != null){
            tContractTrans.setExtInfo(JSON.toJSONString(contractTrans.fetchExtInfo()));
        }
        contractTransMapper.updateByExampleSelective(tContractTrans,example);
    }

    /**
     * 查询协议列表
     * @param size 数据量
     * @param dayNum 天数
     * @param contractStatus 协议状态
     * @return 协议列表
     */
    @Override
    public List<ContractTrans> selectForShardingJob(Integer size,Integer dayNum,ContractStatusEnum contractStatus) {
        TContractTransExample example = new TContractTransExample();
        example.createCriteria().andContractStatusEqualTo(contractStatus.name())
        .andUpdatedAtBetween(DateUtil.getBeforeDateTime(dayNum),DateUtil.getNowDate());

        example.setOrderByClause("updated_at ASC limit " + size);
        List<TContractTrans> contractTransList = contractTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(contractTransList)) {
            return null;
        }
        return buildFromDb(contractTransList);
    }


    private List<ContractTrans> buildFromDb(List<TContractTrans> tContractTransList) {
        return tContractTransList.stream().map(tContractTrans -> {
            ContractTrans contractTrans = new ContractTrans();
            modelMapper.map(tContractTrans, contractTrans);
            contractTrans.setContractStatus(ContractStatusEnum.valueOf(tContractTrans.getContractStatus()));
            contractTrans.setExtInfo(JSON.parseObject(tContractTrans.getExtInfo(),ContractExtInfo.class));
            return contractTrans;
        }).collect(Collectors.toList());
    }


    private String safetyExtInfo(ContractExtInfo extInfo) {
        if (extInfo == null) {
            return "{}";
        }
        return JSON.toJSONString(extInfo);
    }
}
