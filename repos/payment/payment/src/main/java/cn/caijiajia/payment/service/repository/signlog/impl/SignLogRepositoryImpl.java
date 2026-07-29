package cn.caijiajia.payment.service.repository.signlog.impl;

import cn.caijiajia.payment.common.bo.input.SignLogInput;
import cn.caijiajia.payment.common.bo.output.SignLogOutput;
import cn.caijiajia.payment.common.bo.SignLogBo;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.service.repository.signlog.ISignLogRepository;
import cn.caijiajia.payment.util.PagingUtils;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019-01-15
 */
@Service
public class SignLogRepositoryImpl implements ISignLogRepository {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Override
    public SignLogOutput getSignLogV2(SignLogInput signLogInput) {
        if(SignCardTypeEnum.ORDINARY.equals(signLogInput.getType())){
            return getOrdinarySignLogV2(signLogInput);
        }else if(SignCardTypeEnum.AGREEMENT.equals(signLogInput.getType())){
            return getAgreementSignLogV2(signLogInput);
        }else if(SignCardTypeEnum.ONE_CLICK_BIND.equals(signLogInput.getType())){
            return getAgreementSignLogV3(signLogInput);
        }else{
            return null;
        }
    }

    /**
     * 获取普通验卡信息
     */
    private SignLogOutput getOrdinarySignLogV2(SignLogInput signLogInput){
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
        PagingResult<PaymentTrans> pagingResult = PagingUtils.convertToPagingResult(pageInfo);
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
    private SignLogOutput getAgreementSignLogV2(SignLogInput signLogInput) {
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
        PagingResult<PaymentTrans> pagingResult = PagingUtils.convertToPagingResult(pageInfo);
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
    private SignLogOutput getAgreementSignLogV3(SignLogInput signLogInput) {
        PaymentTransExample signContractNoLogExample = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = signContractNoLogExample.createCriteria();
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
            signContractNoLogExample.setOrderByClause(signLogInput.getOrderColumn()+" "+ (StringUtils.isNotBlank(signLogInput.getSort())?signLogInput.getSort():"desc"));
        }
        PageInfo<PaymentTrans> pageInfo = PageHelper.startPage(signLogInput.getPageNum(), signLogInput.getPageSize())
                .doSelectPageInfo(() -> paymentTransMapper.selectByExample(signContractNoLogExample) );
        PagingResult<PaymentTrans> pagingResult = PagingUtils.convertToPagingResult(pageInfo);
        SignLogOutput signLogOutput = modelMapper.map(pagingResult,SignLogOutput.class);
        signLogOutput.setRecords(ConvertUtils.convert(pagingResult.getRecords(), paymentTrans -> {
            SignLogBo signLogBo = modelMapper.map(paymentTrans, SignLogBo.class);
            if(TransResultStatus.UNKNOWN.name().equals(paymentTrans.getResult())){

            }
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

    @Override
    public long countSignLogPaymentTrans(String uid, String cardNo, TransResultStatus status, ThirdPartyChannel channel, String merchantId, String idNo, String mobile) {
        Args.notBlank(uid, "uid");
        Args.notBlank(cardNo, "cardNo");
        Args.notNull(status, "status");
        Args.notNull(channel, "channel");

        PaymentTransExample signLogExample = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = signLogExample.createCriteria()
                .andUidEqualTo(uid)
                .andCardNoEqualTo(cardNo)
                .andResultEqualTo(status.name())
                .andThirdPartyChannelEqualTo(channel.name())
                .andTransTypeEqualTo(TransType.SIGN.toString());
        if (StringUtils.isNotBlank(merchantId)) {
            criteria.andThirdPartyMerchIdEqualTo(merchantId);
        }
        if (StringUtils.isNotBlank(idNo)) {
            criteria.andCertificateNoEqualTo(idNo);
        }
        if (StringUtils.isNotBlank(mobile)) {
            criteria.andMobileEqualTo(mobile);
        }
        return paymentTransMapper.countByExample(signLogExample);
    }

}
