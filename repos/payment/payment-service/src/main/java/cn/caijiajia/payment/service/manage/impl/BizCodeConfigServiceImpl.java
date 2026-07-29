package cn.caijiajia.payment.service.manage.impl;

import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.PaymentSwitchConfig;
import cn.caijiajia.payment.common.configuration.entity.CommonMgrConfig;
import cn.caijiajia.payment.common.configuration.entity.EnumMapping;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.payment.domain.bo.manage.mgr.BizCodeBo;
import cn.caijiajia.payment.domain.dto.BPMDiyDTO;
import cn.caijiajia.payment.domain.dto.BizCodeLogDTO;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPayChannelRepository;
import cn.caijiajia.payment.service.common.cache.PayConfigCacheService;
import cn.caijiajia.payment.service.manage.BizCodeConfigService;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.FieldCompareUtil;
import cn.caijiajia.payment.util.MgrLogDTOBuilder;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.trade.common.bpm.bo.BizInfo;
import cn.caijiajia.trade.common.bpm.bo.BpmNoticeInfo;
import cn.caijiajia.trade.common.bpm.bo.BpmTransBo;
import cn.caijiajia.trade.common.bpm.service.BPMService;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLog;
import cn.caijiajia.tradecommon.tradelog.constant.ActionTypes;
import cn.caijiajia.tradecommon.tradelog.service.log.ITradeLogService;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.multimap.ArrayListValuedHashMap;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.payment.common.constant.BPMConstant.ADD_OPERATION_TYPE;
import static cn.caijiajia.payment.common.constant.BPMConstant.BIZCODE_ADD_BIZ_DIMENSION;
import static cn.caijiajia.payment.common.constant.BPMConstant.BIZCODE_ADD_DESCRIPTION;
import static cn.caijiajia.payment.common.constant.BPMConstant.BIZCODE_ADD_ISSUE;
import static cn.caijiajia.payment.common.constant.BPMConstant.BIZCODE_ADD_SUMMARY;
import static cn.caijiajia.payment.common.constant.BPMConstant.BIZCODE_CONFIG_PROCESS_KEY;
import static cn.caijiajia.payment.common.constant.BPMConstant.BIZCODE_UPDATE_BIZ_DIMENSION;
import static cn.caijiajia.payment.common.constant.BPMConstant.BIZCODE_UPDATE_DESCRIPTION;
import static cn.caijiajia.payment.common.constant.BPMConstant.BIZCODE_UPDATE_ISSUE;
import static cn.caijiajia.payment.common.constant.BPMConstant.BIZCODE_UPDATE_SUMMARY;
import static cn.caijiajia.payment.common.constant.BPMConstant.UPDATE_OPERATION_TYPE;
import static cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants.BIZ_CODE_CONFIG_SAVE_CODE;
import static cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants.BIZ_CODE_CONFIG_SPLIT_CHECK_ERROR;
import static cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum.BIZCODE_ADD_ERROR;
import static cn.caijiajia.payment.service.constant.TransLogConstant.BIZ_CODE_ADD_ACTION_DESC;
import static cn.caijiajia.payment.service.constant.TransLogConstant.BIZ_CODE_BIZ_TYPE;
import static cn.caijiajia.payment.service.constant.TransLogConstant.BIZ_CODE_UPDATE_ACTION_DESC;
import static cn.caijiajia.payment.service.constant.TransLogConstant.SYSTEM_CODE;

@Service
@Slf4j
public class BizCodeConfigServiceImpl implements BizCodeConfigService {
    @Autowired
    private IBizCodeRepository bizCodeRepository;
    @Autowired
    private PaymentConfigs paymentConfigs;
    @Autowired
    private ITradeLogService tradeLogService;
    @Autowired
    private BPMService bpmService;
    @Autowired
    private PaymentSwitchConfig paymentSwitchConfig;
    @Autowired
    private IPayChannelRepository payChannelRepository;
    @Autowired
    private IMerchantIdRepository merchantIdRepository;
    @Autowired
    private PayPropertyValidator validator;
    @Autowired
    private PayConfigCacheService payConfigCacheService;

    @Override
    public PageResp<BizCodeBo> getBizCodeConfigList(BizCodeBo bizCodeBo) {
        List<BizCodeBo> bizCodeBoList = new ArrayList<>(bizCodeBo.getPageSize());
        // 分页查询满足条件的 bizCode
        Page<String> bizCodePage = bizCodeRepository.selectBizCode(bizCodeBo.getBizCode(),bizCodeBo.getBizName(),bizCodeBo.getPageNum(),bizCodeBo.getPageSize(),bizCodeBo.getSort(),bizCodeBo.getOrder());
        if (CollectionUtil.isEmpty(bizCodePage.getResult())){
            return buildPageResp(bizCodePage,bizCodeBoList,bizCodeBo);
        }
        // 根据 bizeCode 查询记录，构造返回信息
        List<BizCodeConfig> tBizCodeConfigList = bizCodeRepository.selectBizCodeConfigByBizCodeList(bizCodePage.getResult());
        // 构造返回值,补充额外信息
        bizCodeBoList = buildBizCodeBoList(tBizCodeConfigList);
        return buildPageResp(bizCodePage,bizCodeBoList,bizCodeBo);
    }

