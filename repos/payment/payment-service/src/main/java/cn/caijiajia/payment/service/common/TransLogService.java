package cn.caijiajia.payment.service.common;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import cn.caijiajia.payment.common.bo.SignContractPaymentTransBo;
import cn.caijiajia.payment.common.bo.SignLogBo;
import cn.caijiajia.payment.common.bo.TransLogShortInfoBo;
import cn.caijiajia.payment.common.bo.input.SignLogInput;
import cn.caijiajia.payment.common.bo.output.SignLogOutput;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.CommonMgrConfig;
import cn.caijiajia.payment.common.configuration.entity.EnumMapping;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.ExtendKeyCode;
import cn.caijiajia.payment.common.constant.LimitSearchTransTypeApi;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.QueryTransLogReq;
import cn.caijiajia.payment.common.req.SignContractAndValidationCardReq;
import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.payment.common.resp.TransLogListResp;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.card.BindCardSignResultBo;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.dto.TPayChannelInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.dto.TransLogExtend;
import cn.caijiajia.payment.repository.dto.TransLogExtendExample;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.repository.master.TPayChannelInfoMapper;
import cn.caijiajia.payment.repository.master.TransLogExtendMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.card.BindCardFacadeService;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.InputFilter;
import cn.caijiajia.payment.util.MoneyUtil;
import cn.caijiajia.payment.util.PagingUtil;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.modelmapper.ModelMapper;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author heshuyuan
 * @date 16/3/18
 */
@Service
@Slf4j
public class TransLogService {

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private TransLogExtendMapper transLogExtendMapper;

    @Autowired
    private ITransLogRepository transLogRepository;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private PaymentTransMapper paymentTransMapper;


    @Autowired
    private TPayChannelInfoMapper mapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private BindCardFacadeService bindCardFacadeService;

    public void updateTransLog(TransLog transLog, String message, TransResultStatus transState, Integer code) {
        TransLog updateLog = new TransLog();
        updateLog.setTransSerial(transLog.getTransSerial());
        updateLog.setResult(transState.toString());
        updateLog.setCode(code);
        updateLog.setMessage(message);

        if (!StringUtils.isBlank(transLog.getExtend())) {
            updateLog.setExtend(transLog.getExtend());
        }

        transLogMapper.updateByPrimaryKeySelective(updateLog);
    }

    /**
     * 根据订单号及渠道更新unknown状态交易
     *
     * @param thirdPartyChannel
     * @param orderNo
     * @param transResult
     */
    public void updateUnknownTransLogByOrderNo(ThirdPartyChannel thirdPartyChannel, String orderNo, TransResult transResult) {
        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andThirdPartyChannelEqualTo(thirdPartyChannel.name())
                .andResultEqualTo(TransResultStatus.UNKNOWN.name());

        TransLog updRecord = new TransLog();
        updRecord.setResult(transResult.getResult().toString());
        updRecord.setCode(transResult.getCode());
        updRecord.setMessage(transResult.getMessage());
        if (!StringUtils.isBlank(transResult.getThirdPartySerial())) {
            // 支付渠道流水号
            updRecord.setThirdPartySerial(transResult.getThirdPartySerial());
        }

        transLogMapper.updateByExampleSelective(updRecord, example);
    }

    /**
     * 更新unknown状态交易
     *
     * @param transLog
     * @param message
     * @param transState
     * @param code
     */
    public void updateUnknownTransLog(TransLog transLog, String message, TransResultStatus transState, Integer code) {
        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andTransSerialEqualTo(transLog.getTransSerial())
                .andResultEqualTo(TransResultStatus.UNKNOWN.name());
        TransLog updRecord = new TransLog();
        updRecord.setResult(transState.toString());
        updRecord.setCode(code);
        updRecord.setMessage(message);

        if (!StringUtils.isBlank(transLog.getExtend())) {
            updRecord.setExtend(transLog.getExtend());
        }

        transLogMapper.updateByExampleSelective(updRecord, example);
    }

    public void updateTransLog(TransLog transLog, String message, TransResultStatus transState, Integer code, String thirdPartyResult) {
        TransLog updateLog = new TransLog();
        updateLog.setTransSerial(transLog.getTransSerial());
        updateLog.setResult(transState.toString());
        updateLog.setMessage(message);

        if (!StringUtils.isBlank(transLog.getExtend())) {
            updateLog.setExtend(transLog.getExtend());
        }

        if (code != null) {
            updateLog.setCode(code);
        }
        if (!StringUtils.isBlank(thirdPartyResult)) {
            updateLog.setThirdPartyResult(StringUtils.left(thirdPartyResult, 490));
        }
        transLogMapper.updateByPrimaryKeySelective(updateLog);
    }

