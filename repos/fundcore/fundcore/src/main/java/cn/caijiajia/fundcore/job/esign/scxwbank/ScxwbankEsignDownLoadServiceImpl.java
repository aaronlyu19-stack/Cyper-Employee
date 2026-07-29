package cn.caijiajia.fundcore.job.esign.scxwbank;

import cn.caijiajia.contract.common.constant.ScenePeriodsEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.CommonEsignRechargeBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.ContractParam;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ContractRechargeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractParamService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ContractRechageFileOperateService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.esign.IEsignDownLoadService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 四川新网银行协议回灌下载
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SCXWBANK)
public class ScxwbankEsignDownLoadServiceImpl implements IEsignDownLoadService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private Configs configs;

    @Autowired
    private ContractParamService contractParamService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private ContractRechageFileOperateService contractRechageFileOperateService;

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate, String type) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);

        List<ContractParam> contractParamList = contractParamService.queryContractParam(stageOrder.getStageOrderNo(), stageOrder.getFund());
        if (contractParamList == null) {
            return;
        }

        Map<String,Object> contractRechargeMap = this.getContractRechargeInfo(stageOrder.getFund());

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());

        //放款订单如果是首次授信，需要调资方接口回灌授信协议
        for (ContractParam contractParam : contractParamList) {
            //根据【contract_param】判断协议
            //授信阶段的协议
            if (contractParam.getScenePeriod().contains(ScenePeriodsEnum.CREDIT_BANK_B.name())
                    || contractParam.getScenePeriod().contains(ScenePeriodsEnum.CREDIT_BANK_AS.name())) {
                Map<String,List<String>> creditRechargeMap = (Map<String, List<String>>) contractRechargeMap.get("CREDIT");
                creditRechargeMap.forEach((key,value)->{
                    ((List<String>) value).forEach(v->{
                        transfer(stageOrder,execDate,v,key,getCertNo(stageOrder),type,"CREDIT",creditInfo);
                    });

                });
            }
            //放款阶段的协议
            if (contractParam.getScenePeriod().contains(ScenePeriodsEnum.LEND_BANK_B.name())
                    || contractParam.getScenePeriod().contains(ScenePeriodsEnum.LEND_BANK_AS.name()) ) {
                Map<String,List<String>> lendRechargeMap = (Map<String, List<String>>) contractRechargeMap.get("LEND");
                lendRechargeMap.forEach((key,value)->{
                    ((List<String>) value).forEach(v->{
                        transfer(stageOrder,execDate,v,key,getCertNo(stageOrder),type,"LEND",creditInfo);
                    });

                });
            }
        }

    }

    /**
     * 获取资方返回的用户ID，即[credit_info].certNo
     * @param stageOrder
     * @return
     */
    private String getCertNo(StageOrder stageOrder){
        LendProcessParam lendProcessParam = JSONObject.parseObject(stageOrder.getRespInfo(), LendProcessParam.class);
        CreditApplyResult creditApplyResult =  Optional.ofNullable(lendProcessParam.getCreditResult()).orElse(null);
        if(Objects.nonNull(creditApplyResult)){
            return creditApplyResult.getCertNo();
        }
        return "";
    }

    /**
     * 判断OSS上是否存在文件
     * 【按订单重拉的无需判断，需重复请求filegw覆盖原文件[避免文件损坏的情况]；日常增量订单若OSS上存在文件则无需重复拉文件】
     *
     * @param order
     * @param contractType
     * @param type
     * @param actionPhase
     * @param creditInfo
     * @return
     */
    private boolean doesObjectExist(StageOrder order, String contractType,String type,String actionPhase,
                                    CreditInfo creditInfo){
        if(Objects.equals(type, ContractRechargeEnum.RECHARGE_BY_DIF.getCode())){
            return false;
        }
        //组装shuheFileName
        String shuheFileName = Optional.ofNullable(actionPhase).map(phase -> {
                if ("CREDIT".equals(phase)) {
                    return "${creditApplyNo}_" + contractType + ".pdf";
                } else if ("LEND".equals(phase)) {
                    return "${lendApplyNo}_" + contractType + ".pdf";
                }
                return "";
            }).orElse("");

        if(StringUtils.isBlank(shuheFileName)){
            return false;
        }
        CommonEsignRechargeBo commonEsignRechargeBo = CommonEsignRechargeBo.builder()
                .bank(order.getFund())
                .contractTemplateCode(null)
                .shuheFileName(shuheFileName)
                .stageOrderNo(order.getStageOrderNo())
                .bizDate(DateUtils.dateToString(order.getBizDate(),DateStyle.YYYYMMDD)).build();
        boolean existFile =  contractRechageFileOperateService.doesObjectExist(commonEsignRechargeBo,order,creditInfo);
        return existFile;
    }

    /**
     *  新网银行协议ID查询、文件下载鉴权、文件下载
     * @param order
     * @param execDate
     * @param contractType
     * @param relativeType
     * @param type
     * @return
     */
    protected FileTransferResultBo transfer(StageOrder order, Date execDate,String contractType,String relativeType,
                                            String certNo,String type,String actionPhase,CreditInfo creditInfo) {

        //添加判断逻辑，若JOB增量回灌的协议订单，OSS上如果存在该文件，则无需请求filegw将文件从SFTP转存到OSS
        boolean existFile = doesObjectExist(order,contractType,type,actionPhase,creditInfo);
        if(existFile){
            return null;
        }
        // FileGW扩展字段
        Map<String, Object> exts = Maps.newHashMap();

        exts.put("stageOrderNo", order.getStageOrderNo());
        exts.put("applyNo", order.getTransSerial());
        exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));
        exts.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
        exts.put("loanNo", order.getLoanReceiptNo());
        exts.put("transSerial", order.getTransSerial());
        exts.put("loanBizNo", JSONObject.parseObject(order.getRespInfo()).getString("loanBizNo"));
        exts.put("creditApplyNo",order.getCreditApplyNo());
        //协议类型
        exts.put("contractType",contractType);
        //合同关联阶段
        exts.put("relativeType",relativeType);
        //用户编号userId
        exts.put("certNo",certNo);

        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .ext(exts)
                .build();
        String req = JSON.toJSONString(node);
        ObtainContractIdResp obtainContractIdResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.OBTAIN_CONTRACT_FILEID,
                req, ObtainContractIdResp.class);
        String fileId = Optional.ofNullable(obtainContractIdResp.getRespJson()).map(v -> v.getString("fileId")).orElse(null);
        if (!Objects.equals(obtainContractIdResp.getStatus(), StatusEnum.SUCCESS) || Objects.isNull(fileId)) {
            log.warn("{}执行文件传输失败，没有成功获取到资方合同的fileId,fundgw请求参数：{}，result:{}",
                    order.getFund(), req, JSON.toJSONString(obtainContractIdResp));
            return FileTransferResultBo.builder().status(obtainContractIdResp.getStatus()).bizSerial(node.getBizSerial()).build();
        }
        exts.put("fileId", fileId);
        node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .ext(exts)
                .build();
        req = JSON.toJSONString(node);
        obtainContractIdResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.CONTRACT_DOWN,
                req, ObtainContractIdResp.class);
        if (!Objects.equals(obtainContractIdResp.getStatus(), StatusEnum.SUCCESS)) {
            log.warn("{}执行文件传输失败,fundgw请求参数：{}", order.getFund(), req);
        }
        return FileTransferResultBo.builder().status(obtainContractIdResp.getStatus()).bizSerial(node.getBizSerial()).build();
    }

    /**
     * 获取配置的协议场景规则
     *
     * @param bank
     * @return
     */
    private Map<String, Object> getContractRechargeInfo(String bank) {
        Map<String, Object> contractRechage = Optional.ofNullable(configs.getBankProperties().get(bank)).orElse(null);
        return contractRechage;
    }
}