    @Override
    public void addBizCodeConfig(BizCodeBo bizCodeBo) {
        //1. 参数效验
        verificationBizCodeAddReq(bizCodeBo);
        //2. 构造入库参数
        List<BizCodeConfig> addedBizCodeConfigList = buildBizCodeConfigList(bizCodeBo);
        // bpm 流程没有开启直接入库保存日志
        if (!paymentSwitchConfig.getBpmSwitch()){
            // 保存入库
            bizCodeRepository.batchInsert(addedBizCodeConfigList);
            // 记录日志
            Map<String, BizCodeLogDTO> logDataMap = MgrLogDTOBuilder.buildBizCodeLogDTOMap(addedBizCodeConfigList);
            saveTransLog(bizCodeBo.getBizCode(),ActionTypes.ADD,BIZ_CODE_ADD_ACTION_DESC,bizCodeBo.getCreatedBy(),null,logDataMap);
            payConfigCacheService.clearAll();
            return;
        }
        // BPM 流程
        // 查询是否有未完成的bpm审批的支付策略码添加
        // 查询该商户号是否有未完成的 更新bpm请求
        BpmTransBo bpmTransBo = new BpmTransBo();
        bpmTransBo.setBizSerial(bizCodeBo.getBizCode());
        bpmTransBo.setBizDimension(BIZCODE_ADD_BIZ_DIMENSION);
        bpmTransBo.setBpmProcessKey(BIZCODE_CONFIG_PROCESS_KEY);
        List<BpmTransBo>  bpmTransBoList = bpmService.queryByBpmTransBo(bpmTransBo);
        if (CollectionUtil.isNotEmpty(bpmTransBoList)){
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.BIZCODE_BPM_PROCESSING);
        }
        BizInfo bizInfo = buildBizInfo(BIZCODE_ADD_BIZ_DIMENSION,bizCodeBo.getCreatedBy(),bizCodeBo.getBizCode(),addedBizCodeConfigList);
        String issue = String.format(BIZCODE_ADD_ISSUE,bizCodeBo.getCreatedBy(), LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        ProcessInstanceReq processInstanceReq = buildProcessInstanceReq(addedBizCodeConfigList,null,issue,BIZCODE_ADD_DESCRIPTION,BIZCODE_ADD_SUMMARY,ADD_OPERATION_TYPE);
        bpmService.synSubmitProcess(processInstanceReq,bizInfo);

    }

    @Override
    public void updateBizCodeConfig(BizCodeBo bizCodeBo) {
        List<BizCodeConfig> bizCodeConfigList = bizCodeRepository.selectBizCodeConfigByBizCodeList(Lists.newArrayList(bizCodeBo.getBizCode()));
        if (CollectionUtil.isEmpty(bizCodeConfigList)){
            throw ExceptionUtils.newClientException(BIZCODE_ADD_ERROR,"bizCode不存在");
        }
        validateBeforUpdate(bizCodeBo,bizCodeConfigList);
        String bizName = bizCodeConfigList.get(0).getBizName();
        // 1. 构造更新数据
        List<BizCodeConfig> updatedBizCodeConfigList = findUpdatedFormBizCodeReq(bizCodeBo);
        // 2. 构造新增的条目
        List<BizCodeConfig> addedBizCodeConfigList = findAddedFormBizCodeReq(bizCodeBo,bizName);
        // 3. 验证入库参数
        List<BizCodeConfig> verificationData = new ArrayList<>(updatedBizCodeConfigList.size() + addedBizCodeConfigList.size());
        verificationData.addAll(updatedBizCodeConfigList);
        verificationData.addAll(addedBizCodeConfigList);
        verificationUpdateData(verificationData);
        if (!paymentSwitchConfig.getBpmSwitch()){

            bizCodeRepository.combinationBatchUpdateAddDelete(addedBizCodeConfigList,null, updatedBizCodeConfigList);
            // 记录日志
            Map<String, BizCodeLogDTO> beforeData = MgrLogDTOBuilder.buildBizCodeLogDTOMap(bizCodeConfigList);
            List<BizCodeConfig> afterBizCodeConfigs = bizCodeRepository.selectBizCodeConfigByBizCodeList(Lists.newArrayList(bizCodeBo.getBizCode()));
            Map<String, BizCodeLogDTO> afterData = MgrLogDTOBuilder.buildBizCodeLogDTOMap(afterBizCodeConfigs);
            saveTransLog(bizCodeBo.getBizCode(),ActionTypes.UPDATE,BIZ_CODE_UPDATE_ACTION_DESC,bizCodeBo.getUpdatedBy(),beforeData,afterData);
            payConfigCacheService.clearAll();
            return;
        }
        // BPM 流程
        BpmTransBo bpmTransBo = new BpmTransBo();
        bpmTransBo.setBizSerial(bizCodeBo.getBizCode());
        bpmTransBo.setBizDimension(BIZCODE_UPDATE_BIZ_DIMENSION);
        bpmTransBo.setBpmProcessKey(BIZCODE_CONFIG_PROCESS_KEY);
        List<BpmTransBo>  bpmTransBoList = bpmService.queryByBpmTransBo(bpmTransBo);
        if (CollectionUtil.isNotEmpty(bpmTransBoList)){
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.BIZCODE_BPM_PROCESSING);
        }
        BizInfo bizInfo = buildBizInfo(BIZCODE_UPDATE_BIZ_DIMENSION,bizCodeBo.getUpdatedBy(),bizCodeBo.getBizCode(),verificationData);
        String issue = String.format(BIZCODE_UPDATE_ISSUE,bizCodeBo.getUpdatedBy(), LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        Object diy = bildDiy(bizCodeConfigList,addedBizCodeConfigList,updatedBizCodeConfigList);
        ProcessInstanceReq processInstanceReq = buildProcessInstanceReq(updatedBizCodeConfigList,diy,issue,BIZCODE_UPDATE_DESCRIPTION,BIZCODE_UPDATE_SUMMARY,UPDATE_OPERATION_TYPE);
        bpmService.synSubmitProcess(processInstanceReq,bizInfo);
    }

