package cn.caijiajia.fundcore.job.esign.qinnobank.service;

import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofEnum.*;

/**
 * @ClassName CommonCertiBizFlowService
 * @Description TODO
 * @Author wangweiye
 * @Date 2023/6/7 14:34
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonProofBizFlowService extends AbsCommonProofIficate {

    @Autowired
    private CertDealBaseService certDealBaseService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private Configs configs;
    private static final String FILTER_PROOF_ORDER = "filterProofOrder";

    @Override
    public JobResult doExecute(CommonProofBankDto certDto) {
        certDto.getCommonProofEnums().forEach(
                v -> {
                    List<StageOrder> stageOrders = new ArrayList<>();
                    if (CollectionUtils.isNotEmpty(certDto.getOrderNos())) {
                        if(certDto.getBank().equals(BankEnum.LANZHOUBANK.name()) && v.equals(COMPENSATION)){
                            stageOrders.addAll(listStageOrder(v, certDto));
                        }else{
                            stageOrders.addAll(stageOrderService.listByOrderNo(certDto.getOrderNos()));
                        }
                    } else {
                        stageOrders.addAll(listStageOrder(v, certDto));
                    }
                    stageOrders = filterOrderNo(stageOrders, certDto.getBank());
                    handApplyProofFlow(stageOrders, v, certDto);
                }
        );
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 获取不同场景下所需订单
     */
    public List<StageOrder> listStageOrder(CommonProofEnum v, CommonProofBankDto certDto) {
        switch (v) {
            case SETTLE:
                return getSettleStageOrder(certDto);
            case LOAN:
                return getLendingStageOrder(certDto);
            case COMPENSATION:
                return getCompenStageOrder(certDto);
        }
        return null;
    }

    /**
     * 创建业务流
     *
     * @param orders          订单列表
     * @param commonProofEnum 场景类型
     */
    public void handApplyProofFlow(List<StageOrder> orders, CommonProofEnum commonProofEnum,CommonProofBankDto certDto) {
        orders.forEach(v -> {
            if (isOrderStatus(v, commonProofEnum.name()) || Boolean.TRUE.equals(certDto.getForceReload())) {
                String bizSerial = UuidUtils.getUuid();
                CertApplyGwTransBo transBo = CertApplyGwTransBo.builder()
                        .uid(v.getUid())
                        .bank(v.getFund())
                        .sftpModel(certDto.getSftpModel())
                        .orderNo(v.getStageOrderNo())
                        .statusType(commonProofEnum)
                        .lendApplyNo(v.getTransSerial())
                        .loanReceiptNo(v.getLoanReceiptNo())
                        .stageNo(v.getTotalStage() != null && COMPENSATION.name().equals(commonProofEnum.name()) ? v.getTotalStage() : null)
                        .bizSerial(bizSerial).build();

                log.info("commonProofIficateJobcommonProofIficateJob-transBo=,{}", JSONObject.toJSON(transBo));
                bizFlowFactory.createBizFlow(FIX_GENERATE_CONTRACT, bizSerial, Maps.newHashMap(), transBo);
            }
        });

        //判断是否有值 判断当前期数与存储的期数是否相同

    }

    public boolean isOrderStatus(StageOrder stageOrder, String proofType) {
        List<CertDataInfo> certDataInfos = certDealBaseService.selectCertDataByOrderList(stageOrder, proofType);
        if (CollectionUtils.isEmpty(certDataInfos)) {
            return true;
        } else {
            List<String> certDataList = certDataInfos.stream().filter(v -> StringUtils.isNotBlank(v.getRsv2())).map(v -> v.getRsv2()).sorted(Comparator.reverseOrder()).collect(Collectors.toList());
            if (stageOrder.getTotalStage() != null && certDataList.size() > 0) {
                return Integer.parseInt(certDataList.get(0)) < stageOrder.getTotalStage();
            }

        }
        return false;
    }


    public void fixProof(StageOrder stageOrder,CommonProofEnum proofEnum) {
        String bizSerial = UuidUtils.getUuid();

        List<CertDataInfo> certDataInfos = certDealBaseService.selectCertDataByOrderList(stageOrder, proofEnum.name());
        if (CollectionUtils.isNotEmpty(certDataInfos) && certDataInfos.stream().anyMatch(v -> !StatusEnum.SUCCESS.name().equals(v.getPullStatus()))) {
            List<CertDataInfo> certDataInfoList = certDataInfos.stream().filter(v -> !StatusEnum.SUCCESS.name().equals(v.getPullStatus())).collect(Collectors.toList());

            if (COMPENSATION.equals(proofEnum)) {
                certDataInfoList = certDataInfoList.stream().filter(v -> StringUtils.isNotBlank(v.getRsv2()) && Integer.parseInt(v.getRsv2()) == stageOrder.getTotalStage()).collect(Collectors.toList());
            }
            if (CollectionUtils.isNotEmpty(certDataInfoList)) {
                CertDataInfo certDataInfo = certDataInfoList.stream().max(Comparator.comparing(CertDataInfo::getId)).get();
                bfFlowService.updateFlowStatusToSuc(Arrays.asList(certDataInfo.getRsv1()));
                certDataInfo.setRsv1(bizSerial);
                certDealBaseService.updateCertDataInfo(certDataInfo);
            }
        }

        CertApplyGwTransBo transBo = CertApplyGwTransBo.builder()
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund())
                .orderNo(stageOrder.getStageOrderNo())
                .statusType(proofEnum)
                .stageNo(stageOrder.getTotalStage() != null && COMPENSATION.name().equals(proofEnum.name()) ? stageOrder.getTotalStage() : null)
                .bizSerial(bizSerial).build();

        log.info("FixStockProofFixer-transBo=,{}", JSONObject.toJSON(transBo));
        bizFlowFactory.createBizFlow(FIX_GENERATE_CONTRACT, bizSerial, Maps.newHashMap(), transBo);

    }

    @SuppressWarnings("unchecked")
    private List<StageOrder> filterOrderNo(List<StageOrder> orderList, String bank) {
        if (CollectionUtils.isEmpty(orderList)) {
            return Lists.newArrayList();
        }
        Map<String, Object> filterProofOrderMap = configs.getBankProperties().get(FILTER_PROOF_ORDER);
        if (MapUtils.isEmpty(filterProofOrderMap)) {
            return orderList;
        }
        if (filterProofOrderMap.containsKey(bank)) {
            if (filterProofOrderMap.get(bank) instanceof List) {
                List<String> list = (List<String>) filterProofOrderMap.get(bank);
                return orderList.stream()
                        .filter(order -> order != null && list.contains(order.getAssetId()))
                        .collect(Collectors.toList());
            }
        }
        return orderList;
    }
}
