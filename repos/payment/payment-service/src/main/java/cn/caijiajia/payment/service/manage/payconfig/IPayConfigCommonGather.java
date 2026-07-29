package cn.caijiajia.payment.service.manage.payconfig;

import java.util.List;
import java.util.Optional;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.manage.s3file.S3FilePath;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;

/**
 * @author liMingLiang
 * @date 2019-06-19
 */
public interface IPayConfigCommonGather {

    List<MulShareInfo> shareMerchantInfos(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType);

    Optional<BizCodeConfig> merchPayChannelByBizCode(String bizCode, BizTypeEnum bizType);

    Optional<String> merchantIdInitialize(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType);

    List<S3FilePath> s3fileListByPayChannel(PayChannelEnum payChannel);
}