    @Override
    public BizCodeBo getBizCodeConfigDetail(String bizCode) {
        BizCodeBo result = new BizCodeBo();
        List<BizCodeConfig> bizCodeConfigList = bizCodeRepository.selectBizCodeConfigByBizCodeList(Lists.newArrayList(bizCode));
        if (CollectionUtil.isEmpty(bizCodeConfigList)){
            throw ExceptionUtils.newClientException(BIZCODE_ADD_ERROR,"bizCode不存在");
        }
        BeanUtils.copyProperties(bizCodeConfigList.get(0),result);

        List<BizCodeBo.PayChannel> payChannelList = new ArrayList<>(bizCodeConfigList.size());
        result.setPayChannelList(payChannelList);

        Map<String,String> payChannelNameBufferMap = new HashMap<>();
        Map<String,String> channelBizTypeMap = getChannelBizTypeEnZhMapping();
        bizCodeConfigList.forEach(bizCodeConfig -> {
            BizCodeBo.PayChannel payChannel = new BizCodeBo.PayChannel();
            BeanUtils.copyProperties(bizCodeConfig,payChannel);
            if (ObjectUtils.isNotEmpty(bizCodeConfig.getShareMerchInfos())){
                String shareMerchInfosJsonStr = JSON.toJSONString(bizCodeConfig.getShareMerchInfos());
                BizCodeBo.ShareMerchInfos shareMerchInfos = JSON.parseObject(shareMerchInfosJsonStr, BizCodeBo.ShareMerchInfos.class);
                payChannel.setShareMerchInfos(shareMerchInfos);
            }
            // 设置中文翻译
            String payChannelName = getPayChannelName(payChannel.getPayChannel().name(),payChannelNameBufferMap);
            payChannel.setPayChannelName(payChannelName);
            // 设置功能中文翻译
            payChannel.setChannelBizTypeZh(channelBizTypeMap.get(payChannel.getChannelBizType().name()));
            payChannel.setShareMerch(bizCodeConfig.isShareMerch());
            payChannel.setJointMerch(bizCodeConfig.isJointMerch());

            // 商户号信息
            MerchantIdInfo merchantIdInfo = merchantIdRepository.getByPayChannelAndMerchantId(payChannel.getPayChannel().name(),payChannel.getMerchantId());
            if (merchantIdInfo != null){
                // 商户号主体
                String merchantSubject = merchantIdInfo.getMerchantSubject();
                payChannel.setMerchantSubject(merchantSubject);
                // 商户号主体中文
                Map<String,String> merchantEnZhMapper = getMerchantEnZhMapper();
                payChannel.setMerchantSubjectZh(merchantEnZhMapper.get(merchantSubject));
            }

            payChannelList.add(payChannel);
        });
        payChannelList.sort(Comparator.comparing(payChannel -> {
            return payChannel.getPayChannel().name();
        }));
        return result;
    }

