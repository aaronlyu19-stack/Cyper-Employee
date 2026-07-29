package cn.caijiajia.fundcore.service.fundcore.esign.recharge;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.ContractRechargeReq;
import cn.caijiajia.contract.common.resp.ContractNeedRechargeQueryResp;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.CommonEsignRechargeBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;

/**
 * 根据协议模板回灌协议
 */
@Slf4j
@Service
public class ContractRechargeByTemplateCodeProcess extends AutoNameProcess<CommonEsignRechargeBo> {

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private ContractRechargeToEsignService contractRechargeToEsignService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3Service s3Service;
    @Autowired
    protected RedisSerivce redisSerivce;

    /**
     * 根据templateCode 回灌协议列表
     *
     * @param processContext
     * @param commonEsignRechargeBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<CommonEsignRechargeBo> processContext, CommonEsignRechargeBo commonEsignRechargeBo) {
        if(StringUtils.isNotBlank(redisSerivce.get(commonEsignRechargeBo.getContractRechargePausedRedisKey()))){
            return createPausedProcessResult("Please wait a moment and lend check again");
        }
        //1.判断SFTP上是否有文件，S3协议文件路径
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(commonEsignRechargeBo.getStageOrderNo());
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());

        List<ContractRechargeReq.ContractInfo> contractInfoList = this.bulidContractInfoList(this.convertContractInfoList(commonEsignRechargeBo),
                stageOrder,creditInfo,commonEsignRechargeBo.getBank());

        //2.通知Esign协议协议回灌结果
        contractRechargeToEsignService.pushContractToEsign(contractInfoList, stageOrder);
        return createSuccessProcessResult();
    }

    /**
     * 1.初始化数据至 contract_sign_log表
     * 2.判断OSS上有对应的协议回灌文件，则返回
     *
     * @param contractList 协议列表
     * @param stageOrder 订单信息
     * @param creditInfo 授信信息
     * @param bank 资方
     * @return 待回灌的协议列表
     */
    public List<ContractRechargeReq.ContractInfo> bulidContractInfoList(List<ContractNeedRechargeQueryResp.ContractNeedRechargeInfo> contractList, StageOrder stageOrder, CreditInfo creditInfo, String bank) {
        List<ContractRechargeReq.ContractInfo> contractInfoList = new ArrayList<>();
        contractList.stream().map(contractRecharge -> {
            //待回灌协议初始化
            contractRechargeToEsignService.InitContractSignLog(stageOrder.getStageOrderNo(), bank, contractRecharge.getTemplateCode());
            //获取S3协议文件路径
            String fileName = contractRechargeToEsignService.getContractFilePath(stageOrder, bank, contractRecharge, creditInfo);
            if(Objects.isNull(fileName)){
                fileName = contractRechargeToEsignService.getS3FilePath(stageOrder, bank, contractRecharge.getTemplateCode(), creditInfo);
            }
            log.info("bulidContractInfoList-fileName,{}",fileName);
            if (fileName!=null && s3Service.doesObjectExist(bucketName, fileName)) {
                ContractRechargeReq.ContractInfo contractInfo = new ContractRechargeReq.ContractInfo();
                contractInfo.setFilePath(fileName);
                contractInfo.setTemplateCode(contractRecharge.getTemplateCode());
                contractInfoList.add(contractInfo);
            }else{
                log.info("bulidContractInfoList-fileName-s3notexist,{},{}",fileName, JSONObject.toJSONString(contractRecharge));
            }
            return true;
        }).collect(toList());

        if (contractInfoList.size()  == 0) {
            log.info("bulidContractInfoList已在S3的协议contractInfoList,{},{},{}", JSONObject.toJSONString(contractInfoList),JSONObject.toJSONString(contractList),stageOrder.getStageOrderNo());
            return null;
        }
        return contractInfoList;
    }

    /**
     * 组装需要回灌的协议
     *
     * @param commonEsignRechargeBo commonEsignRechargeBo
     * @return 待回灌的协议
     */
    private List<ContractNeedRechargeQueryResp.ContractNeedRechargeInfo> convertContractInfoList(CommonEsignRechargeBo commonEsignRechargeBo){
        List<ContractNeedRechargeQueryResp.ContractNeedRechargeInfo> contractInfoList = new ArrayList<>();
        ContractNeedRechargeQueryResp.ContractNeedRechargeInfo contractNeedRechargeInfo = new ContractNeedRechargeQueryResp.ContractNeedRechargeInfo();
        contractNeedRechargeInfo.setShuheFileName(commonEsignRechargeBo.getShuheFileName());
        contractNeedRechargeInfo.setTemplateCode(commonEsignRechargeBo.getContractTemplateCode());
        contractInfoList.add(contractNeedRechargeInfo);
        return contractInfoList;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}