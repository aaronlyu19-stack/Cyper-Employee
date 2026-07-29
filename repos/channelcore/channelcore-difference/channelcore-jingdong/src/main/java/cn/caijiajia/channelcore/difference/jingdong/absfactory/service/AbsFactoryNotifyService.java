package cn.caijiajia.channelcore.difference.jingdong.absfactory.service;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.constant.ResponseCode;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.entity.*;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.util.AbsFactorySecurityManager;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.customercenter.CustomerCenterDelegator;
import cn.caijiajia.channelcore.integration.http.feign.egressgateway.EgressGatewayDelegator;
import cn.caijiajia.channelcore.integration.http.feign.sequence.SequenceDelegator;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 京东云工厂授信回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/2/24
 */
@Slf4j
@Service
public class AbsFactoryNotifyService {

    /**
     * 序列号名称
     */
    private static final String ABS_FACTORY_TRADE = "ABS_FACTORY_TRADE";
    /**
     * 序列号值
     */
    private static final String SEQ_VALUE = "value";
    /**
     * 序列号值
     */
    private static final String ABS_FACTORY_TRADE_PREFIX = "TX";
    /**
     * 身份证类型
     */
    private static final String CERT_TYPE = "0";

    @Resource
    private EgressGatewayDelegator egressGatewayDelegator;
    @Autowired
    private SequenceDelegator sequenceDelegator;
    @Autowired
    private CustomerCenterDelegator customerCenterDelegator;
    @Autowired
    private AbsFactoryConfig absFactoryConfig;
    @Autowired
    private AbsFactorySecurityManager absFactorySecurityManager;

    /**
     * 授信申请回调
     * 京东云工厂仅支持单笔单批,每笔订单就是一笔授信
     * 1.授信申请
     * 2.授信查询
     *
     * @param lendOrder 借款订单
     * @return AbsFactoryBaseResponse
     */
    public AbsFactoryBaseResponse creditApplyNotify(LendOrder lendOrder) {
        // 授信申请
        final AbsFactoryBaseResponse absFactoryBaseResponse = this.creditApply(lendOrder);
        if (absFactoryBaseResponse != null && ResponseCode.CF0000.getCode().equals(absFactoryBaseResponse.getCode())) {
            final String bizContent = absFactoryBaseResponse.getBizContent();
            final CreditApplyRespBizContent creditApplyRespBizContent = JSON.parseObject(bizContent, CreditApplyRespBizContent.class);
            // 授信查询
            return this.creditQuery(creditApplyRespBizContent.getApplicationNo(), lendOrder.getSerial());
        }
        return absFactoryBaseResponse;
    }

    /**
     * 授信申请回调
     *
     * @param lendOrder 借款订单
     * @return AbsFactoryBaseResponse
     */
    public AbsFactoryBaseResponse creditApply(LendOrder lendOrder) {
        // 查询用户实名数据
        final CustomerMainDto customerMainDto = customerCenterDelegator.queryMainInfo(lendOrder.getUid());
        // 构建业务请求
        CreditApplyReqBizContent creditApplyReqBizContent = CreditApplyReqBizContent.builder()
                .outTradeNo(this.geneOutTradeNo())
                .orgCode(absFactoryConfig.getAssetsOrgCode())
                .proNo(absFactoryConfig.getAssetsProNo())
                .applicationNo(lendOrder.getSerial())
                .applyAmount(NumberUtil.fen2Yuan(String.valueOf(lendOrder.getAmount()), 4))
                .userName(Optional.ofNullable(customerMainDto).map(CustomerMainDto::getName).orElse(null))
                .userCertNo(Optional.ofNullable(customerMainDto).map(CustomerMainDto::getCertificateNo).orElse(null))
                .userMobile(Optional.ofNullable(customerMainDto).map(CustomerMainDto::getLatestMobile).orElse(null))
                .userCertType(CERT_TYPE)
                .userBankCard(absFactoryConfig.getUserBankCard())
                .build();
        return this.notify(absFactoryConfig.getCreditApplyUrl(), creditApplyReqBizContent);
    }

