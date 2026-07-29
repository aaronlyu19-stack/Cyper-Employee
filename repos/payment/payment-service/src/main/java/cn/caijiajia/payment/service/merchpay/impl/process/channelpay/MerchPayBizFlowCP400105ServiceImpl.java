package cn.caijiajia.payment.service.merchpay.impl.process.channelpay;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.merchpay.JointMerchPayDetailInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 渠道代付-代付结果查询后置处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_400105)
public class MerchPayBizFlowCP400105ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private IMerchPayService merchPayService;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        if (!isJointPay(merchPayApplyContext)) {
            // 非联合代付交易
            return createSuccessProcessResult();
        }

        // 保存联合代付明细
        JointMerchPayDetailInfoInput jointMerchPayDetailInfoInput = buildJointMerchPayDetailInfoInput(merchPayApplyContext);
        merchPayService.saveJointPayDetail(jointMerchPayDetailInfoInput);

        return createSuccessProcessResult();
    }

    /**
     * 构建联合代付明细信息
     *
     * @param merchPayApplyContext 交易上下文
     * @return 联合代付明细信息
     */
    private JointMerchPayDetailInfoInput buildJointMerchPayDetailInfoInput(MerchPayApplyContext merchPayApplyContext) {
        JointMerchPayDetailInfoInput jointMerchPayDetailInfoInput = new JointMerchPayDetailInfoInput();
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        jointMerchPayDetailInfoInput.setTransSerial(merchPayTransInfo.getTransLogTransSerialFullParam());
        jointMerchPayDetailInfoInput.setEntityTypeEnum(merchPayTransInfo.getEntityTypeEnum());
        jointMerchPayDetailInfoInput.setJointMerchPayDetailList(merchPayTransInfo.getJointMerchPayDetailList());

        ChannelInfoBo channelInfoBoFullParam = merchPayApplyContext.getChannelInfoBoFullParam();
        jointMerchPayDetailInfoInput.setJointMerchPayConfigInfoList(channelInfoBoFullParam.getJointMerchPayConfigInfoListFullParam());
        return jointMerchPayDetailInfoInput;
    }

    /**
     * 是否联合代付交易
     *
     * @param merchPayApplyContext 交易上下文
     * @return true 是 false 否
     */
    private boolean isJointPay(MerchPayApplyContext merchPayApplyContext) {
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        EntityTypeEnum entityTypeEnum = merchPayTransInfo.getEntityTypeEnum();
        if (!EntityTypeEnum.XD.equals(entityTypeEnum)) {
            // 当前只有小贷主体交易支持联合代付
            return false;
        }

        // 联合代付交易明细非空
        return CollectionUtils.isNotEmpty(merchPayTransInfo.getJointMerchPayDetailList());
    }
}
