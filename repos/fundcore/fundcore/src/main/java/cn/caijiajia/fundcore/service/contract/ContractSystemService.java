package cn.caijiajia.fundcore.service.contract;

import cn.caijiajia.contract.common.req.*;
import cn.caijiajia.contract.common.req.create.BankVoucherCreatedReq;
import cn.caijiajia.contract.common.req.show.ShowStaticCatalogReq;
import cn.caijiajia.contract.common.resp.*;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.bo.StaticMappingRuleResp;
import cn.caijiajia.esign.common.bo.TemplateByStaticMappingRuleForm;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.fundcore.enums.StatusEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 与协议系统交互处理类
 *
 * @author 黄士民
 * @date 2024/10/14 10:30
 */
@Slf4j
@Service
public class ContractSystemService {

    @Autowired
    private ContractFeignClient contractFeignClient;

    @Autowired
    private EsignFeignDelegator esignFeignDelegator;


    /**
     * 根据uid + 场景 + bank，获取当前场景下有哪些协议需要上传给资方，针对还呗已生成的协议
     *
     * @param uid       用户uid
     * @param sceneType 场景
     * @param bank      资方
     */
    public ContractSceneTemplateMappingResp getTemplateMappings(String uid, String sceneType, String scenePeriod, String bank) {
        List<String> bankList = Lists.newArrayList(bank);
        ShowStaticCatalogReq showStaticCatalogReq = new ShowStaticCatalogReq();
        showStaticCatalogReq.setScenePeriod(scenePeriod);
        showStaticCatalogReq.setUid(uid);
        showStaticCatalogReq.setSceneType(sceneType);
        showStaticCatalogReq.setBanks(bankList);
        return contractFeignClient.getTemplateMappings(showStaticCatalogReq);
    }

    /**
     * 根据模版code，获取需要上传协议的文件地址
     *
     * @param uid
     * @param bizSerial
     * @param templateCodeList
     * @return
     */
    public List<ContractSnapshotResponse> queryContractSnapshotsInfo(String uid, String bizSerial, List<String> templateCodeList) {
        ContractQuerySnapshotsReq contractInfoQueryReqV2 = new ContractQuerySnapshotsReq();
        contractInfoQueryReqV2.setUid(uid);
        contractInfoQueryReqV2.setTemplateCodes(templateCodeList);
        contractInfoQueryReqV2.setBizSerial(bizSerial);
        return contractFeignClient.querySnapshotsInfoByRule(contractInfoQueryReqV2);
    }

    /**
     * 根据模版code，外加时间区间，获取需要上传协议的文件地址
     *
     * @param uid
     * @param templateCodeList
     * @return
     */
    public List<ContractSnapshotResponse> queryContractSnapshotsInfo(String uid, List<String> templateCodeList) {
        ContractQuerySnapshotsReq contractInfoQueryReqV2 = new ContractQuerySnapshotsReq();
        contractInfoQueryReqV2.setUid(uid);
        contractInfoQueryReqV2.setTemplateCodes(templateCodeList);
        return contractFeignClient.querySnapshotsInfoByRule(contractInfoQueryReqV2);
    }

    /**
     * 查询协议生成结果
     *
     * @param uid
     * @param templateCodes
     * @param bizSerial
     * @return
     */
    public ContractCreatedQueryResp queryContractInfo(String uid, List<String> templateCodes, String bizSerial) {
        ContractInfoQueryReq contractInfoQueryReq = ContractInfoQueryReq.builder()
                .uid(uid)
                .templateCodeList(templateCodes)
                .bizSerial(bizSerial).build();
        return contractFeignClient.queryContractInfo(contractInfoQueryReq);
    }

    /**
     * 获取需要上传的协议列表
     *
     * @param uid
     * @param rhTemplateCodes
     * @param zxTemplateCodes
     * @return
     */
    public List<ContractSnapshotResponse> queryNeedUploadContractInfo(String uid, String bizSerial, List<String> newTemplateCodes,
                                                                      List<String> rhTemplateCodes, List<String> zxTemplateCodes) {


        // 优先根据流水号 + 新的code查询协议
        List<ContractSnapshotResponse> responses = queryContractSnapshotsInfo(uid, bizSerial, newTemplateCodes);
        if (newTemplateCodes.size() == responses.size()) {
            return responses;
        }

        List<String> templateCodes = Lists.newArrayList();
        templateCodes.addAll(rhTemplateCodes);
        templateCodes.addAll(zxTemplateCodes);
        List<ContractSnapshotResponse> contractSnapshotResponses = queryContractSnapshotsInfo(uid, templateCodes);
        // 根据协议的创建时间，进行倒叙排序
        contractSnapshotResponses.sort(Comparator.comparing(ContractSnapshotResponse::getCreatedAt).reversed());

        List<ContractSnapshotResponse> finalContract = new ArrayList<>();

        ContractSnapshotResponse rhContract = contractSnapshotResponses.stream().filter(resp -> rhTemplateCodes.contains(resp.getTemplateCode())).findFirst().orElse(null);
        ContractSnapshotResponse zxContract = contractSnapshotResponses.stream().filter(resp -> zxTemplateCodes.contains(resp.getTemplateCode())).findFirst().orElse(null);

        Optional.ofNullable(rhContract).ifPresent(finalContract::add);
        Optional.ofNullable(zxContract).ifPresent(finalContract::add);

        return finalContract;
    }


