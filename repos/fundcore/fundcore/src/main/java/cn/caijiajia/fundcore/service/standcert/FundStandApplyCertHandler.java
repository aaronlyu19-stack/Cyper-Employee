package cn.caijiajia.fundcore.service.standcert;


import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.req.ApplyFundCertReq;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.cert.CertApplyModeEnum;
import cn.caijiajia.fundcore.enums.cert.CertGenerationMethodEnum;
import cn.caijiajia.fundcore.enums.cert.CertPullStatus;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standcert.repository.CertDataRepository;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.UndeclaredThrowableException;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum.FUND_JOINT_LOAN;


/**
 * 证明申请 处理器
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
@Slf4j
@Component
public class FundStandApplyCertHandler {

    @Autowired
    private CertDataQueryService certDataQueryService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Autowired
    private CertDataRepository certDataRepository;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private FundStandCertService fundStandCertService;
    // 静态常量，避免重复创建列表
    private static final List<String> VALID_BIZ_FLOW_STATUSES = Arrays.asList(BizFlowStatus.PAUSED.name(), BizFlowStatus.INIT.name());


    /**
     * 申请凭证
     * 根据提供的申请信息，检查凭证是否存在，如果不存在则创建并记录申请信息
     *
     * @param applyFundCertReq 包含申请凭证所需信息的请求对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void applyCert(ApplyFundCertReq applyFundCertReq) {
        // 根据阶段订单号获取阶段订单信息，以便获取 assetId
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(applyFundCertReq.getStageOrderNo());
        // 使用统一的配置获取方法，支持 asset 维度降级到 fund 维度
        CertConfigBo  certConfigBo = fundStandCertService.getCertConfig(
                applyFundCertReq.getBank(),
                stageOrder.getAssetId(),
                applyFundCertReq.getCertType()
        );

        if (certConfigBo == null) {
            log.warn("FundStandApplyCertHandler,bank:{},assetId:{},certType:{} not support",
                applyFundCertReq.getBank(), stageOrder.getAssetId(), applyFundCertReq.getCertType());
            return;
        }
        // 不是还呗申请，并且是资方生成的凭证，则不处理(默认为资方申请)
        if (!CertApplyModeEnum.HB_APPLY.name().equals(certConfigBo.getApplyMode())
                && CertGenerationMethodEnum.FUND_GEN.equals(certConfigBo.getGenMethod())) {
            log.warn("FundStandApplyCertHandler,bank:{},{} not support", applyFundCertReq.getBank(), applyFundCertReq.getCertType());
            return;
        }
        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
        // 校验申请信息
        checkApplyCert(applyFundCertReq, stageOrder);
        // 匹配并获取凭证数据信息
        CertDataInfo certDataInfo = matchCertData(applyFundCertReq);
        // 检查凭证是否已存在，如果存在则记录警告日志并返回
        if (ifExist(certDataInfo, applyFundCertReq)) {
            log.warn("凭证已存在，无需申请,{}", JSONObject.toJSONString(applyFundCertReq));
            return;
        }
        boolean jointLoan = jointLoanService.isJointLoan(orderExtendBo);
        // 生成唯一的业务流水号
        String bizSerial = UuidUtils.getUuid();
        // 构建凭证申请的业务对象
        FundCertApplyBo transBo = FundCertApplyBo.builder()
                .applyFundCertReq(applyFundCertReq)
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund())
                .certTypeEnum(CertTypeEnum.getByName(applyFundCertReq.getCertType()))
                .orderNo(stageOrder.getStageOrderNo())
                .bizSerial(bizSerial)
                .stageOrder(stageOrder)
                .ifRetry(Optional.ofNullable(applyFundCertReq.getIfRetry()).orElse(false))
                .certNeedReCharge(jointLoan && certConfigBo.isCertNeedReCharge())
                .jointLoan(jointLoan)
                .build();
        // 记录本次申请信息
        recordCertDataInfo(transBo, certDataInfo);
        // 记录凭证申请的业务对象信息
        log.info("FundStandApplyCertHandler-transBo=,{}", JSONObject.toJSON(transBo));
        // 创建并启动业务流程
        Map<String, Object> facts = Maps.newHashMap();
        String bizKey = configs.getBankProperties().get("stand_cert_apply").get("biz_key").toString();
        // 根据生成方式获取业务流key
        if (jointLoan && CertGenerationMethodEnum.HB_GEN.equals(certConfigBo.getGenMethod())) {
            // 联合贷凭证为还呗生成，中原代偿凭证为资方生成，按照配置来
            // 还呗生成使用业务流：PF-subflowfundcore_standard_info_upload_migrate
            bizKey = configs.getBankProperties().get("hb_cert_generate").get("biz_key").toString();
            // 添加联合贷凭证生成标识
            facts.put("jointLoanCertGenerate", YesNoEnum.YES);
            LendTransBo lendTransBo = jointLoanService.buildJointLoanCertBo(stageOrder, transBo);

            bizFlowFactory.createBizFlow(bizKey, bizSerial, facts, lendTransBo);
            return;
        }
        bizFlowFactory.createBizFlow(bizKey, bizSerial, facts, transBo);
    }

    /**
     * 检查本次请求是否合规
     * @param applyFundCertReq
     * @param stageOrder
     */
    private void checkApplyCert(ApplyFundCertReq applyFundCertReq, StageOrder stageOrder) {
        if (CertTypeEnum.SETTLE.name().equals(applyFundCertReq.getCertType())) {
            if (!StageOrderStatus.PAY_OFF.name().equals(stageOrder.getFundStatus())) {
                throw new RuntimeException("凭证申请：订单未结清，无法开具结清证明");
            }
        }
    }


    /**
     * 记录本次申请信息
     *
     * @param bo                  证书申请对象
     * @param localCertDataInfo 证书数据信息对象
     * @return
     */
    private void recordCertDataInfo(FundCertApplyBo bo, CertDataInfo localCertDataInfo) {
        // 提取申请资金证书的请求信息
        ApplyFundCertReq applyFundCertReq = bo.getApplyFundCertReq();
        if (localCertDataInfo == null) {
            // 获取订单信息
            StageOrder order = bo.getStageOrder();
            // 构建凭证数据信息对象，包含源文件和目标文件的详细信息
            CertDataInfoBo certDataInfoBo = CertDataInfoBo.builder()
                    .uid(order.getUid())
                    .certType(bo.getCertTypeEnum().name())
                    .bankCode(bo.getBank())
                    .bankName(BankEnum.valueOf(bo.getBank()).getBankName())
                    .orderNo(order.getStageOrderNo())
                    .pullStatus(CertPullStatus.PROCESS.name())
                    .loanReceiptNo(order.getLoanReceiptNo())
                    .bankFileDate(applyFundCertReq.getBizDate())
                    .rsv1(bo.getBizSerial())
                    .build();
            // 如果期数存在，则设置保留字段2
            if (applyFundCertReq.getStageNo() != null) {
                certDataInfoBo.setRsv2(applyFundCertReq.getStageNo().toString());
            }
            // 将证书数据信息保存到证书数据信息系统中
            certDataRepository.saveCertData(certDataInfoBo);
            return;
        }

        // 如果是重试，则走全字段更新，将路径值清空
        if (bo.isIfRetry()) {
            localCertDataInfo.setBankFileDate(applyFundCertReq.getBizDate());
            localCertDataInfo.setRsv1(bo.getBizSerial());
            localCertDataInfo.setPullStatus(CertPullStatus.PROCESS.name());
            localCertDataInfo.setTargetOssIndex(null);
            localCertDataInfo.setSourceOssIndex(null);
            certDataRepository.updateAllCertData(localCertDataInfo);
            return;
        }
        // 如果已经存在，则更新最新证书申请信息
        CertDataInfoBo changeDataInfoBo = CertDataInfoBo.builder()
                .bankFileDate(applyFundCertReq.getBizDate())
                .rsv1(bo.getBizSerial())
                .pullStatus(CertPullStatus.PROCESS.name())
                .build();
        certDataRepository.updateCertData(changeDataInfoBo, localCertDataInfo.getId());
    }

    /**
     * 判断是否已经存在
     *
     * @param certDataInfo     证书数据信息对象
     * @param applyFundCertReq 申请证书的请求对象
     * @return
     */
    private boolean ifExist(CertDataInfo certDataInfo, ApplyFundCertReq applyFundCertReq) {
        if (certDataInfo == null) {
            return false;
        }
        //
        // 判断是否为重试拉取，如果是则直接重试
        if (Boolean.TRUE.equals(Optional.ofNullable(applyFundCertReq.getIfRetry()).orElse(Boolean.FALSE))) {
            // 强制重试，则直接结束还在处理的业务流
            setFlow2End(certDataInfo);
            return false;
        }
        // 判断是否已经拉取成功过，除非指定重试才重新拉取
        boolean ifSuccess = CertPullStatus.SUCCESS.name().equals(certDataInfo.getPullStatus());
        if (ifSuccess) {
            return true;
        }
        BfFlowInfo bfFlowInfo = getCertFlow(certDataInfo);
        // 存在业务流，且状态为处理中，则返回true
        return bfFlowInfo != null && VALID_BIZ_FLOW_STATUSES.contains(bfFlowInfo.getExecStatus());
    }

    /**
     * 结束还在执行的凭证业务流
     * @param certDataInfo
     */
    private void setFlow2End(CertDataInfo certDataInfo) {
        BfFlowInfo bfFlowInfo = getCertFlow(certDataInfo);
        if (bfFlowInfo == null || BizFlowStatus.SUCCESS.name().equals(bfFlowInfo.getExecStatus())) {
            return;
        }
        boolean locked = distributedLock.tryLock("docking trade:" + bfFlowInfo.getBizSerial());
        if (!locked) {
            return;
        }
        try {
            bfFlowService.updateFlowStatusToSuc(Collections.singletonList(bfFlowInfo.getBizSerial()));
        } finally {
            distributedLock.unlock("docking trade:" + bfFlowInfo.getBizSerial());

        }
    }

    private BfFlowInfo getCertFlow(CertDataInfo certDataInfo) {
        // 判断是否已经创建过业务流，如果创建过，则判断是否在执行中
        String bizSerial = certDataInfo.getRsv1();
        if (StringUtils.isBlank(bizSerial)) {
            return null;
        }
        return  bfFlowService.queryBfFlow(bizSerial, null);
    }

    /**
     * 根据申请证书请求匹配证书数据信息
     * 此方法根据不同的证书类型和条件来选择合适的证书数据信息
     *
     * @param applyFundCertReq 申请证书的请求对象，包含证书类型、资方代码、订单号等信息
     * @return 返回匹配到的证书数据信息对象，如果没有匹配到则返回null
     */
    private CertDataInfo matchCertData(ApplyFundCertReq applyFundCertReq) {
        // 创建证书数据信息查询对象并设置查询条件
        CertDataInfoBo certDataInfoBo = new CertDataInfoBo();
        certDataInfoBo.setCertType(applyFundCertReq.getCertType());
        certDataInfoBo.setBankCode(applyFundCertReq.getBank());
        certDataInfoBo.setOrderNo(applyFundCertReq.getStageOrderNo());

        // 查询符合条件的证书数据信息列表
        List<CertDataInfo> certDataInfos = certDataQueryService.listCertDataInfo(certDataInfoBo);

        // 如果查询结果为空，则直接返回null
        if (CollectionUtils.isEmpty(certDataInfos)) {
            return null;
        }

        // 如果证书类型不是代偿类型，则直接返回查询结果中的第一个元素
        if (!CertTypeEnum.COMPENSATION.name().equals(applyFundCertReq.getCertType())) {
            return certDataInfos.get(0);
        }

        // 如果申请请求中包含了期次号，则根据期次号进一步过滤证书数据信息
        if (applyFundCertReq.getStageNo() != null) {
            List<CertDataInfo> filterCertDataInfoList = certDataInfos.stream()
                    .filter(v -> StringUtils.isNotBlank(v.getRsv2()) && applyFundCertReq.getStageNo() == Integer.parseInt(v.getRsv2()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(filterCertDataInfoList)) {
                // 返回过滤结果中的第一个元素
                return filterCertDataInfoList.get(0);
            }
        }

        // 如果证书类型是代偿类型但没有期次号，则根据资方文件日期来匹配证书数据信息
        CertDataInfo certDataInfo = certDataInfos.stream()
                .filter(v -> v.getBankFileDate().equals(applyFundCertReq.getBizDate()))
                .findFirst()
                .orElse(null);

        // 返回匹配结果
        return certDataInfo;
    }

}
