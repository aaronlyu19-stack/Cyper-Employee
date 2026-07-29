package cn.caijiajia.fundcore.job.esign.qinnobank.service;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.RepayPlan;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.job.lpr.aibank.AIBankExcelPropertyIndexMode;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.EasyExcelUtil;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.excel.support.ExcelTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;

/**
 * @ClassName AbstractCommonCertificateJob
 * @Description 放款代偿结清证明抽象处理
 * @Author wangweiye
 * @Date 2023/6/7 14:31
 * @Version 1.0
 **/
@Slf4j
public abstract class AbsCommonProofIficate implements CommonProofIficateService {
    public final static String FIX_GENERATE_CONTRACT = "fundcore_common_proof_apply";
    public final String ORDER_OVER =  "ORDER_OVER";
    public final String COMPENSATORY_OVER =  "COMPENSATORY_OVER";
    @Autowired
    BizFlowFactory bizFlowFactory;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Override
    public void execute(CommonProofBankDto certificateDto) {
        //数据校验以及逻辑处理
        doExecute(certificateDto);
    }

    abstract public JobResult doExecute(CommonProofBankDto certificateDto);

    /**
     * 获取代偿订单
     * @param certDto
     * @return
     */
    List<StageOrder> getCompenStageOrder(CommonProofBankDto certDto) {
        List<RepayPlan> repayPlans = new ArrayList<>();
        List<StageOrder> orderList =new ArrayList<>();
        //获取代偿
        if (StringUtils.isNotBlank(certDto.getOssPath())) {
            repayPlans = repayPlanService.listByOrders(readOssFile(certDto.getOssPath()), certDto.getBank());
        } else if(CollectionUtils.isNotEmpty(certDto.getOrderNos())){
            repayPlans = repayPlanService.listByDateAndActualLabel(certDto.getBank(),certDto.getOrderNos());
        }else if (StringUtils.isNotBlank(certDto.getAssetId())) {
            repayPlans = repayPlanService.listByDateAndActualLabel(certDto.bizStartDate(), certDto.bizEndDate(),certDto.getBank(),certDto.getAssetId());
        }else{
            repayPlans = repayPlanService.listByDateAndActualLabel(certDto.bizStartDate(), certDto.bizEndDate(),certDto.getBank());
        }
        //获取最后一期
        Collection<RepayPlan> repayPlanList = repayPlans.stream().collect(Collectors.groupingBy(RepayPlan::getStageOrderNo, Collectors.collectingAndThen(
                Collectors.reducing((a, b) -> a.getStageNo() > b.getStageNo() ? a : b), Optional::get
        ))).values();
        //获取资金配置中心
        Map centerMap = getfundingCenterMap(repayPlanList, certDto.getBank());
        //获取回购逻辑
        List<RepayPlan> repayPlanOver = repayPlanList.stream().filter(v -> {
            if (ORDER_OVER.equals(centerMap.get(v.getAssetId()))) {
                return v.getFundStatus().intValue() == 3 && v.getTotalStage().intValue() == v.getStageNo().intValue();
            }
            return false;
        }).collect(Collectors.toList());
        orderList = repayPlanToOrder(orderList,repayPlanOver,ORDER_OVER);
        //获取代偿逻辑
        List<RepayPlan> repayPlansCompens = repayPlanList.stream().filter(v -> {
            if (COMPENSATORY_OVER.equals(centerMap.get(v.getAssetId()))) {
                return v.getFundStatus().intValue() == 3 ;
            }
            return false;
        }).collect(Collectors.toList());
        orderList = repayPlanToOrder(orderList,repayPlansCompens,COMPENSATORY_OVER);
        return Optional.ofNullable(orderList).orElse(new ArrayList<>());
    }

    private List<StageOrder> repayPlanToOrder(List<StageOrder> orderList, List<RepayPlan> repayPlanOver, String orderOver) {
        if(ORDER_OVER.equals(orderOver)){
            orderList.addAll(repayPlanOver.stream().map(v -> {
                StageOrder stageOrder = new StageOrder();
                stageOrder.setUid(stageOrderService.getStageOrderByStageOrderNo(v.getStageOrderNo()).getUid());
                stageOrder.setFund(v.getFund());
                stageOrder.setStageOrderNo(v.getStageOrderNo());
                stageOrder.setLoanReceiptNo(v.getLoanReceiptNo());
                stageOrder.setAssetId(v.getAssetId());
                return stageOrder;
            }).collect(Collectors.toList()));
        }
        if(COMPENSATORY_OVER.equals(orderOver)){
            orderList.addAll(repayPlanOver.stream().map(v -> {
                StageOrder stageOrder = new StageOrder();
                stageOrder.setUid(stageOrderService.getStageOrderByStageOrderNo(v.getStageOrderNo()).getUid());
                stageOrder.setFund(v.getFund());
                stageOrder.setStageOrderNo(v.getStageOrderNo());
                stageOrder.setLoanReceiptNo(v.getLoanReceiptNo());
                stageOrder.setAssetId(v.getAssetId());
                stageOrder.setTotalStage(v.getStageNo());
                return stageOrder;
            }).collect(Collectors.toList()));
        }
        return orderList;
    }


