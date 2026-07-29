package cn.caijiajia.payment.service.manage.impl;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.CommonMgrConfig;
import cn.caijiajia.payment.common.configuration.entity.EnumMapping;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.manage.mgr.MerchantBo;
import cn.caijiajia.payment.domain.bo.manage.mgr.PayChannelBo;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPayChannelRepository;
import cn.caijiajia.payment.service.manage.PayChannelConfigService;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PayChannelConfigServiceImpl implements PayChannelConfigService {
    @Autowired
    private IPayChannelRepository payChannelRepository;
    @Autowired
    private IMerchantIdRepository merchantIdRepository;
    @Autowired
    private PaymentConfigs paymentConfigs;
    @Override
    public List<PayChannelBo> getEnabledPayChannelList() {
        List<PayChannelInfo> payChannelInfoList = payChannelRepository.getPayChannelListByEnabled(true);
        if (CollectionUtil.isEmpty(payChannelInfoList)){
            return new ArrayList<>(0);
        }
        // 构造返回值
        List<PayChannelBo> payChannelBoList = buildPayChannelBoList(payChannelInfoList);
        return payChannelBoList;
    }

    @Override
    public void putPayChannel(List<PayChannelBo> payChannelBoList,String updatedBy) {
        // 1. 效验参数
        validatePayChannelBatchReq(payChannelBoList);
        Assert.hasText(updatedBy,"updatedBy不能为空");
        // 2. 查询出所有的渠道
        List<PayChannelInfo> beforePayChannelInfoList = payChannelRepository.getPayChannelListByEnabled(null);
        // 3. 根据条件判断是够可以直接删除还或者直接添加所有数据
        // 删除所有
        if (CollectionUtil.isEmpty(payChannelBoList)){
            List<PayChannelInfo> deletedPayChannelInfoList = beforePayChannelInfoList;
            payChannelRepository.combinationBatchUpdateAddDelete(null,deletedPayChannelInfoList,null);
            return;
        }
        // 添加所有的请求渠道
        if (CollectionUtil.isEmpty(beforePayChannelInfoList)){
            List<PayChannelInfo> addedPayChannelInfoList = buildParChannelInfoList(payChannelBoList,"");
            payChannelRepository.combinationBatchUpdateAddDelete(addedPayChannelInfoList,null,null);
            return;
        }

        // 查找需要删除的
        List<PayChannelInfo> deletedPayChannelInfoList = findAndBuildDeleted(beforePayChannelInfoList,payChannelBoList,updatedBy);
        // 查找需要新增的
        List<PayChannelInfo> addedPayChannelInfoList = findAndBuildAdded(beforePayChannelInfoList,payChannelBoList,updatedBy);
        // 查找需要更新的
        List<PayChannelInfo> updatedPayChannelInfoList = findAndBuildUpdated(beforePayChannelInfoList,payChannelBoList,updatedBy);

        payChannelRepository.combinationBatchUpdateAddDelete(addedPayChannelInfoList,deletedPayChannelInfoList,updatedPayChannelInfoList);

    }

    private List<PayChannelInfo> findAndBuildDeleted(List<PayChannelInfo> beforePayChannelInfoList,List<PayChannelBo> payChannelBoList,String updatedBy) {
        // 转map
        Map<PayChannelEnum, String> payChannelMap = payChannelBoList.stream().collect(Collectors.toMap(PayChannelBo::getPayChannel, PayChannelBo::getPayChannelName));
        // 获取当前数据库中不包含在请求数据中的则删除
        List<PayChannelInfo> deletePayChannelInfoList = beforePayChannelInfoList.stream().filter(payChannelInfo -> {
            if (!payChannelMap.containsKey(payChannelInfo.getPayChannel()) && payChannelInfo.getEnabled() == true){
                // 查询该支付渠道下是否有商户号;
                List<MerchantIdInfo> merchantIdInfoList = merchantIdRepository.getEnabledMerchantIdInfoList(payChannelInfo.getPayChannel().name(),true,null);
                if (CollectionUtil.isNotEmpty(merchantIdInfoList)){
                    List<String> merchantIds = merchantIdInfoList.stream().map(MerchantIdInfo::getMerchantId).collect(Collectors.toList());
                    throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_DELETE_PAY_CHANNEL,payChannelInfo.getPayChannel().name(), merchantIds);
                }
                payChannelInfo.setEnabled(false);
                payChannelInfo.setUpdatedBy(updatedBy);
                return true;
            }
            return false;
        }).collect(Collectors.toList());
        return deletePayChannelInfoList;
    }

    private List<PayChannelInfo> findAndBuildAdded(List<PayChannelInfo> beforePayChannelInfoList,List<PayChannelBo> payChannelBoList,String updatedBy) {
        // 转map
        Map<PayChannelEnum, PayChannelInfo> tPayChannelMap = beforePayChannelInfoList.stream().collect(Collectors.toMap(PayChannelInfo::getPayChannel, Function.identity()));
        // 获取请求数据不包含在数据库中的
        List<PayChannelInfo> addedPayChannelInfoList = payChannelBoList.stream()
                .filter(payChannelReq -> {
                    return !tPayChannelMap.containsKey(payChannelReq.getPayChannel());
                }).map(payChannelReq -> {
                    PayChannelInfo payChannelInfo = new PayChannelInfo();
                    BeanUtils.copyProperties(payChannelReq, payChannelInfo);
                    payChannelInfo.setCreatedBy(updatedBy);
                    payChannelInfo.setUpdatedBy(updatedBy);
                    payChannelInfo.setEnabled(true);
                    // commonArgument 和 customizedArgument extend 数据库中不能为空
                    payChannelInfo.setCommonArgument(new JSONObject().toJSONString());
                    payChannelInfo.setCustomizedArgument(new JSONObject().toJSONString());
                    payChannelInfo.setExtend(new JSONObject().toJSONString());
                    payChannelInfo.setEdition(1);
                    payChannelInfo.setChannelBizType("");
                    return payChannelInfo;
                }).collect(Collectors.toList());
        return addedPayChannelInfoList;
    }

    private List<PayChannelInfo> findAndBuildUpdated(List<PayChannelInfo> beforePayChannelInfoList,List<PayChannelBo> payChannelBoList,String updatedBy) {
        // 转map
        Map<PayChannelEnum, String> payChannelMap = payChannelBoList.stream().collect(Collectors.toMap(PayChannelBo::getPayChannel, PayChannelBo::getPayChannelName));

        // 获取当前数据库中包含在请求数据中的
        List<PayChannelInfo> updatedPayChannelInfoList = beforePayChannelInfoList.stream().filter(tPayChannelInfo -> payChannelMap.containsKey(tPayChannelInfo.getPayChannel()))
                .peek(tPayChannelInfo -> {
                    tPayChannelInfo.setPayChannelName(payChannelMap.get(tPayChannelInfo.getPayChannel()));
                    tPayChannelInfo.setUpdatedBy(updatedBy);
                    tPayChannelInfo.setEnabled(true);
                })
                .collect(Collectors.toList());

        return updatedPayChannelInfoList;
    }

    private List<PayChannelBo> buildPayChannelBoList(List<PayChannelInfo> payChannelInfoList){
        if (CollectionUtil.isEmpty(payChannelInfoList)){
            return new ArrayList<>();
        }
        return payChannelInfoList.stream().map(payChannelInfo -> {
            return buildPayChannelBo(payChannelInfo);
        }).collect(Collectors.toList());
    }

    // 补充信息,渠道下配置的已经启用的商户号列表
    private PayChannelBo buildPayChannelBo(PayChannelInfo payChannelInfo){
        PayChannelBo payChannelBo = new PayChannelBo();
        BeanUtils.copyProperties(payChannelInfo,payChannelBo);

        List<MerchantIdInfo> merchantIdInfoList = merchantIdRepository.getEnabledMerchantIdInfoList(payChannelInfo.getPayChannel().name(),true,null);
        if (CollectionUtil.isEmpty(merchantIdInfoList)){
            return payChannelBo;
        }

        List<MerchantBo> merchantList = merchantIdInfoList.stream().map(merchantIdInfo -> {
            MerchantBo merchantBo = new MerchantBo();
            BeanUtils.copyProperties(merchantIdInfo,merchantBo);
            Map<String,String> merchantEnZhMapper = getMerchantEnZhMapper();
            merchantBo.setMerchantSubjectZh(merchantEnZhMapper.get(merchantIdInfo.getMerchantSubject()));
            return merchantBo;
        }).collect(Collectors.toList());
        payChannelBo.setMerchantList(merchantList);
        return payChannelBo;
    }

    private Map<String,String> getMerchantEnZhMapper(){
        List<EnumMapping> merchantSubject = Optional.ofNullable(paymentConfigs.getMgrCommonConfig()).map(CommonMgrConfig::getMerchantSubjectEnumMappingList).orElse(null);
        if (CollectionUtil.isNotEmpty(merchantSubject)){
            return merchantSubject.stream().collect(Collectors.toMap(EnumMapping::getTypeName, EnumMapping::getDesc));
        }
        return new HashMap<>();
    }

    private void validatePayChannelBatchReq(List<PayChannelBo> payChannelBoList){
        // 检查参数中是否有重复的 支付渠道编码
        if (CollectionUtil.isEmpty(payChannelBoList)) {
            return;
        }
        // 验证是否添加的支付渠道不在代码枚举中
        List<String> payChannelNameList = payChannelBoList.stream().filter(payChannelBo -> ObjectUtils.isEmpty(payChannelBo.getPayChannel())).map(PayChannelBo::getPayChannelName).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(payChannelNameList)){
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.PAY_CHANNEL_ADD_ERROR,payChannelNameList);
        }
        // 去重
        List<PayChannelBo> newPayChannelBoList = payChannelBoList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(PayChannelBo::getPayChannel))), ArrayList::new));
        if (newPayChannelBoList.size() != payChannelBoList.size()) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_UPDATE_PAY_CHANNEL);
        }
    }


    private List<PayChannelInfo> buildParChannelInfoList(List<PayChannelBo> payChannelBoList,String updatedBy){
        List<PayChannelInfo> addPayChannelList = payChannelBoList.stream().map(payChannelBo -> {
            PayChannelInfo payChannelInfo = new PayChannelInfo();
            BeanUtils.copyProperties(payChannelBo,payChannelInfo);
            payChannelInfo.setCreatedBy(updatedBy);
            payChannelInfo.setUpdatedBy(updatedBy);
            payChannelInfo.setEnabled(true);
            // commonArgument 和 customizedArgument extend 数据库中不能为空
            payChannelInfo.setCommonArgument(new JSONObject().toJSONString());
            payChannelInfo.setCustomizedArgument(new JSONObject().toJSONString());
            payChannelInfo.setExtend(new JSONObject().toJSONString());
            payChannelInfo.setEdition(1);
            payChannelInfo.setChannelBizType("");
            return payChannelInfo;
        }).collect(Collectors.toList());
        return addPayChannelList;
    }



}

