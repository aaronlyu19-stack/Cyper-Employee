package cn.caijiajia.channelcoreapi.processor.settlecert;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.settlecert.SettleCertTransTypeEnum;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyResultBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertExtendInfoBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.fundcore.IFundCoreDelegator;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.channelcoreapi.constants.fundcore.FundCoreSettleCertStatusEnum.SUCCESS;

/**
 * 结清证明申请结果查询
 *
 * @author liuchenglong
 * @date 2025/09/06/15:59
 */
@Service
public class SettleCertQueryProcess extends BaseSettleCertProcess {

    @Autowired
    private DelegatorFactory delegatorFactory;

    @Override
    public ProcessResult process(ProcessContext<SettleCertContext> processContext, SettleCertContext settleCertContext) {
        loadIfAbsent(settleCertContext);
        SettleCertApplyBO settleCertApplyBO = settleCertContext.getSettleCertApplyBO();

        // 获取订单和资方
        String bank = settleCertApplyBO.getBank();
        String orderNo = settleCertApplyBO.getOrderNo();
        // 调用资金，查询结清证明开具结果
        IFundCoreDelegator fundCoreDelegator = delegatorFactory.getDelegator(IFundCoreDelegator.class);
        OrderSettleCertApplyBO orderSettleCertApplyBO = new OrderSettleCertApplyBO()
                .setBank(bank)
                .setQueryOrderNo(orderNo);
        OrderSettleCertApplyResultBO orderSettleCertApplyResult = fundCoreDelegator.querySettleCert(orderSettleCertApplyBO);
        // 验证结果,未成功，直接返回
        if (orderSettleCertApplyResult == null || !Objects.equals(orderSettleCertApplyResult.getResult(), SUCCESS.name())) {
            return createPausedProcessResult("查询资金，获取结清证明开具结果未明");
        }

        String bucketName = orderSettleCertApplyResult.getS3Bucket();
        String filePath = orderSettleCertApplyResult.getS3Path();

        SettleCertExtendInfoBO extendInfo = Optional.ofNullable(settleCertApplyBO.getExtendInfo()).orElse(new SettleCertExtendInfoBO());
        settleCertApplyBO.setExtendInfo(extendInfo);

        // 开具成功，如果需要传输，需要校验文件路径是否缺失
        SettleCertTransTypeEnum transType = extendInfo.getTransType();
        boolean filePathMissing = StringUtils.isBlank(bucketName) || StringUtils.isBlank(filePath);
        if (transType != null && filePathMissing) {
            return createPausedProcessResult("结清证明文件路径缺失");
        }

        settleCertApplyBO.setFileBucketName(bucketName);
        settleCertApplyBO.setFilePath(filePath);

        // 更新结清证明申请记录
        updateSettleCertRecord(settleCertApplyBO);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "结清证明申请结果查询";
    }
}
