package cn.caijiajia.repayengine.service.assetbank;

import cn.caijiajia.bankgateway.common.dto.EntryNotifyDto;
import cn.caijiajia.payment.common.resp.MerchantResp;
import cn.caijiajia.payment.feignclient.MerchantConfigFeignClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.service.util.RepayStructMapping;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 小贷无担保扣款单的 Fundcore 出站请求转换服务。
 *
 * <p>该服务仅转换请求对象，不修改扣款单领域对象和落库数据。</p>
 */
@Service
public class XdUnsecuredDeductBillRequestService {

    @Autowired
    private MerchantConfigFeignClient merchantConfigFeignClient;
    @Autowired
    private GrayApiConfigs grayApiConfigs;

    /**
     * 将扣款单转换为 Fundcore 入账请求，并刷新出站渠道字段。
     *
     * @param deductBillList 扣款单列表
     * @return Fundcore 扣款单请求列表
     */
    public List<EntryNotifyDto.DeductBillReq> convert(List<DeductBill> deductBillList) {
        if (CollectionUtils.isEmpty(deductBillList)) {
            return Collections.emptyList();
        }

        // 先复制为独立请求对象，后续渠道转换不会回写扣款单。
        List<EntryNotifyDto.DeductBillReq> requestList =
                RepayStructMapping.INSTANCE.convertDeductBillReqs(deductBillList);
        for (int i = 0; i < deductBillList.size(); i++) {
            refreshFundcoreFields(deductBillList.get(i), requestList.get(i));
        }
        return requestList;
    }

    /**
     * 根据扣款单场景刷新 Fundcore 出站渠道字段。
     *
     * @param deductBill 原始扣款单
     * @param request Fundcore 扣款单请求
     */
    private void refreshFundcoreFields(DeductBill deductBill, EntryNotifyDto.DeductBillReq request) {
        // 线下还款由 Fundcore 脚本处理，沿用原始请求字段且不查询 Payment。
        if (PayType.isAoOfflinePay(deductBill.getPayType())) {
            return;
        }

        // 在线还款的 payChannel 已在扣款单落表前完成路由，此处只读取并校验落库值。
        PayChannel payChannel = deductBill.getPayChannel();
        if (PayChannel.DOCKING != payChannel && PayChannel.PAYMENT != payChannel) {
            throw REExceptionUtils.innerError("小贷无担保扣款单支付渠道非法,deductBillNo:"
                    + deductBill.getDeductBillNo() + ",payChannel:" + payChannel);
        }
        if (PayChannel.PAYMENT == payChannel) {
            // PAYMENT 模式按商户号和原扣款渠道查询主体，再转换为 Fundcore 扣款渠道。
            request.setDeductChannel(queryDeductChannel(request.getDeductMerchantNo(), request.getDeductChannel()));
        }
    }

    /**
     * 查询 Payment 商户主体并转换为 Fundcore 扣款渠道。
     *
     * @param merchantId Payment 商户号
     * @param originalDeductChannel 原扣款渠道
     * @return Fundcore 扣款渠道
     */
    private String queryDeductChannel(String merchantId, String originalDeductChannel) {
        if (StringUtils.isAnyBlank(merchantId, originalDeductChannel)) {
            throw REExceptionUtils.innerError("小贷无担保Payment商户查询参数为空,merchantId:"
                    + merchantId + ",deductChannel:" + originalDeductChannel);
        }

        MerchantResp merchantResp = merchantConfigFeignClient
                .getMerchantConfigDetail(merchantId, originalDeductChannel);
        String merchantSubject = merchantResp == null ? null : merchantResp.getMerchantSubject();
        Map<String, String> subjectChannelMap = grayApiConfigs.getXdUnsecuredSubjectChannelMap();
        String normalizedSubject = StringUtils.lowerCase(StringUtils.trim(merchantSubject), Locale.ROOT);
        // 主体渠道关系由配置维护；配置缺失或主体未命中时禁止向 Fundcore 发送错误渠道。
        String deductChannel = StringUtils.isBlank(normalizedSubject) || subjectChannelMap == null ? null
                : StringUtils.trimToNull(subjectChannelMap.get(normalizedSubject));
        if (StringUtils.isBlank(deductChannel)) {
            throw REExceptionUtils.innerError("小贷无担保Payment商户主体不支持,merchantId:"
                    + merchantId + ",merchantSubject:" + merchantSubject);
        }
        return deductChannel;
    }
}
