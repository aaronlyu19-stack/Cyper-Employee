package cn.caijiajia.payment.service.manage.impl;

import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.PaymentSwitchConfig;
import cn.caijiajia.payment.common.configuration.entity.CommonMgrConfig;
import cn.caijiajia.payment.common.configuration.entity.EnumMapping;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.bo.manage.mgr.MerchantBo;
import cn.caijiajia.payment.domain.dto.*;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPayChannelRepository;
import cn.caijiajia.payment.service.common.cache.PayConfigCacheService;
import cn.caijiajia.payment.service.manage.MerchantConfigService;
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
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.payment.common.constant.BPMConstant.*;
import static cn.caijiajia.payment.service.constant.TransLogConstant.*;
import static cn.caijiajia.payment.util.FieldCompareUtil.AFTER;
import static cn.caijiajia.payment.util.FieldCompareUtil.BEFORE;

@Service
@Slf4j
public class MerchantConfigServiceImpl implements MerchantConfigService {
    @Autowired
    private PaymentConfigs paymentConfigs;
    @Autowired
    private PaymentSwitchConfig paymentSwitchConfig;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;
    @Autowired
    private ITradeLogService tradeLogService;
    @Autowired
    private BPMService bpmService;
    @Autowired
    private IMerchantIdRepository merchantIdRepository;
    @Autowired
    private IPayChannelRepository payChannelRepository;
    @Autowired
    private PayPropertyValidator validator;
    @Autowired
    private PayConfigCacheService payConfigCacheService;
    @Override
    public PageResp<MerchantBo> getMerchantConfigList(MerchantBo merchantBo) {
        List<MerchantBo> merchantListBoList = new ArrayList<>(merchantBo.getPageSize());
        String payChannel = "";
        if (ObjectUtils.isNotEmpty(merchantBo.getPayChannel())){
            payChannel = merchantBo.getPayChannel().name();
        }
        Page page = PageHelper.startPage(merchantBo.getPageNum(),merchantBo.getPageSize());
        List<MerchantIdInfo> merchantIdInfoList = merchantIdRepository.getEnabledMerchantIdInfoList(payChannel,merchantBo.getEnabled(),merchantBo.getMerchantSubject(),merchantBo.getSort(),merchantBo.getOrder());
        if (CollectionUtil.isEmpty(merchantIdInfoList)){
            return buildPageResp(page,merchantListBoList);
        }
        merchantListBoList = buildMerchantBoList(merchantIdInfoList);
        return buildPageResp(page,merchantListBoList);
    }

    @Override
    public void addMerchantConfig(MerchantBo merchantBo) {
        // 数据效验
        valiateBeforAdd(merchantBo);
        // 构造保存信息
        MerchantIdInfo merchantIdInfo = buildMerchantIdInfo(merchantBo);
        if (!paymentSwitchConfig.getBpmSwitch()){
            // 保存入库
            merchantIdRepository.insertBySelective(merchantIdInfo);
            // 记录日志
            // 构造记录日志结构体,日志信息,将 商户号配置中的扩展字段和json字符串展开为对象
            MerchantLogDTO afterMerchantLogDTO = MgrLogDTOBuilder.buildMerchantLogDTO(merchantIdInfo);
            MerchantLogDTO beforeMerchantLogDTO = new MerchantLogDTO();
            saveTransLog(MERCHANT_CONFIG_BIZ_TYPE,merchantBo.getMerchantId(),ActionTypes.ADD,MERCHANT_CONFIG_ADD_ACTION_DESC,merchantBo.getCreatedBy(),beforeMerchantLogDTO,afterMerchantLogDTO);
            payConfigCacheService.clearAll();
            return;
        }
        // BPM 流程
        // 查询是否有未完成的bpm审批的商户号添加
        BpmTransBo bpmTransBo = new BpmTransBo();
        bpmTransBo.setBizSerial(merchantBo.getMerchantId());
        bpmTransBo.setBizDimension(MERCHANT_ADD_BIZ_DIMENSION);
        bpmTransBo.setBpmProcessKey(MERCHANT_CONFIG_PROCESS_KEY);
        List<BpmTransBo>  bpmTransBoList = bpmService.queryByBpmTransBo(bpmTransBo);
        if (CollectionUtil.isNotEmpty(bpmTransBoList)){
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.MERCHANTID_BPM_PROCESSING);
        }
        BizInfo bizInfo = buildBizInfo(MERCHANT_ADD_BIZ_DIMENSION,merchantBo.getCreatedBy(),merchantBo.getMerchantId(),merchantIdInfo);
        String issue = String.format(MERCHANT_ADD_ISSUE,merchantBo.getCreatedBy(),LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        ProcessInstanceReq processInstanceReq = buildProcessInstanceReq(merchantBo,null,issue,MERCHANT_ADD_DESCRIPTION,MERCHANT_ADD_SUMMARY,ADD_OPERATION_TYPE);
        bpmService.synSubmitProcess(processInstanceReq,bizInfo);
    }