    /**
     * 授信查询回调
     *
     * @param outTradeNo    外部流水号
     * @param applicationNo 授信申请单号
     * @return AbsFactoryBaseResponse
     */
    public AbsFactoryBaseResponse creditQuery(String outTradeNo, String applicationNo) {
        // 构建业务请求
        CreditQueryReqBizContent creditQueryReqBizContent = CreditQueryReqBizContent.builder()
                .outTradeNo(outTradeNo)
                .orgCode(absFactoryConfig.getAssetsOrgCode())
                .proNo(absFactoryConfig.getAssetsProNo())
                .applicationNo(applicationNo)
                .build();
        return this.notify(absFactoryConfig.getCreditQueryUrl(), creditQueryReqBizContent);
    }

    /**
     * 接口回调
     *
     * @param methodNotifyUrl 回调方法url
     * @param t               请求体
     * @param <T>             请求体泛型
     * @return AbsFactoryBaseResponse
     */
    public <T> AbsFactoryBaseResponse notify(String methodNotifyUrl, T t) {
        // 构建基础对象
        AbsFactoryBaseRequest baseRequest = AbsFactoryBaseRequest.builder()
                .orgCode(absFactoryConfig.getAssetsOrgCode())
                .proNo(absFactoryConfig.getAssetsProNo())
                .timestamp(DateUtil.currentDate("yyyy-MM-dd HH:mm:ss"))
                .bizContent(JSON.toJSONString(t))
                .build();
        // 加密
        final AbsFactoryBaseRequest encrypt = this.encrypt(baseRequest);
        // 调用外部请求
        String respData = egressGatewayDelegator.post(absFactoryConfig.getAssetsEgressAlias(), methodNotifyUrl, Maps.newHashMap(), encrypt);
        // 解密
        return this.decrypt(respData);
    }

    /**
     * 参数加密
     *
     * @param baseRequest 请求参数
     * @return AbsFactoryBaseRequest
     */
    private AbsFactoryBaseRequest encrypt(AbsFactoryBaseRequest baseRequest) {
        log.info("请求信息【明文】: {}", JSON.toJSONString(baseRequest, SerializerFeature.PrettyFormat));
        baseRequest.setBizContent(absFactorySecurityManager.signEnvelop(baseRequest.getBizContent()));
        log.info("请求信息【密文】: {}", JSON.toJSONString(baseRequest, SerializerFeature.PrettyFormat));
        return baseRequest;
    }

    /**
     * 响应解密
     *
     * @param respData 响应参数
     * @return AbsFactoryBaseResponse
     */
    public AbsFactoryBaseResponse decrypt(String respData) {
        log.info("响应【密文】: {}", respData);
        if (StringUtils.isBlank(respData)) {
            throw new ServiceException("响应报文为空");
        }
        final AbsFactoryBaseResponse absFactoryBaseResponse = JSON.parseObject(respData, AbsFactoryBaseResponse.class);
        if (absFactoryBaseResponse == null) {
            throw new ServiceException("响应报文为空");
        }
        final String code = absFactoryBaseResponse.getCode();
        final ResponseCode responseCode = ResponseCode.fromCode(code);
        // 可重试异常,抛异常重试
        if (Objects.equals(responseCode.getResultType(), ResponseCode.ResultType.FAILURE_RETRYABLE)) {
            throw new ServiceException(responseCode.getCode(), responseCode.getDescription());
        }
        // 成功,解密业务报文,无需重试的异常不解密,使用code码即可
        if (Objects.equals(responseCode.getResultType(), ResponseCode.ResultType.SUCCESS)) {
            absFactoryBaseResponse.setBizContent(absFactorySecurityManager.designEnvelop(absFactoryBaseResponse.getBizContent()));
        }
        log.info("响应【明文】: {}", JSON.toJSONString(absFactoryBaseResponse, SerializerFeature.PrettyFormat));
        return absFactoryBaseResponse;
    }

    /**
     * 生成业务流水号
     * TX+orgCode+yyyyMMdd+sequence
     *
     * @return String
     */
    private String geneOutTradeNo() {
        String sequenceNo;
        try {
            // 从序列号服务获取序列号,并补齐到6位数字
            Map<String, Object> batchSeqNumMap = sequenceDelegator.getBatchSeqNum(ABS_FACTORY_TRADE);
            long value = (long) batchSeqNumMap.get(SEQ_VALUE);
            sequenceNo = String.format("%06d", value);
        } catch (Exception e) {
            throw new ServiceException(String.format("getSequenceNo error by seqName %s", ABS_FACTORY_TRADE), e);
        }
        return ABS_FACTORY_TRADE_PREFIX + absFactoryConfig.getAssetsOrgCode() + DateUtil.currentDate("yyyyMMdd") + sequenceNo;
    }

}
