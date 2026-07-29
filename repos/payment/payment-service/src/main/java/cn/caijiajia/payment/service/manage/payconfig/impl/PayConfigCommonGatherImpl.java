package cn.caijiajia.payment.service.manage.payconfig.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.manage.field.FileField;
import cn.caijiajia.payment.domain.bo.manage.s3file.S3FilePath;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import org.apache.commons.lang3.tuple.Pair;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019-06-19
 */
@Service
public class PayConfigCommonGatherImpl implements IPayConfigCommonGather {

    @Autowired
    private PayConfigDataService payConfigDataService;

    @Override
    public List<MulShareInfo> shareMerchantInfos(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType) {
        return payConfigDataService.shareMerchantInfos(bizCode, payChannel, bizType);
    }

    @Override
    public Optional<BizCodeConfig> merchPayChannelByBizCode(String bizCode, BizTypeEnum bizType) {
        return payConfigDataService.payChannelEnabledByBizCode(bizCode, bizType);
    }

    @Override
    public Optional<String> merchantIdInitialize(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType) {
        return payConfigDataService.merchantIdInitialize(bizCode, payChannel, bizType);
    }

    @Override
    public List<S3FilePath> s3fileListByPayChannel(PayChannelEnum payChannel) {
        List<Pair<String, FileField>> fileFieldList = payConfigDataService.s3FileList(payChannel);
        return fileFieldList.stream().map(item -> S3FilePath.build(item.getRight(), item.getLeft())).collect(Collectors.toList());
    }
}