    public void updateTransLog(TransLog transLog, String message, TransResultStatus transState, Integer code, String thirdPartyResult, String merchId, String merchSerial) {
        TransLog updateLog = new TransLog();
        updateLog.setTransSerial(transLog.getTransSerial());
        updateLog.setResult(transState.toString());
        updateLog.setMessage(message);

        if (!StringUtils.isBlank(transLog.getExtend())) {
            updateLog.setExtend(transLog.getExtend());
        }

        if (!StringUtils.isBlank(merchId)) {
            updateLog.setMerchId(merchId);
        }

        if (!StringUtils.isBlank(merchSerial)) {
            updateLog.setMerchSerial(merchSerial);
        }

        if (code != null) {
            updateLog.setCode(code);
        }
        if (!StringUtils.isBlank(thirdPartyResult)) {
            updateLog.setThirdPartyResult(StringUtils.left(thirdPartyResult, 490));
        }
        transLogMapper.updateByPrimaryKeySelective(updateLog);
    }

    public void updateByPrimaryKeySelective(String transSerial, String message, TransResultStatus transStatus, String thirdPartyResult, String thirdPartySerial) {
        TransLogInfo updateLog = TransLogInfo.builder()
                .transSerial(transSerial)
                .message(message)
                .result(transStatus)
                .thirdPartyResult(StringUtils.left(thirdPartyResult, 490))
                .thirdPartySerial(thirdPartySerial)
                .build();
        transLogRepository.updateByPrimaryKeySelective(updateLog);
    }

    /**
     * 根据系统与第三方流水号查询代扣交易记录
     */
    public TransLog getUsePayTransLogByMerchSerial(String merchSerial, String merchId, List<String> channels) {
        TransLog transLog = null;
        if (StringUtils.isBlank(merchSerial) || StringUtils.isBlank(merchId) || CollectionUtils.isEmpty(channels)) {
            return null;
        }

        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andMerchSerialEqualTo(merchSerial)
                .andMerchIdEqualTo(merchId)
                .andThirdPartyChannelIn(channels)
                .andTransTypeEqualTo(TransType.USER_PAY.toString());
        List<TransLog> transLogList = transLogMapper.selectByExample(transLogExample);
        if (!CollectionUtils.isEmpty(transLogList)) {
            transLog = transLogList.get(0);
        }

        return transLog;
    }

    /**
     * 根据业务流水号获取交易记录
     */
    public TransLog getTransLog(String bizSerial, ThirdPartyChannel thirdPartyChannel, TransType transType) {
        Preconditions.checkNotNull(bizSerial, "BizSerial is not null!");

        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(transType.toString())
                .andThirdPartyChannelEqualTo(thirdPartyChannel.toString());
        List<TransLog> transLogList = transLogMapper.selectByExample(transLogExample);

        TransLog transLog = null;
        if (!CollectionUtils.isEmpty(transLogList)) {
            transLog = transLogList.get(0);
        }
        return transLog;
    }

    public int countByExample(TransLogExample countExample) {
        return transLogMapper.countByExample(countExample);
    }


    /**
     * 保存交易扩展信息
     */
    public void saveExtendInfo(String transSerial, String transLogExtendKey, String value) {
        TransLogExtend payChannelFlagExtend = new TransLogExtend();
        payChannelFlagExtend.setTransLogId(transSerial);
        payChannelFlagExtend.setKey(transLogExtendKey);
        payChannelFlagExtend.setValue(value);
        transLogExtendMapper.insertSelective(payChannelFlagExtend);
    }

    public TransLogExtend getTransLogExtend(TransLog transLog, String key) {
        TransLogExtendExample extendExample = new TransLogExtendExample();
        extendExample.createCriteria().andKeyEqualTo(key).andTransLogIdEqualTo(transLog.getTransSerial());
        List<TransLogExtend> transLogExtends = transLogExtendMapper.selectByExample(extendExample);
        TransLogExtend transLogExtend = null;
        if (!CollectionUtils.isEmpty(transLogExtends)) {
            transLogExtend = transLogExtends.get(0);
        }
        return transLogExtend;
    }

    /**
     * 再请求第三方之前，更新相应的商户号、交易日期、交易流水号和渠道
     */
    public void updateTransLogBeforeRequest(TransLog transLog) {
        TransLog updateTransLog = new TransLog();
        updateTransLog.setTransSerial(transLog.getTransSerial());
        updateTransLog.setMerchId(transLog.getMerchId());
        updateTransLog.setMerchDate(transLog.getMerchDate());
        updateTransLog.setMerchSerial(transLog.getMerchSerial());
        updateTransLog.setThirdPartyChannel(transLog.getThirdPartyChannel());
        updateTransLog.setName(transLog.getName());
        updateTransLog.setCardNo(transLog.getCardNo());
        updateTransLog.setExtend(transLog.getExtend());

        transLogMapper.updateByPrimaryKeySelective(updateTransLog);
    }

    /**
     * 根据bizSerial查询成功的记录
     */
    public Map<String, String> getMerchIdByBizSerial(String bizSerial) {
        TransLogExample example = new TransLogExample();
        // todo-gzz: 查询transType 限制 代扣和批扣
        TransLogExample.Criteria criteria = example.createCriteria();
        criteria.andBizSerialEqualTo(bizSerial)
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());

