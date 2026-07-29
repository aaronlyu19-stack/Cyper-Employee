package cn.caijiajia.payment.mgr.service.payconfig;

import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.util.PayExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 策略码服务
 *
 * @author: wuqingwu
 * @create: 2025/05/14 17:05
 */
@Service
public class BizCodeService {
    /**
     * 苏商代付指定策略码
     */
    private static String SMB_BIZ_CODE = "SSQF";
    @Autowired
    private IBizCodeRepository bizCodeRepository;

    /**
     * 查询策略码配置信息
     *
     * @param payChannel 支付渠道
     * @return 策略码配置信息
     */
    public BizCodeConfig getSmbBizCodeConfig(PayChannelEnum payChannel) {
        Optional<BizCodeConfig> bizCodeConfigOptional = bizCodeRepository.getOne(SMB_BIZ_CODE, payChannel, BizTypeEnum.MERCH_PAY, true);
        if(bizCodeConfigOptional.isPresent()){
            return bizCodeConfigOptional.get();
        }
        throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.BIZCODE_NOT_FUND_DOCKER);
    }
}