    /**
     * 获取商户号主体 枚举中英文映射关系
     * @return
     */
    private Map<String,String> getMerchantEnZhMapper(){
        List<EnumMapping> merchantSubject = Optional.ofNullable(paymentConfigs.getMgrCommonConfig()).map(CommonMgrConfig::getMerchantSubjectEnumMappingList).orElse(null);
        if (CollectionUtil.isNotEmpty(merchantSubject)){
            return merchantSubject.stream().collect(Collectors.toMap(EnumMapping::getTypeName, EnumMapping::getDesc));
        }
        return new HashMap<>();
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void bpmNoticeInfoProcessing(BpmTransBo bpmTransBo) {
        if (BIZCODE_ADD_BIZ_DIMENSION.equals(bpmTransBo.getBizDimension())){
            // 添加支付策略码配置
            addBizCodeConfig(bpmTransBo);
        }
        if (BIZCODE_UPDATE_BIZ_DIMENSION.equals(bpmTransBo.getBizDimension())){
            updateBizCodeConfig(bpmTransBo);
        }
        payConfigCacheService.clearAll();
    }

    private String getPayChannelName(List<String> payChannelList, Map<String,String> payChannelNameBuffer){
        StringBuilder nameBuffer = new StringBuilder();
        if (CollectionUtil.isEmpty(payChannelList)){
            return nameBuffer.toString();
        }
        payChannelList.forEach(payChannel -> {
            if (payChannelNameBuffer.containsKey(payChannel)){
                nameBuffer.append(payChannelNameBuffer.get(payChannel)).append(",");
            }else {
                PayChannelInfo payChannelInfo = payChannelRepository.selectByPayChannel(payChannel);
                if (payChannelInfo != null){
                    payChannelNameBuffer.put(payChannel,payChannelInfo.getPayChannelName());
                    nameBuffer.append(payChannelNameBuffer.get(payChannel)).append(",");
                }
            }
        });
        return nameBuffer.substring(0,nameBuffer.length()-1);
    }

    private String getPayChannelName(String payChannel,Map<String,String> payChannelNameBuffer){
        if (!payChannelNameBuffer.containsKey(payChannel)){
            PayChannelInfo payChannelInfo = payChannelRepository.selectByPayChannel(payChannel);
            if (payChannelInfo != null){
                payChannelNameBuffer.put(payChannel,payChannelInfo.getPayChannelName());
            }
        }
        return payChannelNameBuffer.get(payChannel);
    }

    // 请求参数逻辑验证
    private void verificationBizCodeAddReq(BizCodeBo bizCodeBo){
        Assert.hasText(bizCodeBo.getCreatedBy(),"createdBy不能为空");
        validator.validate(bizCodeBo);
        List<BizCodeConfig> bizCodeConfigList = bizCodeRepository.queryBizCodeByCode(bizCodeBo.getBizCode(), null);
        if (CollectionUtil.isNotEmpty(bizCodeConfigList)) {
            throw new CjjClientException(BIZ_CODE_CONFIG_SAVE_CODE, "bizCode已存在");
        }

        // 1. 校验支付渠道+功能+助贷平台配置不能重复
//        this.checkDuplicatePayFunction(bizCodeBo.getPayChannelList(),
//                e -> e.getPayChannel().name(),
//                e -> e.getChannelBizType().name());

        // 2. 如果选择了分账，所有支付渠道配置的分账都必须一致，不可以部分支付渠道选择分账给资方，部分支付渠道分账给平台；支付宝渠道不受此限制；
        Map<String,String> excludePayChannel = Optional.ofNullable(paymentConfigs.getMgrCommonConfig()).map(CommonMgrConfig::getExcludePayChannel).orElse(new HashMap<String,String>());
        // 过滤出所有的选择了分账的渠道信息
        List<BizCodeBo.PayChannel> payChannelList = bizCodeBo.getPayChannelList().stream().filter(payChannel -> {
            // 如果是不验证的支付渠道可以直接排除
            if (excludePayChannel.containsKey(payChannel.getPayChannel().name())){
                return false;
            }
            // 只有功能字段选择了“协议支付”/“代扣”，分账才可以选择是
            if (ObjectUtils.isEmpty(payChannel.getShareMerch()) || !payChannel.getShareMerch()){
                return false;
            }
            if (ObjectUtils.isEmpty(payChannel.getShareMerchInfos()) || CollectionUtil.isEmpty(payChannel.getShareMerchInfos().getMulShareInfos())){
                throw new CjjClientException(BIZ_CODE_CONFIG_SPLIT_CHECK_ERROR, "选择分账后分账信息不能为空");
            }
            // 是否是协议支付和代扣
            boolean flag = BizTypeEnum.CONTRACT_WITHHOLD.name().equals(payChannel.getChannelBizType().name()) || BizTypeEnum.WITHHOLD.name().equals(payChannel.getChannelBizType().name());
            if (!flag){
                throw new CjjClientException(BIZ_CODE_CONFIG_SPLIT_CHECK_ERROR, "分账必须勾选代扣或协议支付");
            }
            return true;
        }).collect(Collectors.toList());

        if (CollectionUtil.isEmpty(payChannelList)){
            return;
        }

        // 所有支付渠道配置的分账都必须一致
        // 获取第一个分账渠道的分账信息,与其他渠道对比
        BizCodeBo.PayChannel firstPayChannel = payChannelList.get(0);
        Set<String> shareCodeSet = firstPayChannel.getShareMerchInfos().getMulShareInfos().stream().map(BizCodeBo.ShareMerchInfo::getShareCode).collect(Collectors.toSet());
        payChannelList.forEach(payChannel -> {
            payChannel.getShareMerchInfos().getMulShareInfos().forEach(shareMerchInfo -> {
                if (!shareCodeSet.contains(shareMerchInfo.getShareCode())){
                    throw ExceptionUtils.newClientException(BIZCODE_ADD_ERROR,"所有支付渠道分账对象必须相同");
                }
            });
        });

        // 代付联合贷配置相关校验
        this.checkJointMerchPayConfigFunction(bizCodeBo.getPayChannelList());
    }


    private void verificationUpdateData(List<BizCodeConfig> allBizCodeConfigList){
        // 1. 如果选择了分账，所有支付渠道配置的分账都必须一致，不可以部分支付渠道选择分账给资方，部分支付渠道分账给平台；支付宝渠道不受此限制；
        if (CollectionUtil.isEmpty(allBizCodeConfigList)){
            return;
        }

        // 2. 校验支付渠道+功能+助贷平台配置不能重复
//        this.checkDuplicatePayFunction(allBizCodeConfigList,
//                e -> e.getPayChannel().name(),
//                e -> e.getChannelBizType().name());

        // 开启分账的配置 排除调 不受此限制的支付渠道,比如：支付宝，不受限制的支付渠道在conf-plus 中配置
        Map<String,String> excludePayChannel = Optional.ofNullable(paymentConfigs.getMgrCommonConfig()).map(CommonMgrConfig::getExcludePayChannel).orElse(new HashMap<>());
        List<BizCodeConfig> shareBizCodeList = allBizCodeConfigList.stream().filter(bizCodeConfig -> {

            // 只有功能字段选择了“协议支付”/“代扣”，分账才可以选择是
            if (!bizCodeConfig.isShareMerch()){
                return false;
            }
            if (ObjectUtils.isEmpty(bizCodeConfig.getShareMerchInfos()) || CollectionUtil.isEmpty(bizCodeConfig.getShareMerchInfos().getMulShareInfos())){
                throw new CjjClientException(BIZ_CODE_CONFIG_SPLIT_CHECK_ERROR, "选择分账后分账信息不能为空");
            }

            // 只有功能字段选择了“代付”，联合贷才可以选择是
            if (!bizCodeConfig.isJointMerch()){
                return false;
            }
            if (ObjectUtils.isEmpty(bizCodeConfig.getShareMerchInfos()) || CollectionUtil.isEmpty(bizCodeConfig.getShareMerchInfos().getJointMerchPayConfigInfoList())){
                throw new CjjClientException(BIZ_CODE_CONFIG_SPLIT_CHECK_ERROR, "联合贷选择分账后分账信息不能为空");
            }
            // 如果是不验证的支付渠道可以直接排除
            if (excludePayChannel.containsKey(bizCodeConfig.getPayChannel().name())){
                return false;
            }
            // 是否是协议支付和代扣
            boolean flag = BizTypeEnum.CONTRACT_WITHHOLD.name().equals(bizCodeConfig.getChannelBizType().name()) || BizTypeEnum.WITHHOLD.name().equals(bizCodeConfig.getChannelBizType().name());
            if (!flag){
                throw new CjjClientException(BIZ_CODE_CONFIG_SPLIT_CHECK_ERROR, "分账必须勾选代扣或协议支付");
            }
            return true;
        }).collect(Collectors.toList());

        if (CollectionUtil.isEmpty(shareBizCodeList)){
            return;
        }
        // 获取第一个分账渠道的分账信息,与其他渠道对比
        Set<String> shareCodeSet =  shareBizCodeList.get(0).getShareMerchInfos().getMulShareInfos().stream().map(MulShareInfo::getShareCode).collect(Collectors.toSet());
        // 遍历所有渠道的分账配置看是否与第一个配置相同
        shareBizCodeList.forEach(bizCodeConfig -> {
            bizCodeConfig.getShareMerchInfos().getMulShareInfos().forEach(shareMerchInfo -> {
                if (!shareCodeSet.contains(shareMerchInfo.getShareCode())){
                    throw ExceptionUtils.newClientException(BIZCODE_ADD_ERROR,"所有支付渠道分账对象必须相同");
                }
            });
        });
    }

    private <T> void checkDuplicatePayFunction(List<T> bizCodePayChannels, Function<T, String> payChannelGetter,
            Function<T, String> channelBizTypeGetter) {

        // 1. 同支付渠道+功能,不存在多条记录
        ArrayListValuedHashMap<String, String> payFunctionMap = new ArrayListValuedHashMap<>();
        bizCodePayChannels.forEach(bizCodeConfig -> {
            String payChannel = payChannelGetter.apply(bizCodeConfig);
            String channelBizType = channelBizTypeGetter.apply(bizCodeConfig);

            String groupKey = String.join(",", payChannel, channelBizType);
            payFunctionMap.put(groupKey, "");

            List<String> entries = payFunctionMap.get(groupKey);
            if (entries.size() > 1) {
                throw ExceptionUtils.newClientException(BIZCODE_ADD_ERROR, "相同支付渠道+功能：" + groupKey + "，不允许存在多条相同的记录");
            }
        });
    }

    /**
     * 如果选择联合付款，则分账信息不能为空
     *
     * @param payChannelList 渠道配置信息列表
     */
    public void checkJointMerchPayConfigFunction(List<BizCodeBo.PayChannel> payChannelList) {
        payChannelList.forEach(bizCodePayChannelInfo -> {
            if (bizCodePayChannelInfo.getJointMerch() == null
                    || BooleanUtils.isFalse(bizCodePayChannelInfo.getJointMerch())) {
                return;
            }

            if (bizCodePayChannelInfo.getShareMerchInfos() == null
                    || CollectionUtils.isEmpty(bizCodePayChannelInfo.getShareMerchInfos().getJointMerchPayConfigInfoList())) {
                throw ExceptionUtils.newClientException(BIZCODE_ADD_ERROR, "选择联合支付时，分账信息不能为空");
            }
        });
    }



    /**
     * 获取商户号主体 枚举中英文映射关系
     * @return map
     */
    private Map<String,String> getChannelBizTypeEnZhMapping(){
        List<EnumMapping> channelBizTypeEnumMappingList = Optional.ofNullable(paymentConfigs.getMgrCommonConfig()).map(CommonMgrConfig::getChannelBizTypeEnumMappingList).orElse(null);
        if (CollectionUtil.isNotEmpty(channelBizTypeEnumMappingList)){
            return channelBizTypeEnumMappingList.stream().collect(Collectors.toMap(EnumMapping::getTypeName, EnumMapping::getDesc));
        }
        return new HashMap<>();
    }


    private PageResp<BizCodeBo> buildPageResp(Page page, List<BizCodeBo> bizCodeBoList, BizCodeBo bizCodeBo){
        // 排序
        Comparator comparator = Comparator.comparing(BizCodeBo::getBizName);
        if ("bizCode".equals(bizCodeBo.getSort())){
            comparator = Comparator.comparing(BizCodeBo::getBizCode);
        }
        if ("desc".equals(bizCodeBo.getOrder())){
            comparator = comparator.reversed();
        }
        bizCodeBoList.sort(comparator);
        return PageResp.<BizCodeBo>builder()
                .data(bizCodeBoList)
                .pageNum(page.getPageNum())
                .totalPage(page.getPages())
                .total(page.getTotal())
                .build();
    }

    private List<BizCodeBo> buildBizCodeBoList(List<BizCodeConfig> bizCodeConfigList){
        List<BizCodeBo> bizCodeBoList = new ArrayList<>(bizCodeConfigList.size());
        // 按照 bizCode 分组
        Map<String,List<BizCodeConfig>> bizCodeConfigMap = bizCodeConfigList.stream().collect(Collectors.groupingBy(BizCodeConfig::getBizCode));
        // 渠道名称临时缓存
        Map<String,String> payChannelNameMap = new HashMap<>();
        // 遍历数据补充额外信息
        bizCodeConfigMap.forEach((bizCode,bizCodeList) -> {
            BizCodeBo bizCodeBo = new BizCodeBo();
            bizCodeBo.setBizCode(bizCode);
            BizCodeConfig bizCodeConfig = bizCodeList.get(0);
            bizCodeBo.setBizName(bizCodeConfig.getBizName());
            List<String> payChannelList = bizCodeList.stream().filter(BizCodeConfig::getEnabled).map(BizCodeConfig::getPayChannel).map(PayChannelEnum::name).distinct().collect(Collectors.toList());
            String payChannelNames = getPayChannelName(payChannelList,payChannelNameMap);
            bizCodeBo.setPayChannelNames(payChannelNames);
            bizCodeBoList.add(bizCodeBo);
        });
        return bizCodeBoList;
    }

    private List<BizCodeConfig> buildBizCodeConfigList(BizCodeBo bizCodeBo){
        List<BizCodeConfig> addedBizCodeConfigList = new ArrayList<>();
        bizCodeBo.getPayChannelList().forEach(payChannel -> {
            BizCodeConfig bizCodeConfig = new BizCodeConfig();
            BeanUtils.copyProperties(bizCodeBo,bizCodeConfig);
            BeanUtils.copyProperties(payChannel,bizCodeConfig);

            // 分账信息
            BizCodeConfig.ShareMerchInfos shareMerchInfos = buildShareMerchInfos(payChannel);
            bizCodeConfig.setShareMerchInfos(shareMerchInfos);

            MerchantIdInfo merchantIdInfo = merchantIdRepository.getByPayChannelAndMerchantId(payChannel.getPayChannel().name(),payChannel.getMerchantId());
            if (merchantIdInfo == null){
                throw ExceptionUtils.newClientException(BIZCODE_ADD_ERROR,"支付渠道" + payChannel.getPayChannel() + "与商户号" + payChannel.getMerchantId() + "不匹配");
            }
            //  以下字段中数据库中都有非空约束，部分有默认值设置空字符串
            bizCodeConfig.setMerchantName(merchantIdInfo.getMerchantName());
            bizCodeConfig.fetchExtend();
            bizCodeConfig.setUpdatedBy(bizCodeBo.getCreatedBy());
            bizCodeConfig.setEdition(1);
            bizCodeConfig.setBizDesc("");
            bizCodeConfig.setCreatedBy(bizCodeBo.getCreatedBy());
            addedBizCodeConfigList.add(bizCodeConfig);
        });
        return addedBizCodeConfigList;
    }

    /**
     * 构建分账方信息
     *
     * @param payChannel 渠道配置信息
     * @return 分账商户号信息
     */
    private BizCodeConfig.ShareMerchInfos buildShareMerchInfos(BizCodeBo.PayChannel payChannel) {
        BizCodeBo.ShareMerchInfos shareMerchInfosReq = payChannel.getShareMerchInfos();
        if (Objects.isNull(shareMerchInfosReq)) {
            return null;
        }
        if (BooleanUtils.isFalse(payChannel.getShareMerch())
                && BooleanUtils.isFalse(payChannel.getJointMerch())) {
            // 无分账信息
            return null;
        }
        if (CollectionUtils.isEmpty(shareMerchInfosReq.getMulShareInfos())
                && CollectionUtils.isEmpty(shareMerchInfosReq.getJointMerchPayConfigInfoList())) {
            // 无分账信息
            return null;
        }

        String shareMerchInfoJsonStr = JSON.toJSONString(payChannel.getShareMerchInfos());
        return JSON.parseObject(shareMerchInfoJsonStr, BizCodeConfig.ShareMerchInfos.class);
    }

    private  List<BizCodeConfig> findUpdatedFormBizCodeReq(BizCodeBo bizCodeBo){
        List<BizCodeConfig> updatedBizCodeConfigList = new ArrayList<>();
        bizCodeBo.getPayChannelList().forEach(payChannel -> {
            if (ObjectUtils.isEmpty(payChannel.getId())){
                return;
            }
            BizCodeConfig bizCodeConfig =  bizCodeRepository.selectBizCodeConfigById(payChannel.getId());
            if (ObjectUtils.isEmpty(bizCodeConfig)){
                throw ExceptionUtils.newClientException(BIZCODE_ADD_ERROR,"id为"+payChannel.getId()+"的记录不存在");
            }
            BeanUtils.copyProperties(bizCodeBo,bizCodeConfig,"bizCode","createdBy");
            BeanUtils.copyProperties(payChannel,bizCodeConfig,"id");

            // 分账方信息
            BizCodeConfig.ShareMerchInfos shareMerchInfosReq = buildShareMerchInfos(payChannel);
            bizCodeConfig.setShareMerchInfos(shareMerchInfosReq);

            bizCodeConfig.setUpdatedBy(bizCodeBo.getUpdatedBy());
            updatedBizCodeConfigList.add(bizCodeConfig);
        });
        return updatedBizCodeConfigList;
    }

    private List<BizCodeConfig> findAddedFormBizCodeReq(BizCodeBo bizCodeBo,String bizName){
        List<BizCodeConfig> addedBizCodeConfigList = new ArrayList<>();
        bizCodeBo.getPayChannelList().forEach(payChannel -> {
            // 没有id 的新增一条
            if (ObjectUtils.isNotEmpty(payChannel.getId())){
                return;
            }
            BizCodeConfig bizCodeConfig = new BizCodeConfig();
            BeanUtils.copyProperties(bizCodeBo,bizCodeConfig);
            BeanUtils.copyProperties(payChannel,bizCodeConfig);

            // 分账方信息
            BizCodeConfig.ShareMerchInfos shareMerchInfosReq = buildShareMerchInfos(payChannel);
            bizCodeConfig.setShareMerchInfos(shareMerchInfosReq);

            MerchantIdInfo merchantIdInfo = merchantIdRepository.getByPayChannelAndMerchantId(payChannel.getPayChannel().name(),payChannel.getMerchantId());
            if (merchantIdInfo == null){
                throw ExceptionUtils.newClientException(BIZCODE_ADD_ERROR,"支付渠道" + payChannel.getPayChannel() + "与商户号" + payChannel.getMerchantId() + "不匹配");
            }
            //  以下字段中数据库中都有非空约束，部分有默认值设置空字符串
            bizCodeConfig.setMerchantName(merchantIdInfo.getMerchantName());
            //  以下字段中数据库中都有非空约束，部分有默认值设置空字符串
            bizCodeConfig.fetchExtend();
            bizCodeConfig.setUpdatedBy(bizCodeBo.getUpdatedBy());
            bizCodeConfig.setEdition(1);
            bizCodeConfig.setBizDesc("");
            bizCodeConfig.setCreatedBy(bizCodeBo.getUpdatedBy());
            bizCodeConfig.setBizName(bizName);
            addedBizCodeConfigList.add(bizCodeConfig);

        });
        return addedBizCodeConfigList;
    }

    private void saveTransLog(String bizNo,String actionTypes,String actionDesc,String createdBy,Map<String, BizCodeLogDTO> beforeData,Map<String, BizCodeLogDTO> afterData){
        TradeLog tradeLog = TradeLog.builder()
                .bizType(BIZ_CODE_BIZ_TYPE)
                .bizNo(bizNo)
                .action(actionTypes)
                .actionDesc(actionDesc)
                .systemCode(SYSTEM_CODE)
                .createdBy(createdBy)
                .updatedBy(createdBy)
                .remark(JSON.toJSONString(FieldCompareUtil.compareFields3(beforeData,afterData,new String[]{"id"})))
                .build();
        tradeLogService.addLog(tradeLog);
    }

    private void saveTransLog(String bizNo,String actionTypes,String actionDesc,String createdBy,Map<String, BizCodeLogDTO> beforeData,Map<String, BizCodeLogDTO> afterData,Map<String,Object> extraRemarks){
        Map<String,Map<String,?>> beforeAndAfterMap = FieldCompareUtil.compareFields3(beforeData,afterData,new String[]{"id"});
        Map<String,Object> remarkMap = new HashMap<>();
        remarkMap.putAll(beforeAndAfterMap);
        if (Objects.nonNull(extraRemarks)){
            remarkMap.putAll(extraRemarks);
        }
        TradeLog tradeLog = TradeLog.builder()
                .bizType(BIZ_CODE_BIZ_TYPE)
                .bizNo(bizNo)
                .action(actionTypes)
                .actionDesc(actionDesc)
                .systemCode(SYSTEM_CODE)
                .createdBy(createdBy)
                .updatedBy(createdBy)
                .remark(JSON.toJSONString(remarkMap))
                .build();
        tradeLogService.addLog(tradeLog);
    }

    private void validateBeforUpdate(BizCodeBo bizCodeBo,List<BizCodeConfig> bizCodeConfigList){
        validator.validate(bizCodeBo);
    }


    private BizInfo buildBizInfo(String bizDimension,String bizOwner,String bizSerial,Object bizData){
        BizInfo bizInfo = new BizInfo();
        bizInfo.setBizDimension(bizDimension);
        bizInfo.setBizOwner(bizOwner);
        bizInfo.setBizSerial(bizSerial);
        bizInfo.setBizData(JSON.toJSONString(bizData));
        return bizInfo;
    }
    private ProcessInstanceReq buildProcessInstanceReq(List<BizCodeConfig> bizCodeConfigList, Object diy, String issue, String description, String summary,String operationType){
        Map<String, Object> variables = new HashMap<>();
        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                // 流程唯一标识，必填
                .processKey(BIZCODE_CONFIG_PROCESS_KEY)
                // 任务标题组合格式：发起人姓名+日期+发起的【工单名称】，例如：刘威2019-12-31发起的【数据下载审批】流程
                .issue(issue)
                // 任务描述
                .description(description)
                //任务简要说明（用于移动端显示）
                .summary(summary)
                // 任务过期时间，Date类型
                // 流程变量，这些数据会在回调的时候全部返回
                .variables(variables)
                .build();
        // 主表数据放到dataMap里面 K—表字段名
        Map<String, Object> dataMap = buildDataMap(bizCodeConfigList,operationType);
        variables.put("dataMap",dataMap);
        variables.put("startUid",ParameterThreadLocal.getUid());
        if (ADD_OPERATION_TYPE.equals(operationType)){
            Map<String,Object> data = new HashMap<>();
            List<Object> zDataList = new ArrayList<>();
            zDataList.add(data);
            data.put("BO_EU_OS_ZFCLMPZZB",buildZData(bizCodeConfigList));
            variables.put("zdata", zDataList);
        }
        // 自定义格式
        List<Object> diyList = new ArrayList<>(1);
        Map<String,Object> diyMap = new HashMap<>();
        diyMap.put("children",diy);
        // groupName 无含义可以任意写,BPM 对接段要求传值
        // applyDate 取当前时间戳就行
        diyMap.put("applyDate",System.currentTimeMillis());
        diyMap.put("groupName","支付策略配置");
        diyList.add(diyMap);
        variables.put("diy", diyList);
        return processInstanceReq;
    }

    private Map<String,Object> buildDataMap(List<BizCodeConfig> bizCodeConfigList,String operationType){
        Map<String,Object> dataMap = new HashMap<>(4);
        if (CollectionUtil.isEmpty(bizCodeConfigList)){
            return dataMap;
        }
        BizCodeConfig bizCodeConfig = bizCodeConfigList.get(0);
        dataMap.put("OPERATIONTYPE",operationType);
        dataMap.put("CONFIGURATIONOBJECT",bizCodeConfig.getBizName());
        dataMap.put("TRADINGCODE",bizCodeConfig.getBizCode());
        dataMap.put("REMARK",bizCodeConfig.getRemark());
        return dataMap;
    }

    private List<Map<String,Object>> buildZData(List<BizCodeConfig> bizCodeConfigList){
        if (CollectionUtil.isEmpty(bizCodeConfigList)){
            return new ArrayList<>();
        }
        List<Map<String,Object>> zdata = new ArrayList<>(bizCodeConfigList.size());
        bizCodeConfigList.forEach(bizCodeConfig -> {
            Map<String,Object> dataMap = new HashMap<>();
            dataMap.put("PAYMENTWAY",bizCodeConfig.getPayChannel().getCaption());
            dataMap.put("BUSINESSNO",bizCodeConfig.getMerchantId());
            dataMap.put("FUNCTION",bizCodeConfig.getChannelBizType().getMessage());
            dataMap.put("STATUS",bizCodeConfig.getEnabled() ? "启用":"未启用");
            dataMap.put("ISSPLITACCOUNTS",bizCodeConfig.getShareMerchTranslate());
            StringBuilder merchantAccountnumber = buildMerchantAccountNumber(bizCodeConfig);
            dataMap.put("MERCHANTACCOUNTNUMBER",merchantAccountnumber.toString());
            zdata.add(dataMap);
        });
        return zdata;
    }


    private StringBuilder buildMerchantAccountNumber(BizCodeConfig bizCodeConfig){
        StringBuilder stringBuilder = new StringBuilder();
        if (ObjectUtils.isEmpty(bizCodeConfig.getShareMerchInfos()) || CollectionUtils.isEmpty(bizCodeConfig.getShareMerchInfos().getMulShareInfos())){
            return stringBuilder;
        }
        bizCodeConfig.getShareMerchInfos().getMulShareInfos().forEach(mulShareInfo -> {
            String shareDesc = ShareCodeEnum.valueOf(mulShareInfo.getShareCode()).getDesc();
            stringBuilder.append(shareDesc).append(":")
                    .append(mulShareInfo.getMerchantId()).append("\n");
        });
        return stringBuilder;
    }

    private Object bildDiy(List<BizCodeConfig> beforeBizCodeConfigList,List<BizCodeConfig> addedBizCodeConfigList,List<BizCodeConfig> updatedBizCodeConfigList){
        List<BPMDiyDTO> diyDTOList = new ArrayList<>(addedBizCodeConfigList.size() + updatedBizCodeConfigList.size());
        Map<Long,BizCodeConfig> beforeBizCodeConfigMap = beforeBizCodeConfigList.stream().collect(Collectors.toMap(BizCodeConfig::getId, Function.identity()));
        Map<Long,BizCodeConfig> afterBizCodeConfigMap = updatedBizCodeConfigList.stream().collect(Collectors.toMap(BizCodeConfig::getId, Function.identity()));
        beforeBizCodeConfigMap.forEach((key,value) -> {
            BizCodeConfig bizCodeConfig = afterBizCodeConfigMap.get(key);
            buildBPMDiyDTO(diyDTOList,value,bizCodeConfig);
        });
        addedBizCodeConfigList.forEach(bizCodeConfig -> {
            buildBPMDiyDTO(diyDTOList,bizCodeConfig);
        });
        return diyDTOList;
    }

    private void buildBPMDiyDTO(List<BPMDiyDTO> diyDTOList, BizCodeConfig beforeBizCodeConfig, BizCodeConfig afterBizCodeConfig) {
        if (beforeBizCodeConfig.compareField(afterBizCodeConfig)) {
            return;
        }
        buildMerchantDiyDTO(diyDTOList, beforeBizCodeConfig.getPayChannel().getCaption(), afterBizCodeConfig.getPayChannel().getCaption(), "支付渠道");
        buildMerchantDiyDTO(diyDTOList, beforeBizCodeConfig.getShareMerchTranslate(), afterBizCodeConfig.getShareMerchTranslate(), "是否分账");
        buildMerchantDiyDTO(diyDTOList, beforeBizCodeConfig.getChannelBizType().getMessage(), afterBizCodeConfig.getChannelBizType().getMessage(), "功能");
        buildMerchantDiyDTO(diyDTOList, beforeBizCodeConfig.getMerchantId(), afterBizCodeConfig.getMerchantId(), "商户号");
        buildMerchantDiyDTO(diyDTOList, beforeBizCodeConfig.getEnabled() ? "启用" : "禁用", afterBizCodeConfig.getEnabled() ? "启用" : "禁用", "状态");
        StringBuilder beforeMerchantAccountnumber = buildMerchantAccountNumber(beforeBizCodeConfig);
        StringBuilder afterMerchantAccountnumber = buildMerchantAccountNumber(afterBizCodeConfig);
        buildMerchantDiyDTO(diyDTOList, beforeMerchantAccountnumber.toString(), afterMerchantAccountnumber.toString(), "分账商户号");
    }

    private void buildBPMDiyDTO(List<BPMDiyDTO> diyDTOList, BizCodeConfig afterBizCodeConfig) {
        buildMerchantDiyDTO(diyDTOList, "", afterBizCodeConfig.getPayChannel().getCaption(), "支付渠道");
        buildMerchantDiyDTO(diyDTOList, "", afterBizCodeConfig.getShareMerchTranslate(), "是否分账");
        buildMerchantDiyDTO(diyDTOList, "", afterBizCodeConfig.getChannelBizType().getMessage(), "功能");
        buildMerchantDiyDTO(diyDTOList, "", afterBizCodeConfig.getMerchantId(), "商户号");
        buildMerchantDiyDTO(diyDTOList, "", afterBizCodeConfig.getEnabled() ? "启用" : "禁用", "状态");
        StringBuilder afterMerchantAccountnumber = buildMerchantAccountNumber(afterBizCodeConfig);
        buildMerchantDiyDTO(diyDTOList, "", afterMerchantAccountnumber.toString(), "分账商户号");
    }

    private void buildMerchantDiyDTO(List<BPMDiyDTO> bpmDiyDTOList , String oldValue, String newValue, String columnName){
        bpmDiyDTOList.add(BPMDiyDTO.build(oldValue, newValue, columnName));
    }



    private void addBizCodeConfig(BpmTransBo bpmTransBo){
        List<BizCodeConfig> bizCodeConfigList = JSON.parseArray(bpmTransBo.getBizData(), BizCodeConfig.class);
        if (CollectionUtils.isEmpty(bizCodeConfigList)){
            return;
        }
        bizCodeRepository.batchInsert(bizCodeConfigList);
        // 记录日志
        Map<String, BizCodeLogDTO> logDataMap = MgrLogDTOBuilder.buildBizCodeLogDTOMap(bizCodeConfigList);
        BizCodeConfig bizCodeConfig = bizCodeConfigList.get(0);
        Map<String,Object> extraMap = buildTradeLogExtraMap(bpmTransBo);
        saveTransLog(bizCodeConfig.getBizCode(),ActionTypes.ADD,BIZ_CODE_ADD_ACTION_DESC,bizCodeConfig.getCreatedBy(),null,logDataMap,extraMap);
    }

    private void updateBizCodeConfig(BpmTransBo bpmTransBo){
        List<BizCodeConfig> bizCodeConfigList = JSON.parseArray(bpmTransBo.getBizData(), BizCodeConfig.class);
        if (CollectionUtils.isEmpty(bizCodeConfigList)){
            return;
        }
        BizCodeConfig bizCodeConfig = bizCodeConfigList.get(0);
        List<BizCodeConfig> beforeBizCodeConfigs = bizCodeRepository.selectBizCodeConfigByBizCodeList(Lists.newArrayList(bizCodeConfig.getBizCode()));
        // 更新支付策略码配置
        List<BizCodeConfig> addedBizCodeConfigList = bizCodeConfigList.stream().filter(codeConfig -> ObjectUtils.isEmpty(codeConfig.getId())).collect(Collectors.toList());
        List<BizCodeConfig> updatedBizCodeConfigList = bizCodeConfigList.stream().filter(codeConfig -> ObjectUtils.isNotEmpty(codeConfig.getId())).collect(Collectors.toList());
        bizCodeRepository.combinationBatchUpdateAddDelete(addedBizCodeConfigList,null,updatedBizCodeConfigList);

        List<BizCodeConfig> afterBizCodeConfigs = bizCodeRepository.selectBizCodeConfigByBizCodeList(Lists.newArrayList(bizCodeConfig.getBizCode()));
        // 记录日志
        Map<String, BizCodeLogDTO> beforeData = MgrLogDTOBuilder.buildBizCodeLogDTOMap(beforeBizCodeConfigs);
        Map<String, BizCodeLogDTO> afterData = MgrLogDTOBuilder.buildBizCodeLogDTOMap(afterBizCodeConfigs);
        Map<String,Object> extraMap = buildTradeLogExtraMap(bpmTransBo);
        saveTransLog(bizCodeConfig.getBizCode(),ActionTypes.UPDATE,BIZ_CODE_UPDATE_ACTION_DESC,bizCodeConfig.getUpdatedBy(),beforeData,afterData,extraMap);

    }

    private Map<String,Object> buildTradeLogExtraMap(BpmTransBo bpmTransBo){
        String bpmResParam = bpmTransBo.getBpmResParam();
        BpmNoticeInfo bpmNoticeInfo = JSON.parseObject(bpmResParam, BpmNoticeInfo.class);
        Map<String,Object> extraMap = new HashMap<>(4);
        extraMap.put("orderNo",bpmNoticeInfo.getOrderNo());
        extraMap.put("manager",bpmNoticeInfo.getStartName());
        extraMap.put("reviewer",bpmTransBo.getManager());
        extraMap.put("finshAt",LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return extraMap;
    }



}