    @Override
    public void updateMerchantConfig(MerchantBo merchantBo) {
        // 数据效验
        valiateBeforUpdate(merchantBo);
        MerchantIdInfo beforeMerchantIdInfo = merchantIdRepository.getByPayChannelAndMerchantId(merchantBo.getPayChannel().name(),merchantBo.getMerchantId());
        if (!Optional.ofNullable(beforeMerchantIdInfo).isPresent()){
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.MERCHANTID_UPDATE_ERROR);
        }
        MerchantIdInfo updatedMerchantIdInfo = buildMerchantIdInfo(merchantBo,beforeMerchantIdInfo);
        if (!paymentSwitchConfig.getBpmSwitch()){
            // 入库更新
            merchantIdRepository.updateByPrimaryKeyWithBLOBs(updatedMerchantIdInfo);
            // 记录日志
            // 构造记录日志结构体,日志信息,将 商户号配置中的扩展字段和json字符串展开为对象
            MerchantLogDTO beforeMerchantLogDTO = MgrLogDTOBuilder.buildMerchantLogDTO(beforeMerchantIdInfo);
            MerchantLogDTO afterMerchantLogDTO = MgrLogDTOBuilder.buildMerchantLogDTO(updatedMerchantIdInfo);
            saveTransLog(MERCHANT_CONFIG_BIZ_TYPE,merchantBo.getMerchantId(),ActionTypes.UPDATE,BMERCHANT_CONFIG_UPDATE_ACTION_DESC,merchantBo.getUpdatedBy(),beforeMerchantLogDTO,afterMerchantLogDTO);
            payConfigCacheService.clearAll();
            return;
        }
        // 查询该商户号是否有未完成的 更新bpm请求
        BpmTransBo bpmTransBo = new BpmTransBo();
        bpmTransBo.setBizSerial(merchantBo.getMerchantId());
        bpmTransBo.setBizDimension(MERCHANT_UPDATE_BIZ_DIMENSION);
        bpmTransBo.setBpmProcessKey(MERCHANT_CONFIG_PROCESS_KEY);
        List<BpmTransBo>  bpmTransBoList = bpmService.queryByBpmTransBo(bpmTransBo);
        if (CollectionUtil.isNotEmpty(bpmTransBoList)){
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.MERCHANTID_BPM_PROCESSING);
        }
        BizInfo bizInfo = buildBizInfo(MERCHANT_UPDATE_BIZ_DIMENSION,merchantBo.getUpdatedBy(),merchantBo.getMerchantId(),updatedMerchantIdInfo);
        String issue = String.format(MERCHANT_UPDATE_ISSUE,merchantBo.getUpdatedBy(),LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        MerchantBo beforeMerchantBo = buildMerchantBo(beforeMerchantIdInfo);
        MerchantBo afterMerchantBo = buildMerchantBo(updatedMerchantIdInfo);
        List<BPMDiyDTO> diy = buildDiy(beforeMerchantBo,afterMerchantBo);
        ProcessInstanceReq processInstanceReq = buildProcessInstanceReq(merchantBo,diy,issue,MERCHANT_UPDATE_DESCRIPTION,MERCHANT_UPDATE_SUMMARY,UPDATE_OPERATION_TYPE);
        bpmService.synSubmitProcess(processInstanceReq,bizInfo);

    }

    @Override
    public MerchantBo getMerchantConfigDetail(String merchantId,String payChannel) {
        MerchantIdInfo merchantIdInfo =  merchantIdRepository.getByPayChannelAndMerchantId(payChannel,merchantId);
        if (!Optional.ofNullable(merchantIdInfo).isPresent()){
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.MERCHANTID_SELECT_ERROR);
        }
        MerchantBo merchantBo = buildMerchantBo(merchantIdInfo);
        return merchantBo;
    }


    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void bpmNoticeInfoProcessing(BpmTransBo bpmTransBo) {
        if (MERCHANT_ADD_BIZ_DIMENSION.equals(bpmTransBo.getBizDimension())){
            addMerchantConfig(bpmTransBo);
        }
        if (MERCHANT_UPDATE_BIZ_DIMENSION.equals(bpmTransBo.getBizDimension())){
            updateMerchantConfig(bpmTransBo);
        }
        payConfigCacheService.clearAll();
    }

    private MerchantBo buildMerchantBo(MerchantIdInfo merchantIdInfo){
        MerchantBo merchantBo = new MerchantBo();
        BeanUtils.copyProperties(merchantIdInfo,merchantBo);

        // 补充额外信息
        PayChannelInfo payChannelInfo = payChannelRepository.selectByPayChannel(merchantBo.getPayChannel().name());
        if (ObjectUtils.isNotEmpty(payChannelInfo)){
            merchantBo.setCustomizedArgument(payChannelInfo.getCustomizedArgument());
            merchantBo.setPayChannelName(payChannelInfo.getPayChannelName());
        }
        // 商户号主体 翻译
        Map<String,String> merchantEnZhMapper = getMerchantEnZhMapper();
        merchantBo.setMerchantSubjectZh(merchantEnZhMapper.get(merchantBo.getMerchantSubject()));

        // 扩展信息中的字段
        String extend = merchantIdInfo.getExtend();
        if (StringUtils.isNotBlank(extend)){
            MerchantIdExtendInfo extendInfo = JSON.parseObject(extend, MerchantIdExtendInfo.class);
            BeanUtils.copyProperties(extendInfo,merchantBo);
        }
        return merchantBo;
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


    // 处理请求参数中 json 字段信息
    private void dealConfigInfo(MerchantIdInfo merchantIdInfo){
        // 处理配置信息添加 module.edition 版本号
        if (StringUtils.isNotBlank(merchantIdInfo.getMerchantConfig())){
            Map<String, MerchantConfigDTO> configInfoMap = JSON.parseObject(merchantIdInfo.getMerchantConfig(),new TypeReference<HashMap<String, MerchantConfigDTO>>(){});
            if (ObjectUtils.allNotNull(configInfoMap) && !configInfoMap.isEmpty()){
                configInfoMap.forEach((key,value) -> {
                    if (PayChannelFieldType.FILE.name().equals(value.getType())){
                        if (ObjectUtils.allNotNull(value.getModule()) && value.getModule().getEdition() != null){
                            // 版本号加一
                            value.getModule().setEdition(value.getModule().getEdition() + 1);
                        }else {
                            value.setModule(new MerchantConfigModule(1));
                        }
                    }
                });
            }
            merchantIdInfo.setMerchantConfig(JSON.toJSONString(configInfoMap));
        }
        // config 加密处理
        if (StringUtils.isNotBlank(merchantIdInfo.getMerchantConfigEncrypt())){
            Map<String, MerchantConfigDTO> configEncryptInfoMap = JSON.parseObject(merchantIdInfo.getMerchantConfig(),new TypeReference<HashMap<String, MerchantConfigDTO>>(){});
            if (ObjectUtils.allNotNull(configEncryptInfoMap) && !configEncryptInfoMap.isEmpty()){
                configEncryptInfoMap.forEach((key,value) -> {
                    if (PayChannelFieldType.FILE.name().equals(value.getType())){
                        if (!StringUtils.isBlank(value.getValue())
                                && !value.getValue().startsWith(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX)) {
                            // kms 迁移文件类名称前面添加 encrypt_
                            value.setValue(StringUtils.join(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX, value.getValue()));
                        }
                        if (ObjectUtils.allNotNull(value.getModule()) && ObjectUtils.allNotNull(value.getModule().getEdition())){
                            // 版本号加一
                            value.getModule().setEdition(value.getModule().getEdition() + 1);
                        }else {
                            value.setModule(new MerchantConfigModule(1));
                        }
                    }
                });
            }
            merchantIdInfo.setMerchantConfigEncrypt(JSON.toJSONString(configEncryptInfoMap));
        }
    }

    /**
     * 复制数据库中的版本好作为请求参数,防止传入版本号不正确
     * @param beforeMerchantIdInfo
     * @param updatedMerchantIdInfo
     */
    private void copyModuleEdition(MerchantIdInfo beforeMerchantIdInfo,MerchantIdInfo updatedMerchantIdInfo){
        // 相同无改变说明只需要增加版本号
        // 更新版本号
        if (StringUtils.isBlank(updatedMerchantIdInfo.getMerchantConfig())){
            return;
        }
        Map<String, MerchantConfigDTO> oldConfig = JSON.parseObject(beforeMerchantIdInfo.getMerchantConfig(),new TypeReference<HashMap<String, MerchantConfigDTO>>(){});
        Map<String, MerchantConfigDTO> newConfig = JSON.parseObject(updatedMerchantIdInfo.getMerchantConfig(),new TypeReference<HashMap<String, MerchantConfigDTO>>(){});
        if (ObjectUtils.allNotNull(newConfig) && !newConfig.isEmpty()){
            newConfig.forEach((key,config) -> {
                if (oldConfig.containsKey(key)){
                    BeanUtils.copyProperties(oldConfig.get(key),config,"type","value");
                }
            });
        }
        updatedMerchantIdInfo.setMerchantConfig(JSON.toJSONString(newConfig));
    }

    private String getPayChannelName(String payChannel,Map<String,String> payChannelNameBuffer){
        if (!payChannelNameBuffer.containsKey(payChannel)){
            PayChannelInfo payChannelInfo = payChannelRepository.selectByPayChannel(payChannel);
            if (ObjectUtils.allNotNull(payChannelInfo)){
                payChannelNameBuffer.put(payChannel,payChannelInfo.getPayChannelName());
            }
        }
        return payChannelNameBuffer.get(payChannel);
    }

    private PageResp<MerchantBo> buildPageResp(Page page, List<MerchantBo> merchantListBoList){
        return PageResp.<MerchantBo>builder().totalPage(page.getPages())
                .pageNum(page.getPageNum())
                .total(page.getTotal())
                .data(merchantListBoList)
                .build();
    }

    private void valiateBeforAdd(MerchantBo merchantBo){
        Assert.hasText(merchantBo.getCreatedBy(),"createdBy不能为空");
        validator.validate(merchantBo);
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getByPayChannelAndMerchantId(merchantBo.getPayChannel().name(),merchantBo.getMerchantId());
        if (Optional.ofNullable(merchantIdInfo).isPresent()){
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.MERCHANTID_SAVE_ERROR);
        }
        PayChannelInfo payChannelInfo = payChannelRepository.selectByPayChannel(merchantBo.getPayChannel().name());
        if (ObjectUtils.isEmpty(payChannelInfo) || !payChannelInfo.getEnabled()){
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.PAYCHANNEL_NOT_FUND,merchantBo.getPayChannel());
        }
    }

    private void valiateBeforUpdate(MerchantBo merchantBo){
        Assert.hasText(merchantBo.getUpdatedBy(),"updatedBy不能为空");
        validator.validate(merchantBo);
    }


    private MerchantIdInfo buildMerchantIdInfo(MerchantBo merchantBo){
        MerchantIdInfo merchantIdInfo = new MerchantIdInfo();
        BeanUtils.copyProperties(merchantBo,merchantIdInfo,"id");
        // 构造完整参,生产 bpm 工单
        // 扩展信息
        MerchantIdExtendInfo tMerchantIdExtendInfo = new MerchantIdExtendInfo();
        BeanUtils.copyProperties(merchantBo,tMerchantIdExtendInfo);
        merchantIdInfo.setExtend(JSON.toJSONString(tMerchantIdExtendInfo));
        merchantIdInfo.setMerchantConfigEncrypt(merchantBo.getMerchantConfig());
        // 处理配置字段 json 信息
        dealConfigInfo(merchantIdInfo);
        merchantIdInfo.setUpdatedBy(merchantBo.getCreatedBy());
        // 以下字段数据库中不能为空
        merchantIdInfo.setMerchantDesc("");
        if (StringUtils.isBlank(merchantBo.getCondition())){
            merchantIdInfo.setCondition(new JSONObject().toJSONString());
        }
        if (StringUtils.isBlank(merchantBo.getMerchantConfig())){
            // 数据库中 merchantConfig 不能为空
            merchantIdInfo.setMerchantConfig("{}");
        }
        merchantIdInfo.setEdition(1);
        merchantIdInfo.setUpdatedBy(merchantBo.getCreatedBy());
        merchantIdInfo.setCreatedBy(merchantBo.getCreatedBy());
        merchantIdInfo.setUpdatedAt(new Date());
        merchantIdInfo.setCreatedAt(new Date());
        return merchantIdInfo;
    }
    private MerchantIdInfo buildMerchantIdInfo(MerchantBo merchantBo,MerchantIdInfo beforeMerchantIdInfo){
        MerchantIdInfo updatedMerchantIdInfo = new MerchantIdInfo();
        BeanUtils.copyProperties(beforeMerchantIdInfo,updatedMerchantIdInfo);
        BeanUtils.copyProperties(merchantBo,updatedMerchantIdInfo,"id","merchantId","payChannel","merchantSubject","createdBy","updatedBy");
        // 处理 版本号字段信
        copyModuleEdition(beforeMerchantIdInfo,updatedMerchantIdInfo);
        // 构造完整参,生产 bpm 工单
        // 扩展信息
        MerchantIdExtendInfo tMerchantIdExtendInfo = new MerchantIdExtendInfo();
        BeanUtils.copyProperties(merchantBo,tMerchantIdExtendInfo);
        updatedMerchantIdInfo.setExtend(JSON.toJSONString(tMerchantIdExtendInfo));
        updatedMerchantIdInfo.setMerchantConfigEncrypt(updatedMerchantIdInfo.getMerchantConfig());
        // 处理 merchantConfig 和 merchantConfigEncrypt 配置字段 json 信息
        dealConfigInfo(updatedMerchantIdInfo);
        if (StringUtils.isBlank(updatedMerchantIdInfo.getMerchantConfig())){
            // 数据库中 merchantConfig 不能为空
            updatedMerchantIdInfo.setMerchantConfig("{}");
        }
        updatedMerchantIdInfo.setUpdatedAt(new Date());
        updatedMerchantIdInfo.setUpdatedBy(merchantBo.getUpdatedBy());
        updatedMerchantIdInfo.setMerchantSubject(merchantBo.getMerchantSubject());
        return updatedMerchantIdInfo;
    }

    private void saveTransLog(String bizType, String bizNo, String actionTypes, String actionDesc, String createdBy, MerchantLogDTO beforeMerchantLogDTO,MerchantLogDTO afterMerchantLogDTO){
        saveTransLog(bizType,bizNo,actionTypes,actionDesc,createdBy,beforeMerchantLogDTO,afterMerchantLogDTO,null);
    }

    private void saveTransLog(String bizType, String bizNo, String actionTypes, String actionDesc, String createdBy, MerchantLogDTO beforeMerchantLogDTO,MerchantLogDTO afterMerchantLogDTO,Map<String,Object> extraRemarks){
        Map<String,Map<String,Object>> beforeAndAfterMap = FieldCompareUtil.compareFields2(beforeMerchantLogDTO,afterMerchantLogDTO,new String[]{"id"});
        Map<String,Object> beforeMap = beforeAndAfterMap.get(BEFORE);
        Map<String,Object> afterMap = beforeAndAfterMap.get(AFTER);
        // 对字段脱敏记录日志
        transLogEncrypt(beforeMap);
        transLogEncrypt(afterMap);
        Map<String,Object> remarkMap = new HashMap<>();
        remarkMap.putAll(beforeAndAfterMap);
        if (Objects.nonNull(extraRemarks)){
            remarkMap.putAll(extraRemarks);
        }
        TradeLog tradeLog = TradeLog.builder()
                .bizType(bizType)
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

    private void transLogEncrypt(Map<String,Object> transLogMap){
        for (Map.Entry<String,Object> entry : transLogMap.entrySet()) {
            String[] keyArr = entry.getKey().split("\\.");
            for (int i = 0; i < keyArr.length; i++) {
                if (paymentConfigs.getMerchIdConfigInfoEncryptKey().contains(keyArr[i])) {
                    entry.setValue(ENCRYPT_STR);
                }
            }
        }
    }


    private List<MerchantBo> buildMerchantBoList(List<MerchantIdInfo> merchantIdInfoList){
        List<MerchantBo> merchantListBoList = new ArrayList<>(merchantIdInfoList.size());
        Map<String,String> merchantEnZhMap = getMerchantEnZhMapper();
        Map<String,String> payChannelNameBufferMap = new HashMap<>();
        merchantIdInfoList.forEach(merchantIdInfo -> {
            MerchantBo merchantBo = new MerchantBo();
            BeanUtils.copyProperties(merchantIdInfo,merchantBo);
            // 补充翻译信息
            // 获取payChannelName
            String payChannelName = getPayChannelName(merchantIdInfo.getPayChannel().name(),payChannelNameBufferMap);
            merchantBo.setPayChannelName(payChannelName);
            // 获取商户号主体名称
            String merchantSubjectZh = merchantEnZhMap.get(merchantBo.getMerchantSubject());
            merchantBo.setMerchantSubjectZh(merchantSubjectZh);
            merchantListBoList.add(merchantBo);
        });
        return merchantListBoList;
    }

    private BizInfo buildBizInfo(String bizDimension,String bizOwner,String bizSerial,Object bizData){
        BizInfo bizInfo = new BizInfo();
        bizInfo.setBizDimension(bizDimension);
        bizInfo.setBizOwner(bizOwner);
        bizInfo.setBizSerial(bizSerial);
        bizInfo.setBizData(JSON.toJSONString(bizData));
        return bizInfo;
    }

    private ProcessInstanceReq buildProcessInstanceReq(MerchantBo merchantBo,Object diy,String issue,String description,String summary,String operationType){
        Map<String, Object> variables = new HashMap<>();
        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                // 流程唯一标识，必填
                .processKey(MERCHANT_CONFIG_PROCESS_KEY)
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
        Map<String, Object> dataMap = buildDataMap(merchantBo,operationType);
        variables.put("dataMap",dataMap);
        variables.put("startUid",ParameterThreadLocal.getUid());
        // 自定义格式
        Map<String,Object> diyMap = new HashMap<>(1);
        diyMap.put("children",diy);
        // groupName 无含义可以任意写,BPM 对接段要求传值
        // applyDate 取当前时间戳就行
        diyMap.put("applyDate",System.currentTimeMillis());
        diyMap.put("groupName","商户号配置");
        List<Object> diyList = new ArrayList<>(1);
        diyList.add(diyMap);
        variables.put("diy", diyList);
        return processInstanceReq;
    }

    private Map<String, Object> buildDataMap(MerchantBo merchantBo,String operationType){
        Map<String, Object> dataMap = Maps.newHashMap();
        Map<String,String> merchantSubjectMapping = getMerchantEnZhMapper();
        if (!merchantSubjectMapping.isEmpty()){
            dataMap.put("MERCHANNOBODY",merchantSubjectMapping.get(merchantBo.getMerchantSubject()));
        }
        dataMap.put("BUSINESSNO",merchantBo.getMerchantId());
        dataMap.put("PAYMENTWAY",merchantBo.getPayChannel().getCaption());
        // 新增 PAYCHANNEL 支付渠道编码，用于给资金使用
        dataMap.put("PAYCHANNEL",merchantBo.getPayChannel().name());
        dataMap.put("OPERATIONTYPE",operationType);
        // 更新数据不显示以下内容
        if (UPDATE_OPERATION_TYPE.equals(operationType)){
            return dataMap;
        }
        dataMap.put("REMARK",merchantBo.getRemark());
        dataMap.put("ISSPLITACCOUNTS",merchantBo.getSupportShareTranslate());
        dataMap.put("BUSINESSNAME",merchantBo.getMerchantName());
        dataMap.put("SETTLEMENTBANKNAME",merchantBo.getSettleBankName());
        dataMap.put("SETTLEMENTBANKACCOUNT",merchantBo.getSettleBankAccount());
        dataMap.put("PARTNERTYPE", merchantBo.getPartnerType());
        dataMap.put("PARTNERNAME", merchantBo.getPartnerName());
        dataMap.put("PAYMENTBANKNAME",merchantBo.getPaymentBankName());
        dataMap.put("PAYMENTBANKCODE",merchantBo.getPaymentBankCode());
        dataMap.put("PAYMENTBANKACCOUNT",merchantBo.getPaymentBankAccount());
        dataMap.put("ISEFFECT",merchantBo.getEnabledTranslate());
        String timeFormatStr = expireTimeFormatStr(merchantBo.getExpireTime());
        dataMap.put("VALIDPERIOD",timeFormatStr);
        // 账户信息 "DESCRIPT":"姓名：sss.\n 身高：dss \n 体重：sss"
        if (StringUtils.isEmpty(merchantBo.getMerchantConfig())){
            return dataMap;
        }
        StringBuilder accountInfotBuilder = buildAccountInfo(merchantBo.getMerchantConfig(),merchantBo.getPayChannel());
        dataMap.put("ACCOUNTINFO",accountInfotBuilder.toString());

        CommonMgrConfig mgrCommonConfig = paymentConfigs.getMgrCommonConfig();
        List<EnumMapping> payCapacityEnumList = mgrCommonConfig.getPayCapacityEnumList();
        Map<String, String> payCapacityEnumMap = payCapacityEnumList.stream()
                .collect(Collectors.toMap(EnumMapping::getTypeName, EnumMapping::getDesc));
        if (!StringUtils.isBlank(merchantBo.getSettlementTimeEffectuate())) {
            String settlementTimeEffectuate = merchantBo.getSettlementTimeEffectuate();
            dataMap.put("SETTLEMENT_TIME_EFFECTUATE", payCapacityEnumMap.getOrDefault(settlementTimeEffectuate, settlementTimeEffectuate));
        }
        if (!CollectionUtils.isEmpty(merchantBo.getPayCapacityList())) {
            List<String> payCapacityDescList = merchantBo.getPayCapacityList().stream()
                    .map(payCapacity -> payCapacityEnumMap.getOrDefault(payCapacity, payCapacity))
                    .collect(Collectors.toList());

            dataMap.put("PAY_CAPACITY_LIST", JSONObject.toJSONString(payCapacityDescList));
        }

        return dataMap;
    }

    private String expireTimeFormatStr(Date expireTime){
        if (Objects.isNull(expireTime)){
            return EXPIRE_TIME_TRANSLATE;
        }
        Instant instant = expireTime.toInstant();
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDateTime localDateTime = instant.atZone(zoneId).toLocalDateTime();
        String timeFormatStr = localDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        if (EXPIRE_TIME.equals(timeFormatStr)){
            return EXPIRE_TIME_TRANSLATE;
        }
        return timeFormatStr;
    }

    private StringBuilder buildAccountInfo(String merchantConfig, PayChannelEnum payChannel){
        StringBuilder descriptBuilder = new StringBuilder();
        if (StringUtils.isEmpty(merchantConfig)){
            return descriptBuilder;
        }
        PayChannelInfo payChannelInfo = payChannelRepository.selectByPayChannel(payChannel.name());
        Map<String, MerchantConfigDTO> merchantConfigDTOMap = JSON.parseObject(merchantConfig,new TypeReference<Map<String,MerchantConfigDTO>>(){});
        Map<String, PayChannelField> customizedArgsMap = JSONObject.parseObject(payChannelInfo.getCustomizedArgument(),new TypeReference<Map<String,PayChannelField>>(){});
        // 商户信息敏感字段加密
        merchantConfigDTOMap.forEach((k, v) -> {
            if (PayChannelFieldType.FILE.name().equals(v.getType())) {
                // 文件类型，文件名称保持原装
                if (v.getValue().startsWith(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX)) {
                    v.setValue(v.getValue().split(PaymentConstants.KMS_ENCRYPT_FILE_NAME_PREFIX)[1]);
                }
            }
            if (paymentConfigs.getMerchIdConfigInfoEncryptKey().contains(k)) {
                if (!StringUtils.isBlank(v.getValue())) {
                    v.setValue(ENCRYPT_STR);
                }
            }
        });
        customizedArgsMap.forEach((key,payChannelField) -> {
            String keyValue = Optional.ofNullable(merchantConfigDTOMap.get(key)).map(MerchantConfigDTO::getValue).orElse("");;
            descriptBuilder.append(payChannelField.getName()).append(":").append(keyValue).append("\n");
        });
        return descriptBuilder;
    }

    private List<BPMDiyDTO> buildDiy(MerchantBo beforeMerchantBo, MerchantBo afterMerchantBo){
        List<BPMDiyDTO> bpmDiyDTOList = new ArrayList<>();
        buildMerchantDiyDTO(bpmDiyDTOList,beforeMerchantBo.getMerchantName(),afterMerchantBo.getMerchantName(),"商户名称");
        buildMerchantDiyDTO(bpmDiyDTOList,beforeMerchantBo.getSupportShareTranslate(),afterMerchantBo.getSupportShareTranslate(),"是否分账");
        buildMerchantDiyDTO(bpmDiyDTOList,beforeMerchantBo.getSettleBankName(),afterMerchantBo.getSettleBankName(),"结算银行名称");
        buildMerchantDiyDTO(bpmDiyDTOList,beforeMerchantBo.getSettleBankAccount(),afterMerchantBo.getSettleBankAccount(),"结算银行账号");
        buildMerchantDiyDTO(bpmDiyDTOList,beforeMerchantBo.getPartnerType(),afterMerchantBo.getPartnerType(),"合作方类型");
        buildMerchantDiyDTO(bpmDiyDTOList,beforeMerchantBo.getPartnerName(),afterMerchantBo.getPartnerName(),"合作方名称");
        buildMerchantDiyDTO(bpmDiyDTOList,beforeMerchantBo.getPaymentBankName(),afterMerchantBo.getPaymentBankName(),"付款银行名称");
        buildMerchantDiyDTO(bpmDiyDTOList,beforeMerchantBo.getPaymentBankCode(),afterMerchantBo.getPaymentBankCode(),"付款银行编码");
        buildMerchantDiyDTO(bpmDiyDTOList,beforeMerchantBo.getPaymentBankAccount(),afterMerchantBo.getPaymentBankAccount(),"付款银行账号");
        buildMerchantDiyDTO(bpmDiyDTOList,beforeMerchantBo.getEnabledTranslate(),afterMerchantBo.getEnabledTranslate(),"是否生效");

        if (!StringUtils.isBlank(beforeMerchantBo.getSettlementTimeEffectuate())
                || !StringUtils.isBlank(afterMerchantBo.getSettlementTimeEffectuate())) {
            CommonMgrConfig mgrCommonConfig = paymentConfigs.getMgrCommonConfig();
            List<EnumMapping> payCapacityEnumList = mgrCommonConfig.getPayCapacityEnumList();
            Map<String, String> payCapacityEnumMap = payCapacityEnumList.stream()
                    .collect(Collectors.toMap(EnumMapping::getTypeName, EnumMapping::getDesc));
            String beforeSettlementTimeEffectuateDesc = null;
            String beforeSettlementTypeName = beforeMerchantBo.getSettlementTimeEffectuate();
            if (!StringUtils.isBlank(beforeSettlementTypeName)) {
                beforeSettlementTimeEffectuateDesc = payCapacityEnumMap.getOrDefault(beforeSettlementTypeName, beforeSettlementTypeName);
            }

            String afterSettlementDesc = null;
            String afterSettlementTypeName = afterMerchantBo.getSettlementTimeEffectuate();
            if (!StringUtils.isBlank(afterSettlementTypeName)) {
                afterSettlementDesc = payCapacityEnumMap.getOrDefault(afterSettlementTypeName, afterSettlementTypeName);

            }
            buildMerchantDiyDTO(bpmDiyDTOList, beforeSettlementTimeEffectuateDesc, afterSettlementDesc, "结算时效");
        }

        if (!CollectionUtils.isEmpty(beforeMerchantBo.getPayCapacityList())
                || !CollectionUtils.isEmpty(afterMerchantBo.getPayCapacityList())) {
            CommonMgrConfig mgrCommonConfig = paymentConfigs.getMgrCommonConfig();
            List<EnumMapping> payCapacityEnumList = mgrCommonConfig.getPayCapacityEnumList();
            Map<String, String> payCapacityEnumMap = payCapacityEnumList.stream()
                    .collect(Collectors.toMap(EnumMapping::getTypeName, EnumMapping::getDesc));

            List<String> beforePayCapacityList = beforeMerchantBo.getPayCapacityList();
            List<String> beforePayCapacityDescList = null;
            if (!CollectionUtils.isEmpty(beforePayCapacityList)) {
                beforePayCapacityDescList = beforePayCapacityList.stream()
                        .map(payCapacity -> payCapacityEnumMap.getOrDefault(payCapacity, payCapacity))
                        .collect(Collectors.toList());
            }

            List<String> afterPayCapacityList = afterMerchantBo.getPayCapacityList();
            List<String> afterPayCapacityDescList = null;
            if (!CollectionUtils.isEmpty(afterPayCapacityList)) {
                afterPayCapacityDescList = afterPayCapacityList.stream()
                        .map(payCapacity -> payCapacityEnumMap.getOrDefault(payCapacity, payCapacity))
                        .collect(Collectors.toList());
            }
            buildMerchantDiyDTO(bpmDiyDTOList, JSONObject.toJSONString(beforePayCapacityDescList), JSONObject.toJSONString(afterPayCapacityDescList), "支付能力");
        }
        String beforeExpireTime = expireTimeFormatStr(beforeMerchantBo.getExpireTime());
        String afterExpireTime = expireTimeFormatStr(afterMerchantBo.getExpireTime());
        buildMerchantDiyDTO(bpmDiyDTOList,beforeExpireTime,afterExpireTime,"有效期");
        StringBuilder beforeAccountInfoBuilder = buildAccountInfo(beforeMerchantBo.getMerchantConfig(),beforeMerchantBo.getPayChannel());
        StringBuilder afterAccountInfoBuilder = buildAccountInfo(afterMerchantBo.getMerchantConfig(),afterMerchantBo.getPayChannel());
        buildMerchantDiyDTO(bpmDiyDTOList,beforeAccountInfoBuilder.toString(),afterAccountInfoBuilder.toString(),"账户信息");
        buildMerchantDiyDTO(bpmDiyDTOList,beforeMerchantBo.getRemark(),afterMerchantBo.getRemark(),"备注");
        return bpmDiyDTOList;
    }
    private void buildMerchantDiyDTO(List<BPMDiyDTO> bpmDiyDTOList , String oldValue, String newValue, String columnName){
        bpmDiyDTOList.add(BPMDiyDTO.build(oldValue, newValue, columnName));
    }
    private void addMerchantConfig(BpmTransBo bpmTransBo){
        if (ObjectUtils.isEmpty(bpmTransBo)){
            return;
        }
        MerchantIdInfo merchantIdInfo = JSON.parseObject(bpmTransBo.getBizData(),MerchantIdInfo.class);
        // 添加商户号配置
        merchantIdRepository.insertBySelective(merchantIdInfo);
        // 记录日志
        // 构造记录日志结构体,日志信息,将 商户号配置中的扩展字段和json字符串展开为对象
        // 记录日志
        // 构造记录日志结构体,日志信息,将 商户号配置中的扩展字段和json字符串展开为对象
        MerchantLogDTO afterMerchantLogDTO = MgrLogDTOBuilder.buildMerchantLogDTO(merchantIdInfo);
        MerchantLogDTO beforeMerchantLogDTO = new MerchantLogDTO();
        Map<String,Object> extraMap = buildTradeLogExtraMap(bpmTransBo);
        saveTransLog(MERCHANT_CONFIG_BIZ_TYPE,merchantIdInfo.getMerchantId(),ActionTypes.ADD,MERCHANT_CONFIG_ADD_ACTION_DESC,merchantIdInfo.getCreatedBy(),beforeMerchantLogDTO,afterMerchantLogDTO,extraMap);
    }


    private void updateMerchantConfig(BpmTransBo bpmTransBo){
        if (ObjectUtils.isEmpty(bpmTransBo)){
            return;
        }
        MerchantIdInfo merchantIdInfo = JSON.parseObject(bpmTransBo.getBizData(),MerchantIdInfo.class);

        // 记录日志
        MerchantIdInfo beforeMerchantIdInfo = merchantIdRepository.getByPayChannelAndMerchantId(merchantIdInfo.getPayChannel().name(),merchantIdInfo.getMerchantId());
        MerchantLogDTO beforeMerchantLogDTO = MgrLogDTOBuilder.buildMerchantLogDTO(beforeMerchantIdInfo);
        MerchantLogDTO afterMerchantLogDTO = MgrLogDTOBuilder.buildMerchantLogDTO(merchantIdInfo);
        Map<String,Object> extraMap = buildTradeLogExtraMap(bpmTransBo);
        saveTransLog(MERCHANT_CONFIG_BIZ_TYPE,merchantIdInfo.getMerchantId(),ActionTypes.UPDATE,MERCHANT_CONFIG_ADD_ACTION_DESC,merchantIdInfo.getCreatedBy(),beforeMerchantLogDTO,afterMerchantLogDTO,extraMap);
        // 更新商户号配置
        merchantIdRepository.updateByPrimaryKeyWithBLOBs(merchantIdInfo);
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