        // 添加交易类型限制
        List<String> transTypes = paymentConfigs.getApiSupportSearchTransType().get(LimitSearchTransTypeApi.API_MERCH_ID);
        if (!CollectionUtils.isEmpty(transTypes)) {
            criteria.andTransTypeIn(transTypes);
        }

        List<TransLog> transLogs = transLogMapper.selectByExample(example);
        Map<String, String> map = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(transLogs)) {
            map.put("merchId", transLogs.get(0).getMerchId());
        }
        return map;
    }

    /**
     * 插入初始化代扣交易
     */
    public void insertInitTransLog(UserPayForm form, CardBinBo cardInfo, TransResult transResult) {
        String transSerial = UUID.randomUUID().toString();

        TransLog initTransLog = new TransLog();
        initTransLog.setMerchDate(new Date());
        initTransLog.setTransSerial(transSerial);
        initTransLog.setTransType(TransType.USER_PAY.toString());

        initTransLog.setUid(form.getUid());
        initTransLog.setName(form.getName());
        initTransLog.setAmount(form.getAmount());
        initTransLog.setCardNo(form.getCardNo());
        initTransLog.setBizCode(form.getBizCode());
        initTransLog.setBizSerial(form.getBizSerial());
        if (cardInfo != null) {
            initTransLog.setBankInfo(JSON.toJSONString(cardInfo));
        }
        initTransLog.setCardType(form.getCardType().toString());
        initTransLog.setCertificateNo(form.getCertificateNo());
        initTransLog.setCertificateType(form.getCertificateType().toString());

        initTransLog.setCode(transResult.getCode());
        initTransLog.setMessage(transResult.getMessage());
        initTransLog.setResult(transResult.getResult().toString());
        if (!StringUtils.isBlank(form.getPaymentTransSerial())) {
            // payment_trans.order_no
            initTransLog.setOrderNo(form.getPaymentTransSerial());
        }
        if (!StringUtils.isBlank(form.getTransactionChannelSource())) {
            initTransLog.setTransactionChannelSource(form.getTransactionChannelSource());
        }
        transLogMapper.insertSelective(initTransLog);
    }

    public TransLogListResp getTransLogList(QueryTransLogReq req) {
        // 参数校验
        checkQueryTransLogReq(req);

        // 分页 查询
        TransLogExample example = new TransLogExample();
        example.setOrderByClause("created_at desc");
        buildTransLogCriteria(req, example);

        long begin = System.currentTimeMillis();
        PageInfo<TransLog> pageInfo = PageHelper.startPage(req.getPageNum(), req.getPageSize())
                .doSelectPageInfo(() -> transLogMapper.selectByExample(example));
        long end = System.currentTimeMillis();
        log.info("TransLogService getTransLogList query time={}, req={}", (end - begin), JSONObject.toJSONString(req));

        if (CollectionUtils.isEmpty(pageInfo.getList())) {
            return TransLogListResp.builder()
                    .totalPage(pageInfo.getPages())
                    .total(pageInfo.getTotal())
                    .pageNum(req.getPageNum())
                    .transLogList(Lists.newArrayList())
                    .build();
        }

        List<TransLogShortInfoBo> transLogShortInfoBos = convertTransLogShortInfoBo(pageInfo.getList());
        return TransLogListResp.builder()
                .totalPage(pageInfo.getPages())
                .pageNum(req.getPageNum())
                .total(pageInfo.getTotal())
                .transLogList(transLogShortInfoBos)
                .build();
    }

    public PageResp<SignContractPaymentTransBo> getSignContractPaymentTransList(SignContractAndValidationCardReq req){
        // 参数校验
        checkQueryPaymentTrans(req);


        // 分页 查询
        PaymentTransExample example = new PaymentTransExample();
        example.setOrderByClause("third_party_merch_day desc");
        buildPaymentTransCriteria(req, example);
        PageInfo<PaymentTrans> pageInfo = PageHelper.startPage(req.getPageNum(), req.getPageSize())
                .doSelectPageInfo(() -> paymentTransMapper.selectByExample(example));
        if (CollectionUtils.isEmpty(pageInfo.getList())) {
            return PageResp.<SignContractPaymentTransBo>builder()
                    .totalPage(pageInfo.getPages())
                    .total(pageInfo.getTotal())
                    .pageNum(req.getPageNum())
                    .data(Lists.newArrayList())
                    .build();
        }
        List<SignContractPaymentTransBo> result = new ArrayList<>(req.getPageSize());
        // 构造返回结构体信息，包括翻译部分枚举
        pageInfo.getList().forEach(paymentTrans -> {
            SignContractPaymentTransBo paymentTransBo = new SignContractPaymentTransBo();
            BeanUtils.copyProperties(paymentTrans, paymentTransBo);
            // 交易类型转换
            paymentTransBo.setTransTypeZh(getTransTypeZh(paymentTrans.getTransType()));
            // 交易结果转换
            paymentTransBo.setResultZh(getResultZh( paymentTrans.getResult()));
            // 商户号
            paymentTransBo.setMerchId(paymentTrans.getThirdPartyMerchId());
            // 签约流水号
            String extend = paymentTrans.getExtend();
            if (StringUtils.isNotBlank(extend)){
                String preTransSerial = Optional.ofNullable(JSON.parseObject(extend).getJSONObject("signContractNoLog"))
                        .map(jsonObject -> jsonObject.getString("preTransSerial")).orElse("");
                paymentTransBo.setPreTransSerial(preTransSerial);
                // 银行卡名称
                String bankName = Optional.ofNullable(JSON.parseObject(extend))
                        .map(jsonObject -> jsonObject.getJSONObject("merchPay"))
                        .map(jsonObject -> jsonObject.getJSONObject("bankInfo"))
                        .map(jsonObject -> jsonObject.getString("bankName"))
                        .orElse("");
                // 如果为空取 extend.debitCardName
                if (StringUtils.isBlank(bankName)){
                    bankName = Optional.ofNullable(JSON.parseObject(extend))
                            .map(jsonObject -> jsonObject.getString("debitCardName"))
                            .orElse("");
                }
                paymentTransBo.setBankName(bankName);
            }
            // 支付卡号
            if (StringUtils.isNotBlank(paymentTrans.getCardNo()) && paymentTrans.getCardNo().length() >= 4){
                String cardNo = "****"+ paymentTrans.getCardNo().substring(paymentTrans.getCardNo().length() - 4);
                paymentTransBo.setCardNo(cardNo);
            }else if (StringUtils.isNotBlank(paymentTrans.getCardNo())){
                paymentTransBo.setCardNo("****" + paymentTrans.getCardNo());
            }
            // 预留手机号
            String mobile = paymentTrans.getMobile();
            if (StringUtils.isNotBlank(mobile) && mobile.length() >= 4){
                mobile = "****"+ mobile.substring(mobile.length() - 4);
                paymentTransBo.setMobile(mobile);
            }else if (StringUtils.isNotBlank(mobile)){
                paymentTransBo.setMobile("****" + mobile);
            }

            // 支付渠道名称
            if (StringUtils.isNotBlank(paymentTrans.getThirdPartyChannel())){
                TPayChannelInfo tPayChannelInfo = mapper.selectByPayChannel(paymentTrans.getThirdPartyChannel());
                if (tPayChannelInfo != null){
                    paymentTransBo.setThirdPartyChannelName(tPayChannelInfo.getPayChannelName());
                }
            }

            result.add(paymentTransBo);
        });

        return PageResp.<SignContractPaymentTransBo>builder()
                .totalPage(pageInfo.getPages())
                .total(pageInfo.getTotal())
                .pageNum(req.getPageNum())
                .data(result)
                .build();
    }



    private void checkQueryTransLogReq(QueryTransLogReq req) {
        if (StringUtils.isBlank(req.getUid())
                && StringUtils.isBlank(req.getMobile())
                && StringUtils.isBlank(req.getBizSerial())
                && StringUtils.isBlank(req.getMerchId())) {
            // uid, mobile, bizSerial, merchId必须又一个参数
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_QUERY_TRANS_LOG_REQ_SEARCH_CONDITION);
        }

        if (StringUtils.isNotBlank(req.getMobile())) {
            // 根据注册手机号查用户信息
            UserVo userInfoByMobile = userFeignClient.getUserInfoByMobile(req.getMobile());
            String uid = userInfoByMobile.getUid();
            if (StringUtils.isNotBlank(req.getUid())) {
                if (!req.getUid().equals(uid)) {
                    // req中uid和mobile对应的uid不一致，直接查询失败
                    log.warn(ErrorRspCodeEnum.API_QUERY_TRANS_LOG_REQ_UID_MOBILE_MAPPING_UID_DIFF.getMsg() + " req.uid={}, 手机号对应uid={}", req.getUid(), uid);
                    throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_QUERY_TRANS_LOG_REQ_UID_MOBILE_MAPPING_UID_DIFF);
                }
            } else {
                req.setUid(uid);
            }
        }

        if (StringUtils.isNotBlank(req.getMerchId())
                && StringUtils.isBlank(req.getUid())
                && StringUtils.isBlank(req.getMobile())
                && StringUtils.isBlank(req.getBizSerial())) {

            if (StringUtils.isBlank(req.getTransType())
                    || StringUtils.isBlank(req.getResult())) {
                // 当仅输入商户号时，交易类型和结果是必填项
                throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_QUERY_TRANS_LOG_REQ_TRANS_TYPE_RESULT);
            }

            if (TransType.USER_PAY.toString().equals(req.getTransType())) {
                // 此时交易类型不可选"代扣"选项
                throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_QUERY_TRANS_LOG_REQ_TRANS_TYPE_USER_PAY);
            }
        }

        if (DateUtils.addDays(req.getCreatedAtBegin(), paymentConfigs.getSearchTransLogIntervalDay()).before(req.getCreatedAtEnd())) {
            // 查询日期间隔过大
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_QUERY_TRANS_LOG_REQ_DAY_INTERVAL_TOO_LARGE);
        }

    }

    private void buildTransLogCriteria(QueryTransLogReq req, TransLogExample example) {
        TransLogExample.Criteria criteria = example.createCriteria();

        // 交易时间
        criteria.andCreatedAtBetween(req.getCreatedAtBegin(), req.getCreatedAtEnd());
        if (StringUtils.isNotBlank(req.getUid())) {
            criteria.andUidEqualTo(req.getUid());
        }
        if (StringUtils.isNotBlank(req.getMerchId())) {
            // 商户号
            criteria.andMerchIdEqualTo(req.getMerchId());
        }
        if (StringUtils.isNotBlank(req.getTransType())) {
            // 交易类型
            criteria.andTransTypeEqualTo(req.getTransType());
        }else {
            // 从配置中获取
            List<String> transTypeList = Optional.ofNullable(paymentConfigs.getMgrCommonConfig())
                    .map(CommonMgrConfig::getPaymentTransEnumMappingList)
                    .orElse(new ArrayList<>()).stream()
                    .map(EnumMapping::getTypeName)
                    .collect(Collectors.toList());
            criteria.andTransTypeIn(transTypeList);
        }
        if (StringUtils.isNotBlank(req.getBizSerial())) {
            // 交易流水号
            criteria.andBizSerialEqualTo(req.getBizSerial());
        }
        if (StringUtils.isNotBlank(req.getResult())) {
            // 交易结果
            criteria.andResultEqualTo(req.getResult());
        }
        if (StringUtils.isNotBlank(req.getMerchSerial())){
            // 支付流水号
            criteria.andMerchSerialEqualTo(req.getMerchSerial());
        }
    }

    private List<TransLogShortInfoBo> convertTransLogShortInfoBo(List<TransLog> transLogs) {
        return transLogs.stream()
                .map(transLog -> {
                    TransLogShortInfoBo transLogShortInfoBo = new TransLogShortInfoBo();
                    try {

                        BeanUtils.copyProperties(transLog, transLogShortInfoBo, "amount");

                        // 交易金额
                        transLogShortInfoBo.setAmount(MoneyUtil.fenInteger2YuanBigDecimal(transLog.getAmount()));

                        // 交易类型转换
//                        transLogShortInfoBo.setTransTypeZh(getEnZhDesc(paymentConfigs.getTransTypeEnZhMapping(), transLogShortInfoBo.getTransType()));
                        transLogShortInfoBo.setTransTypeZh(getTransTypeZh(transLog.getTransType()));

                        // 交易结果转换
//                        transLogShortInfoBo.setResultZh(getEnZhDesc(paymentConfigs.getTransResultEnZhMapping(), transLogShortInfoBo.getResult()));
                        transLogShortInfoBo.setResultZh(getResultZh(transLogShortInfoBo.getResult()));

                        // 银行卡名称
                        if (Optional.ofNullable(transLog.getBankInfo()).isPresent()){
                            String bankName = JSON.parseObject(transLog.getBankInfo()).getString("bankName");
                            transLogShortInfoBo.setBankName(bankName);
                        }

                        // 支付渠道名称
                        if (StringUtils.isNotBlank(transLog.getThirdPartyChannel())){
                            TPayChannelInfo tPayChannelInfo = mapper.selectByPayChannel(transLog.getThirdPartyChannel());
                            if (tPayChannelInfo != null){
                                transLogShortInfoBo.setThirdPartyChannelName(tPayChannelInfo.getPayChannelName());
                            }
                        }



                        // 支付卡号
                        if (StringUtils.isNotBlank(transLog.getCardNo()) && transLog.getCardNo().length() >= 4){
                            String cardNo = "****"+ transLog.getCardNo().substring(transLog.getCardNo().length() - 4);
                            transLogShortInfoBo.setCardNo(cardNo);
                        }else if (StringUtils.isNotBlank(transLog.getCardNo())){
                            transLogShortInfoBo.setCardNo("****" + transLog.getCardNo());
                        }
                        // 预留手机号
                        String mobile = null;
                        if (StringUtils.isNotBlank(transLog.getExtend())){
                            mobile = JSON.parseObject(transLog.getExtend()).getString("mobile");
                        }
                        if (StringUtils.isNotBlank(mobile) && mobile.length() >= 4){
                            mobile = "****"+ mobile.substring(mobile.length() - 4);
                            transLogShortInfoBo.setMobile(mobile);
                        }else if (StringUtils.isNotBlank(mobile)){
                            transLogShortInfoBo.setMobile("****" + mobile);
                        }
                    } catch (Exception e) {
                        log.warn("TransLogService convertTransLogShortInfoBo exception transLog={}", JSONObject.toJSONString(transLog), e);
                    }
                    return transLogShortInfoBo;
                })
                .collect(Collectors.toList());

    }

    private String getTransTypeZh(String transType){
        if (StringUtils.isBlank(transType)){
            return transType;
        }
        CommonMgrConfig mgrCommonConfig = paymentConfigs.getMgrCommonConfig();
        if (mgrCommonConfig != null){
            List<EnumMapping> paymentTransEnumMappingBoList = mgrCommonConfig.getPaymentTransEnumMappingList();
            if (CollectionUtil.isNotEmpty(paymentTransEnumMappingBoList)){
                EnumMapping enumMapping = paymentTransEnumMappingBoList.stream().filter(mappingBo -> mappingBo.getTypeName().equals(transType)).findFirst().orElse(null);
                if (enumMapping != null){
                    return enumMapping.getDesc();
                }
            }
            // 签约验卡中的枚举翻译
            List<EnumMapping> signCardVerificationEnumMappingList = mgrCommonConfig.getSignCardVerificationEnumMappingList();
            if (CollectionUtil.isNotEmpty(signCardVerificationEnumMappingList)){
                EnumMapping enumMapping = signCardVerificationEnumMappingList.stream().filter(mappingBo -> mappingBo.getTypeName().equals(transType)).findFirst().orElse(null);
                if (enumMapping != null){
                    return enumMapping.getDesc();
                }
            }
        }
        return null;
    }

    private String getResultZh(String result){
        if (StringUtils.isBlank(result)){
            return result;
        }
        CommonMgrConfig mgrCommonConfig = paymentConfigs.getMgrCommonConfig();
        if (mgrCommonConfig != null){
            List<EnumMapping>  resultEnumMappingList = mgrCommonConfig.getResultEnumMappingList();
            if (CollectionUtil.isNotEmpty(resultEnumMappingList)){
                EnumMapping enumMapping = resultEnumMappingList.stream().filter(mappingBo -> mappingBo.getTypeName().equals(result)).findFirst().orElse(null);
                if (enumMapping != null){
                    return enumMapping.getDesc();
                }
            }
        }
        return null;
    }

    private void checkQueryPaymentTrans(SignContractAndValidationCardReq req){
        if (StringUtils.isBlank(req.getUid())
                && StringUtils.isBlank(req.getMobile())
                && StringUtils.isBlank(req.getMerchId())) {
            // uid, mobile, merchId必须又一个参数
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_QUERY_PAYMENT_TRANS_REQ_SEARCH_CONDITION);
        }

        if (StringUtils.isNotBlank(req.getMerchId())
                && StringUtils.isBlank(req.getUid())
                && StringUtils.isBlank(req.getMobile())) {

            if (StringUtils.isBlank(req.getTransType())
                    || StringUtils.isBlank(req.getResult())) {
                // 当仅输入商户号时，支付类型和结果是必填项
                throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_QUERY_PAYMENT_TRANS_REQ_TRANS_TYPE_RESULT);
            }
        }

        if (DateUtils.addDays(req.getCreatedAtBegin(), paymentConfigs.getSearchTransLogIntervalDay()).before(req.getCreatedAtEnd())) {
            // 查询日期间隔过大
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_QUERY_TRANS_LOG_REQ_DAY_INTERVAL_TOO_LARGE);
        }
    }

    private void buildPaymentTransCriteria(SignContractAndValidationCardReq req,PaymentTransExample example){
        PaymentTransExample.Criteria criteria = example.createCriteria();

        // 交易时间
        criteria.andUpdatedAtBetween(req.getCreatedAtBegin(), req.getCreatedAtEnd());
        if (StringUtils.isNotBlank(req.getUid())) {
            criteria.andUidEqualTo(req.getUid());
        }
        if (StringUtils.isNotBlank(req.getMerchId())) {
            // 商户号
            criteria.andThirdPartyMerchIdEqualTo(req.getMerchId());
        }
        if (StringUtils.isNotBlank(req.getTransType())) {
            // 交易类型
            criteria.andTransTypeEqualTo(req.getTransType());
        }else {
            // 只能查询 协议签约和验卡类型的交易
            // 从配置中获取签约验卡的 trans_type 枚举
            List<String> transTypeList = Optional.ofNullable(paymentConfigs.getMgrCommonConfig())
                    .map(CommonMgrConfig::getSignCardVerificationEnumMappingList)
                    .orElse(new ArrayList<>()).stream()
                    .map(EnumMapping::getTypeName)
                    .collect(Collectors.toList());
            criteria.andTransTypeIn(transTypeList);
        }
        if (StringUtils.isNotBlank(req.getResult())) {
            // 交易结果
            criteria.andResultEqualTo(req.getResult());
        }
        if (StringUtils.isNotBlank(req.getMobile())) {
            // 交易结果
            criteria.andMobileEqualTo(req.getMobile());
        }
    }

    /**
     * 查询签约记录
     * @param signLogInput
     * @return
     */
    public SignLogOutput getSignLog(SignLogInput signLogInput) {
        signLogInput.setOrderColumn(InputFilter.filterSpecialCharacters(signLogInput.getOrderColumn()));
        signLogInput.setSort(InputFilter.filterSpecialCharacters(signLogInput.getSort()));

        if(SignCardTypeEnum.ORDINARY.equals(signLogInput.getType())){
            return getOrdinarySignLog(signLogInput);
        }else if(SignCardTypeEnum.AGREEMENT.equals(signLogInput.getType())){
            return getAgreementSignLog(signLogInput);
        }else if(SignCardTypeEnum.ONE_CLICK_BIND.equals(signLogInput.getType())){
            return getOneClickBindLog(signLogInput);
        }else{
            return null;
        }
    }

    /**
     * 获取普通验卡信息
     */
    private SignLogOutput getOrdinarySignLog(SignLogInput signLogInput){
        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria();

        criteria.andTransTypeEqualTo(TransType.SIGN.toString());
        criteria.andUidEqualTo(signLogInput.getUid());
        if (signLogInput.getTimeStart() != null && signLogInput.getTimeEnd() != null) {
            criteria.andCreatedAtBetween(signLogInput.getTimeStart(), signLogInput.getTimeEnd());
        }
        if(StringUtils.isNotBlank(signLogInput.getOrderColumn())){
            example.setOrderByClause(signLogInput.getOrderColumn()+" "+ (StringUtils.isNotBlank(signLogInput.getSort())?signLogInput.getSort():"desc"));
        }

        PageInfo<PaymentTrans> pageInfo = PageHelper.startPage(signLogInput.getPageNum(), signLogInput.getPageSize())
                .doSelectPageInfo(() -> paymentTransMapper.selectByExample(example) );
        PagingResult<PaymentTrans> pagingResult = PagingUtil.convertToPagingResult(pageInfo);
        SignLogOutput signLogOutput = modelMapper.map(pagingResult,SignLogOutput.class);
        signLogOutput.setRecords(ConvertUtils.convert(pagingResult.getRecords(), paymentTrans -> {
            SignLogBo signLogBo = modelMapper.map(paymentTrans, SignLogBo.class);
            PaymentTransInfo.Extend extend = JSON.parseObject(paymentTrans.getExtend(), PaymentTransInfo.Extend.class);
            if (CardTypeEnum.CREDIT.toString().equals(paymentTrans.getCardType())) {
                signLogBo.setBankName(extend.getCreditCardName());
            } else {
                signLogBo.setBankName(extend.getDebitCardName());
            }
            signLogBo.setThirdPartyResult(paymentTrans.getThirdPartyMessage());
            signLogBo.setStatus(paymentTrans.getResult());
            signLogBo.setThirdPartyChannel(paymentTrans.getThirdPartyChannel());
            signLogBo.setMerchId(paymentTrans.getThirdPartyMerchId());
            return signLogBo;
        }));
        return signLogOutput;
    }

    /**
     * 获取协议验卡信息
     */
    private SignLogOutput getAgreementSignLog(SignLogInput signLogInput) {
        PaymentTransExample signContractNoLogExample = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = signContractNoLogExample.createCriteria();
        criteria.andTransTypeEqualTo(TransType.SIGN_CONTRACT.toString());
        criteria.andUidEqualTo(signLogInput.getUid());
        if (signLogInput.getTimeStart() != null && signLogInput.getTimeEnd() != null) {
            criteria.andCreatedAtBetween(signLogInput.getTimeStart(), signLogInput.getTimeEnd());
        }
        if(StringUtils.isNotBlank(signLogInput.getOrderColumn())){
            signContractNoLogExample.setOrderByClause(signLogInput.getOrderColumn()+" "+ (StringUtils.isNotBlank(signLogInput.getSort())?signLogInput.getSort():"desc"));
        }
        PageInfo<PaymentTrans> pageInfo = PageHelper.startPage(signLogInput.getPageNum(), signLogInput.getPageSize())
                .doSelectPageInfo(() -> paymentTransMapper.selectByExample(signContractNoLogExample) );
        PagingResult<PaymentTrans> pagingResult = PagingUtil.convertToPagingResult(pageInfo);
        SignLogOutput signLogOutput = modelMapper.map(pagingResult,SignLogOutput.class);
        signLogOutput.setRecords(ConvertUtils.convert(pagingResult.getRecords(), paymentTrans -> {
            SignLogBo signLogBo = modelMapper.map(paymentTrans, SignLogBo.class);
            PaymentTransInfo.Extend extend = JSON.parseObject(paymentTrans.getExtend(), PaymentTransInfo.Extend.class);
            if (CardTypeEnum.CREDIT.name().equals(paymentTrans.getCardType())) {
                signLogBo.setBankName(extend.getCreditCardName());
            } else {
                signLogBo.setBankName(extend.getDebitCardName());
            }
            if (extend.getSignContractNoLog() != null) {
                signLogBo.setSilentSignFlag(extend.getSignContractNoLog().getSilentSignFlag());
            }
            signLogBo.setThirdPartyResult(paymentTrans.getThirdPartyMessage());
            signLogBo.setStatus(paymentTrans.getResult());
            signLogBo.setThirdPartyChannel(paymentTrans.getThirdPartyChannel());
            signLogBo.setMerchId(paymentTrans.getThirdPartyMerchId());
            return signLogBo;
        }));
        return signLogOutput;
    }

    /**
     * 获取一键绑卡等签约记录
     */
    private SignLogOutput getOneClickBindLog(SignLogInput signLogInput) {
        if(signLogInput.getType() == null){
            return null;
        }
        if(StringUtils.isAllBlank(signLogInput.getUid(),signLogInput.getBizSerial())){
            return null;
        }
        PaymentTransExample paymentTransExample = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = paymentTransExample.createCriteria();
        criteria.andTransTypeEqualTo(TransType.SIGN_CONTRACT.toString());
        criteria.andUidEqualTo(signLogInput.getUid());
        criteria.andExtendLike("%"+signLogInput.getType()+"%");
        if(StringUtils.isNotBlank(signLogInput.getBizSerial())){
            criteria.andBizSerialEqualTo(signLogInput.getBizSerial());
        }
        if (signLogInput.getTimeStart() != null && signLogInput.getTimeEnd() != null) {
            criteria.andCreatedAtBetween(signLogInput.getTimeStart(), signLogInput.getTimeEnd());
        }
        if(StringUtils.isNotBlank(signLogInput.getOrderColumn())){
            paymentTransExample.setOrderByClause(signLogInput.getOrderColumn()+" "+ (StringUtils.isNotBlank(signLogInput.getSort())?signLogInput.getSort():"desc"));
        }
        PageInfo<PaymentTrans> pageInfo = PageHelper.startPage(signLogInput.getPageNum(), signLogInput.getPageSize())
                .doSelectPageInfo(() -> paymentTransMapper.selectByExample(paymentTransExample) );
        PagingResult<PaymentTrans> pagingResult = PagingUtil.convertToPagingResult(pageInfo);
        SignLogOutput signLogOutput = modelMapper.map(pagingResult,SignLogOutput.class);
        signLogOutput.setRecords(ConvertUtils.convert(pagingResult.getRecords(), paymentTrans -> {
            SignLogBo signLogBo = modelMapper.map(paymentTrans, SignLogBo.class);
            PaymentTransInfo.Extend extend = JSON.parseObject(paymentTrans.getExtend(), PaymentTransInfo.Extend.class);
            if (CardTypeEnum.CREDIT.name().equals(paymentTrans.getCardType())) {
                signLogBo.setBankName(extend.getCreditCardName());
            } else {
                signLogBo.setBankName(extend.getDebitCardName());
            }
            if(TransResultStatus.UNKNOWN.name().equals(paymentTrans.getResult())){
                BindCardSignResultBo bindCardSignResult = bindCardFacadeService.getBindCardSignResult(SignCardTypeEnum.ONE_CLICK_BIND, extend.getPayChannel(),
                        paymentTrans.getUid(), paymentTrans.getBizSerial());
                signLogBo.setContractNo(bindCardSignResult.getContractNo());
                signLogBo.setCardNo(bindCardSignResult.getCardNo());
                signLogBo.setBankName(bindCardSignResult.getBankName());
                signLogBo.setHbCode(bindCardSignResult.getHbCode());
                signLogBo.setMobile(bindCardSignResult.getMobile());
                signLogBo.setStatus(bindCardSignResult.getStatus());
                signLogBo.setUserName(bindCardSignResult.getUserName());
                signLogBo.setCertificateType(bindCardSignResult.getCertificateType());
                signLogBo.setCertificateNo(bindCardSignResult.getCertificateNo());
                signLogBo.setThirdPartyResult(bindCardSignResult.getMessage());
            }else{
                signLogBo.setStatus(paymentTrans.getResult());
                signLogBo.setContractNo(extend.getSignContractNoLog().getContractNo());
                signLogBo.setCardNo(paymentTrans.getCardNo());
                signLogBo.setHbCode(paymentTrans.getHbCode());
                signLogBo.setUserName(paymentTrans.getName());
                signLogBo.setCertificateType(paymentTrans.getCertificateType());
                signLogBo.setCertificateNo(paymentTrans.getCertificateNo());
                signLogBo.setThirdPartyResult(paymentTrans.getThirdPartyMessage());
            }
            signLogBo.setBindType(extend.getBindType());
            signLogBo.setBankCode(extend.getBankCode());
            signLogBo.setThirdPartyChannel(paymentTrans.getThirdPartyChannel());
            signLogBo.setMerchId(paymentTrans.getThirdPartyMerchId());
            return signLogBo;
        }));
        return signLogOutput;
    }

}
