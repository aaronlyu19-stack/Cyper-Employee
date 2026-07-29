package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.constant.ProductContractSceneEnum;
import cn.caijiajia.lendengine.service.esign.IEsignService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 协议生成任务
 *
 * @author 付晓飞
 * @date 2025/4/22 17:32
 */
@Slf4j
@JobInfo
public class EsignGenerateJob extends JobExecutor {

    @Autowired
    private IEsignService esignService;

    @Override
    public JobResult execute(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            return JobResult.success();
        }
        JSONObject jsonObject = JSON.parseObject(externalData);
        // 批量生成授信合同
        String orderNos = jsonObject.getString(ProductContractSceneEnum.CREDIT_PRODUCT.name());
        if (StringUtils.isNotBlank(orderNos)) {
            String[] orderNoArr = orderNos.split(",");
            for (String orderNo : orderNoArr) {
                try {
                    esignService.doProductCreditContract(orderNo);
                } catch (Exception e) {
                    log.warn("批量生成授信合同失败，orderNo:{}", orderNo, e);
                }
            }
        }

        // 批量生成产品借款合同
        String productOrderNos = jsonObject.getString(ProductContractSceneEnum.LEND_PRODUCT.name());
        if (StringUtils.isNotBlank(productOrderNos)) {
            String[] orderNoArr = productOrderNos.split(",");
            for (String orderNo : orderNoArr) {
                try {
                    esignService.doProductContract(orderNo);
                } catch (Exception e) {
                    log.warn("批量生成产品借款合同失败，orderNo:{}", orderNo, e);
                }
            }
        }
        return JobResult.success();
    }
}