    /**
     * 按需查询需要上传合同信息
     *
     * @param uid              uid
     * @param bizSerial        bizSerial
     * @param newTemplateCodes newTemplateCodes
     * @param oldTemplateCodes targetCodes
     * @return
     */
    public List<ContractSnapshotResponse> queryNeedUploadContractInfoByCreditType(String uid, String bizSerial,
                                                                                  List<String> newTemplateCodes, List<String> oldTemplateCodes) {
        // 优先根据流水号 + 新的code查询协议
        List<ContractSnapshotResponse> responses = queryContractSnapshotsInfo(uid, bizSerial, newTemplateCodes);
        if (newTemplateCodes.size() == responses.size()) {
            return responses;
        }
        List<String> templateCodes = Lists.newArrayList();
        templateCodes.addAll(oldTemplateCodes);
        List<ContractSnapshotResponse> contractSnapshotResponses = queryContractSnapshotsInfo(uid, templateCodes);
        // 根据协议的创建时间，进行倒叙排序
        contractSnapshotResponses.sort(Comparator.comparing(ContractSnapshotResponse::getCreatedAt).reversed());
        List<ContractSnapshotResponse> finalContract = new ArrayList<>();
        ContractSnapshotResponse contract = contractSnapshotResponses.stream().filter(resp -> templateCodes.contains(resp.getTemplateCode())).findFirst().orElse(null);
        Optional.ofNullable(contract).ifPresent(finalContract::add);
        return finalContract;
    }

    /**
     * 凭证生成接口
     * @param req
     * @return
     */
    public ContractCreatedRespV2 voucherContractCreated(BankVoucherCreatedReq req) {
        return contractFeignClient.voucherContractCreated(req);
    }

    /**
     * 凭证生成接口
     *
     * @param req 请求参数
     * @return 结果
     */
    public ContractCreatedRespV2 certGenerateApply(ContractCreatedReq req) {
        return contractFeignClient.commonContract(req);
    }

    /**
     * 查询协议快照信息
     *
     * @param req 请求参数
     * @return 返回数据
     */
    public ContractCreatedRespV2 querySnapshotsInfo(ContractInfoQueryReqV2 req) {
        return contractFeignClient.querySnapshotsInfo(req);

    }

    /**
     * 查询模版映射规则
     *
     * @param banks 银行
     * @param assetIds 资金包
     * @param loanStep 环节
     * @return 返回数据
     */
    public List<StaticMappingRuleResp> queryStaticMappingRuleTemplates(ArrayList<String> banks, ArrayList<String> assetIds,
                                                                       String loanStep, String jointModel, String equityModel) {
        TemplateByStaticMappingRuleForm form = new TemplateByStaticMappingRuleForm();
        form.setBanks(banks);
        form.setAssetIds(assetIds);
        form.setSceneCode(loanStep);
        form.setJointModel(jointModel);
        form.setEquityModel(equityModel);
        return esignFeignDelegator.queryStaticMappingRuleTemplates(form);
    }

    /**
     * 协议回灌接口
     * @param orderNo 订单号
     * @param uid uid
     * @param bucketName 桶名
     * @param contractInfoList 协议信息列表
     * @return 状态
     */
    public StatusEnum contractRecharge(String orderNo, String uid, String bucketName, List<ContractRechargeReq.ContractInfo> contractInfoList) {
        ContractRechargeReq contractRechargeReq = ContractRechargeReq.builder().orderNo(orderNo)
                .uid(uid)
                .bucketName(bucketName)
                .contractInfoList(contractInfoList).build();
        ContractCreatedResp contractCreatedResp = contractFeignClient.contractRecharge(contractRechargeReq);
        if (contractCreatedResp != null) {
            return StatusEnum.SUCCESS;
        }
        return StatusEnum.FAIL;
    }

}
