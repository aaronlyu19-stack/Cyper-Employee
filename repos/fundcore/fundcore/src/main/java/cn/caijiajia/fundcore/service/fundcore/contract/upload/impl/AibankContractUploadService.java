package cn.caijiajia.fundcore.service.fundcore.contract.upload.impl;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.ObtainDataService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.transfer.ESignTransferAssembleService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description TODO
 * @Author zhuangyusong
 * @Date 2020/7/31 11:42 上午
 **/

@Slf4j
@Service
public class AibankContractUploadService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FileTransferService fileTransferService;
    @Autowired
    private ESignTransferAssembleService eSignTransferAssembleService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private ObtainDataService obtainDataService;
    @Autowired
    private Configs configs;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    /**
     * 补传已经生成的协议
     *
     * @param orderNo
     */
    public void reUpLoadContract(String orderNo) {
        LendTransBo lendTransBo = buildTransNode(orderNo);
        log.info("百信补传协议请求参数:{}", lendTransBo);
        // 执行文件上传
        try {
            if (null != lendTransBo.getFileTransferBo()) {
                FileTransferNode node = lendTransBo.getFileTransferBo().getFirst();
                while (node != null) {
                    FileTransferResultBo result = fileTransferService.executeFileTransfer(node);
                    if (result.getStatus() == StatusEnum.SUCCESS) {
                        node = node.getNext();
                        lendTransBo.getFileTransferBo().setFirst(node);
                    } else {
                        //此处做修复，防止网关返回失败的时候陷入循环
                        node = node.getNext();
                        lendTransBo.getFileTransferBo().setFirst(node);
                        log.info("百信补传合同--传输失败,node:{}", JSONObject.toJSONString(node));
                    }
                }
            }
        } catch (Exception e) {
            log.warn("百信补传合同--传输失败", e);
        }
    }

    /**
     * 生成协议及上传
     *
     * @param orderNo
     */
    public void generatedContractAndTransfer(String orderNo) {
        LendTransBo lendTransBo = buildLendTransBo(orderNo);
        log.info("百信生成及上传协议请求参数:{}", lendTransBo);
        LendForm lendForm = lendTransBo.getLendForm();
        Map<String, Object> facts = new HashMap<>();
        facts.put("creditApply", "creditApplyFlag");
        Map<String, String> lendSuccessGenContractMap = configs.getLendSuccessGenContractMap();
        if (MapUtils.isNotEmpty(lendSuccessGenContractMap) && lendSuccessGenContractMap.containsKey(lendTransBo.getBank())) {
            String bizKey = lendSuccessGenContractMap.get(lendTransBo.getBank());
            if (StringUtils.isNotBlank(bizKey)) {
                String bizSerial = String.join("_", lendForm.getStageOrderNo(), bizKey, "New");
                log.info("百信生成及上传协议请求参数:{}, 业务流key:{}", lendTransBo, bizSerial);
                bizFlowFactory.createBizFlow(bizKey, bizSerial, facts, lendTransBo);
            } else {
                log.warn("bizKey为空，请检查相关配置");
            }
        }

    }

    /**
     * 构建协议生成及传输所需要的参数
     *
     * @param orderNo
     * @return
     */
    protected LendTransBo buildLendTransBo(String orderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        UserApplyInfoResp userInfo = obtainDataService.getUserInfo(stageOrder.getUid());
        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        lendForm.setStageOrderNo(orderNo);
        lendForm.setUid(stageOrder.getUid());
        lendForm.setAssetId(stageOrder.getAssetId());
        lendForm.setDebitCardNo(userInfo.getDebitCardNo() == null ? userInfo.getCreditCardNo() : userInfo.getDebitCardNo());
        lendForm.setCreditCardNo(userInfo.getCreditCardNo());
        lendForm.setBizSerial(stageOrder.getBizSerial());
        lendForm.setCreditTime(creditInfo.getCreatedAt());
        lendForm.setIdNo(userInfo.getIdentificationNo());
        lendTransBo.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        lendTransBo.setAssetId(stageOrder.getAssetId());
        lendTransBo.setBizSupport(BizSupportEnum.LEND);
        lendTransBo.setLendForm(lendForm);
        lendTransBo.setShareGroup(creditInfo.getShareGroup());
        Map<String, String> map = new HashMap<>();
        map.put("contributorTotilAlias", "中信百信银行股份有限公司");
        map.put("contributionProportion", "100");
        map.put("contributorTotilGuaranteeAlias", "中信百信银行股份有限公司");
        lendTransBo.setLendProcess(LendProcessParam.builder().creditApplyNo(creditInfo.getCreditNo()).lendResult(QuotaHandleResult.builder().lendExtParam(map).actualLendDt(stageOrder.getBizDate()).build()).build());
        return lendTransBo;
    }


    /**
     * 构建协议传输Node
     *
     * @param orderNo
     * @return
     */
    protected LendTransBo buildTransNode(String orderNo) {
        LendTransBo lendTransBo = buildLendTransBo(orderNo);
        //封装传输Node
        try {
            FileTransferNode transferNode = eSignTransferAssembleService.transfer(lendTransBo, "reUploadContract");
            FileTransferBo fileTransferBo = FileTransferBo.builder().bank(DbKeyThreadlocalStore.getBankThreadLocal()).first(transferNode).build();
            lendTransBo.setFileTransferBo(fileTransferBo);
        } catch (Exception e) {
            log.warn("百信构建协议传输Node失败", e);
        }
        return lendTransBo;
    }


}
