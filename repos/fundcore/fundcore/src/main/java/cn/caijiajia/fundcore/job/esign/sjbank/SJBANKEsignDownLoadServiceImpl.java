package cn.caijiajia.fundcore.job.esign.sjbank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.contract.common.resp.ContractNeedRechargeQueryResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ContractRechargeDownLoadResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ContractRechargeToEsignService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.esign.IEsignDownLoadService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.Date;
import java.util.List;

/**
 * 盛京银行协议回灌
 *
 * @author huchen
 * @date 2025/01/22
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.SJBANK)
public class SJBANKEsignDownLoadServiceImpl implements IEsignDownLoadService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ContractRechargeToEsignService contractRechargeToEsignService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    private static final String TEMPLATE_CODE = "templateCode";
    private static final String CREDIT_APPLY_NO = "creditApplyNo";
    private static final String LEND_APPLY_NO = "lendApplyNo";
    private static final String CONTENT_TYPE = "pdf";
    private static final String PREFIX = "EsignRecharge_SJBANK/";

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate, String type) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        List<ContractNeedRechargeQueryResp.ContractNeedRechargeInfo> rechargeContractlist = contractRechargeToEsignService.getRechargeContractlist(stageOrder);
        if (CollectionUtils.isEmpty(rechargeContractlist)) {
            log.info("从协议系统未获取到订单{}需要回灌的协议", orderNo);
        }
        rechargeContractlist.forEach(rechargeInfo -> {
            try {
                // 文件转移
                transfer(stageOrder.getFund(), stageOrder, rechargeInfo.getTemplateCode());
            } catch (Exception e) {
                log.warn("执行文件转移失败：[{}]", e.getMessage());
            }
        });

    }

    /**
     * 执行文件传输 (报文网关做转存)
     *
     * @param bank
     * @param order
     * @return
     */
    private void transfer(String bank, StageOrder order, String templateCode) {
        JSONObject transBo = new JSONObject();
        transBo.put(TEMPLATE_CODE, templateCode);
        transBo.put(CREDIT_APPLY_NO, order.getCreditApplyNo());
        transBo.put(LEND_APPLY_NO, order.getTransSerial());
        ContractRechargeDownLoadResult downLoadResult = fundGatewayAdaptor.sendMsg(bank,
                TransCodeEnum.CONTRACT_DOWN, JSON.toJSONString(transBo), ContractRechargeDownLoadResult.class);

        if (downLoadResult != null && StatusEnum.SUCCESS.equals(downLoadResult.getStatus())) {
            byte[] decode = Base64.getDecoder().decode(downLoadResult.getFileContent());
            try (InputStream inputStream = new ByteArrayInputStream(decode)) {
                s3Service.uploadFile(bucketName, PREFIX + downLoadResult.getFileName(), inputStream, CONTENT_TYPE);
            } catch (Exception e) {
                log.warn("协议回灌失败！原因：【{}】", e.getMessage());
            }
        }
    }
}