    private Map getfundingCenterMap(Collection<RepayPlan> repayPlanList,String bankCode) {
        HashMap<String, String> fundingMap = new HashMap<>();
        //获取资金包
        List<String> assetIdList = repayPlanList.stream().map(v -> v.getAssetId()).distinct().collect(Collectors.toList());
        //调用配置中心赋值为key
        assetIdList.forEach(
                v->{
                    FundConfigLendConfig lendConfig = fundWorkshopConfigClient.getLendConfig(bankCode, v);
                    String compensation = lendConfig.getCompensationCertConfigModule().getCreateTimeCompensation();
                    if(StringUtils.isNotEmpty(compensation)){
                        fundingMap.put(v,compensation);
                    }

                }
        );
        return fundingMap;
    }


    /**
     * 获取结清订单
     * @param certDto
     * @return
     */
    List<StageOrder> getSettleStageOrder(CommonProofBankDto certDto) {
        List<StageOrder> stageOrder;
        if (StringUtils.isNotBlank(certDto.getOssPath())) {
            stageOrder = stageOrderService.queryOrdersByOrderOnAndPayOff(readOssFile(certDto.getOssPath()));
        } else if(StringUtils.isNotBlank(certDto.getAssetId())) {
            stageOrder = stageOrderService.queryOrdersByLoanAndPayOffBetween(certDto.bizStartDate(), certDto.bizEndDate(), certDto.getBank(),certDto.getAssetId());
        }else{
            stageOrder = stageOrderService.queryOrdersByLoanAndPayOffBetween(certDto.bizStartDate(), certDto.bizEndDate(), certDto.getBank());
        }
        List<String> clearingList = Arrays.asList(ClearingRepayLabelEnum.COMPENSATORY.getCode(), ClearingRepayLabelEnum.BUYBACK.getCode());
        List<StageOrder> settleOrder = stageOrder.stream().filter(v -> {
            return !clearingList.contains(getRepayPlansByLastPeriod(v).getActualLabel());
        }).collect(Collectors.toList());
        return Optional.ofNullable(settleOrder).orElse(new ArrayList<>());
    }

    /**
     * 获取放款订单
     * @param certDto
     * @return
     */
    List<StageOrder> getLendingStageOrder(CommonProofBankDto certDto) {
        List<StageOrder> stageOrder;
        if (StringUtils.isNotBlank(certDto.getOssPath())) {
            stageOrder = stageOrderService.queryOrdersByOrderNo(readOssFile(certDto.getOssPath()));
        } else if (StringUtils.isNotBlank(certDto.getDay())) {
            stageOrder = stageOrderService.queryOrdersByLoan(certDto.bizStartDate(certDto.getDay()), certDto.bizEndDate(), certDto.getBank());
        } else {
            stageOrder = stageOrderService.queryOrdersByLoan(certDto.bizStartDate(), certDto.bizEndDate(), certDto.getBank());
        }
        return Optional.ofNullable(stageOrder).orElse(new ArrayList<>());
    }

    /**
     * 读取oss文件列
     * @param filePath 文件路径
     * @return oss订单列表
     */
    List<String> readOssFile(String filePath) {
        boolean isExist = s3Service.doesObjectExist(bucketName, filePath);
        List<String> orders = new ArrayList<>();
        log.info("读取文件是否存在，文件{}, {},{}", filePath, isExist, bucketName);
        if (isExist) {
            InputStream inputStream = s3Service.downloadFile(bucketName, filePath);
            List<Object> objectList = EasyExcelUtil.readExcelWithModel(inputStream, AIBankExcelPropertyIndexMode.class, ExcelTypeEnum.XLSX);
            List<AIBankExcelPropertyIndexMode> aiBankFileExcelList = (List) objectList;
            orders = aiBankFileExcelList.stream().map(AIBankExcelPropertyIndexMode::getOuterOrderId).collect(Collectors.toList());
        }
        if (orders.isEmpty()) {
            throw new CjjServerException(1001, "没有获取到订单");
        }
        return orders;
    }

    private RepayPlanItemBo getRepayPlansByLastPeriod(StageOrder order){
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(order.getStageOrderNo(), order.getFund());
        List<RepayPlanItemBo> repayPlanItemBosList = repayPlanItemBos.stream().sorted(Comparator.comparing(RepayPlanItemBo::getStageNo).reversed()).limit(1).collect(Collectors.toList());
        if(repayPlanItemBosList.size() != 1){
            throw new CjjServerException(1001, "获取最后一期代偿失败");
        }
        return repayPlanItemBosList.get(0);
    }


}
