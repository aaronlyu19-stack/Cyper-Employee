package cn.caijiajia.accountingoperation.service.manualdeduct;
import java.util.Date;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductBatchBO;
import cn.caijiajia.accountingoperation.common.bo.DefaultDebitCardBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductEntranceEnum;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionBatchQueryReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionSubmitInput;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionBatchQueryInfoResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionBatchQueryResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.StageOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.domain.ManualDeductBatchExample;
import cn.caijiajia.accountingoperation.mapper.ManualDeductBatchMapper;
import cn.caijiajia.accountingoperation.service.CardCommonService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.sunline.cls.param.sdk.ProductFactoryManager;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductBatchManage;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionSubmitReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BatchDeductSubmitStatusEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductBatch;
import cn.caijiajia.loan.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2021-08-13 14:51
 **/

@Service
@Slf4j
public class ManualDeductBatchService {

    @Autowired
    private Configs configs;

    @Autowired
    private ManualDeductBatchManage manualDeductBatchManage;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Autowired
    private CardCommonService cardCommonService;

    @Autowired
    private ProductFactoryManager productFactoryManager;

    @Autowired
    private ManualDeductBatchMapper manualDeductBatchMapper;

    public void batchSubmit(Integer shardingTotal, Integer shardingItem, String extData){
        Date bizDate = DateUtil.convert2Date(DateUtil.convert2Str(new Date(), DateUtil.N_Y_R),DateUtil.N_Y_R);
        ManualDeductBatchBO manualDeductBatchBO = new ManualDeductBatchBO();
        manualDeductBatchBO.setShardingTotal(shardingTotal == null ? 1 : shardingTotal);
        manualDeductBatchBO.setShardingItem(shardingItem == null ? 0 : shardingItem);
        manualDeductBatchBO.setHandleStatus(BatchDeductSubmitStatusEnum.U.name());
        manualDeductBatchBO.setBizDate(bizDate);
        manualDeductBatchBO.setLimtCnt(configs.getManualDeductConfigBo().getBatchSubmitSize());
        log.info("manualDeductBatchBO = {}", JSON.toJSONString(manualDeductBatchBO));

        List<ManualDeductBatch> manualDeductBatches = manualDeductBatchManage.queryHandleDatas(manualDeductBatchBO);
        if(CollectionUtils.isEmpty(manualDeductBatches)){
            return;
        }
        List<String> orderNoList = manualDeductBatches.stream().map(ManualDeductBatch::getOrderNo).collect(Collectors.toList());
        StageOrdersResp stageOrdersResp = manualDeductCommonService.queryOrderInfo(null, orderNoList);
        Map<String, OrdersInfo> ordersInfoMap;
        if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            ordersInfoMap = new HashMap<>();

        }else {
            ordersInfoMap = stageOrdersResp.getOrdersInfoList().stream()
                    .collect(Collectors.toMap(OrdersInfo::getOrderNo, Function.identity()));
        }

        for (ManualDeductBatch item :manualDeductBatches){
            OrdersInfo ordersInfo = ordersInfoMap.get(item.getOrderNo());
            ManualDeductionSubmitReq manualDeductionSubmitReq= new ManualDeductionSubmitReq();
            // 构建提交请求体
            boolean flag = buildManualDeductionSubmitReq(manualDeductionSubmitReq, item, ordersInfo);
            if(flag){
                log.info("批次号 = {}, 构建请求体 = {}", item.getBatchNo(), JSON.toJSONString(manualDeductionSubmitReq));
                submitDeduct(manualDeductionSubmitReq, item);
            }
        }

        //更新提交状态
        manualDeductBatchManage.batchUpdate(manualDeductBatches);

    }

    /**
     * 构建提交请求体
     * @param manualDeductionSubmitReq
     * @param item
     * @param ordersInfo
     * @return
     */
    private boolean buildManualDeductionSubmitReq(ManualDeductionSubmitReq manualDeductionSubmitReq, ManualDeductBatch item, OrdersInfo ordersInfo){
        if(ordersInfo == null){
            item.setHandleStatus(BatchDeductSubmitStatusEnum.F.name());
            item.setStatusDesc("订单不存在");
            return false;
        }
        String channel = ordersInfo.getChannel();
        boolean cardNumberBeEmpty = Constants.TCJR.equals(channel);

        if(productFactoryManager.isBillingByProductGroupCd(ordersInfo.getProductGroupCd())){
            item.setHandleStatus(BatchDeductSubmitStatusEnum.F.name());
            item.setStatusDesc("暂不支持账单制扣款");
            return false;
        }

        List<OrdersInfo.PlanInfo> overDuePlanList = ordersInfo.getPlanInfoList().stream()
                .filter(it -> !StageOrderStatusEnum.PAY_OFF.name().equals((it.getLendStatus()))
                        && cn.caijiajia.accountingoperation.util.DateUtil.compareDate(it.getRepaymentDate(), new Date()) <=0
                ).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(overDuePlanList)){
            item.setHandleStatus(BatchDeductSubmitStatusEnum.F.name());
            item.setStatusDesc("不存在待还分期");
            return false;
        }
        String cardId;

        if (configs.getManualDeductConfigBo().isGrayDefaultCard()){
            DefaultDebitCardBo debitCardBo = Optional.ofNullable(cardCommonService.getDefaultDebitCardV2(ordersInfo.getUid(),
                    ordersInfo.getBusinessType(),
                    null,
                    channel)).orElse(new DefaultDebitCardBo());
            cardId = debitCardBo.getCardId();
        }else {
            DefaultDebitCardResp defaultDebitCardResp =  Optional.ofNullable(cardCommonService.getDefaultDebitCard(ordersInfo.getUid(),
                    ordersInfo.getBusinessType(),
                    ordersInfo.getBank(),
                    channel)).orElse(new DefaultDebitCardResp());
            cardId = defaultDebitCardResp.getCardId();
        }

        if(!cardNumberBeEmpty && StringUtils.isBlank(cardId)){
            item.setHandleStatus(BatchDeductSubmitStatusEnum.F.name());
            item.setStatusDesc("默认扣款卡不存在");
            return false;
        }

        List<TrailOrderInfo> trailOrderInfoList = new ArrayList<>();
        Integer deductAmount = 0;
        for (OrdersInfo.PlanInfo plan : overDuePlanList) {
            TrailOrderInfo trailOrderInfo = new TrailOrderInfo();
            trailOrderInfo.setOrderNo(item.getOrderNo());
            trailOrderInfo.setStagePlanNo(plan.getStagePlanNo());
            trailOrderInfoList.add(trailOrderInfo);
            deductAmount = deductAmount + plan.getLeftAmount();

        }
        manualDeductionSubmitReq.setUid(ordersInfo.getUid());
        manualDeductionSubmitReq.setDeductAmount(deductAmount);
        manualDeductionSubmitReq.setDeductCardId(cardId);
        manualDeductionSubmitReq.setDeductTag(DeductTagEnum.O.name());
        manualDeductionSubmitReq.setOperator(item.getOperatorId());
        manualDeductionSubmitReq.setExtraOperator(item.getExtraOperator());
        manualDeductionSubmitReq.setIsRequired(Indicator.B.name());
        manualDeductionSubmitReq.setTrailOrderInfoList(trailOrderInfoList);
        manualDeductionSubmitReq.setCardNumberBeEmpty(cardNumberBeEmpty ? Constants.Y : Constants.N);
        return true;

    }

    /**
     * 提交扣款
     * @param manualDeductionSubmitReq
     * @param manualDeductBatch
     */
    private void submitDeduct(ManualDeductionSubmitReq manualDeductionSubmitReq, ManualDeductBatch manualDeductBatch){
        try {
            ManualDeductionSubmitInput input = new ManualDeductionSubmitInput();
            input.setBatch(true);
            input.setBatchNo(manualDeductBatch.getBatchNo());
            input.setManualDeductionSubmitReq(manualDeductionSubmitReq);
            input.setBatchId(manualDeductBatch.getId());
            //批量扣款默认来源Ares
            input.setEntrance(ManualDeductEntranceEnum.Ares.name());
            manualDeductCommonService.manualDeductSubmit(input);
            manualDeductBatch.setHandleStatus(BatchDeductSubmitStatusEnum.S.name());
            manualDeductBatch.setStatusDesc(BatchDeductSubmitStatusEnum.S.getDesc());
        }catch (Exception e){
            manualDeductBatch.setHandleStatus(BatchDeductSubmitStatusEnum.F.name());
            manualDeductBatch.setStatusDesc(StringUtils.left(e.getMessage(),120));
            log.warn("batch submit manualDeductSubmit,{}",e);
        }

    }

    public ManualDeductionBatchQueryResp manualDeductionBatchQuery(ManualDeductionBatchQueryReq manualDeductionBatchQueryReq){
        String bizSerial = manualDeductionBatchQueryReq.getBizSerial();
        Date bizDate = manualDeductionBatchQueryReq.getBizDate();
        String operatorId = manualDeductionBatchQueryReq.getOperatorId();

        ManualDeductionBatchQueryResp manualDeductionBatchQueryResp = new ManualDeductionBatchQueryResp();
        ManualDeductionBatchQueryResp.StatisticInfo statisticInfo = new ManualDeductionBatchQueryResp.StatisticInfo();
        ManualDeductBatchExample exampleF = new ManualDeductBatchExample();
        ManualDeductBatchExample exampleU = new ManualDeductBatchExample();
        ManualDeductBatchExample exampleS = new ManualDeductBatchExample();

        if(StringUtils.isNotBlank(operatorId)){
            exampleF.createCriteria().andBatchNoEqualTo(bizSerial).andBizDateEqualTo(bizDate).andHandleStatusEqualTo(BatchDeductSubmitStatusEnum.F.name()).andOperatorIdEqualTo(operatorId);
            exampleU.createCriteria().andBatchNoEqualTo(bizSerial).andBizDateEqualTo(bizDate).andHandleStatusEqualTo(BatchDeductSubmitStatusEnum.U.name()).andOperatorIdEqualTo(operatorId);
            exampleS.createCriteria().andBatchNoEqualTo(bizSerial).andBizDateEqualTo(bizDate).andHandleStatusEqualTo(BatchDeductSubmitStatusEnum.S.name()).andOperatorIdEqualTo(operatorId);
            manualDeductionBatchQueryResp.setOperatorId(operatorId);
        }else {
            exampleF.createCriteria().andBatchNoEqualTo(bizSerial).andBizDateEqualTo(bizDate).andHandleStatusEqualTo(BatchDeductSubmitStatusEnum.F.name());
            exampleU.createCriteria().andBatchNoEqualTo(bizSerial).andBizDateEqualTo(bizDate).andHandleStatusEqualTo(BatchDeductSubmitStatusEnum.U.name());
            exampleS.createCriteria().andBatchNoEqualTo(bizSerial).andBizDateEqualTo(bizDate).andHandleStatusEqualTo(BatchDeductSubmitStatusEnum.S.name());
        }

        statisticInfo.setFailureNum(manualDeductBatchMapper.countByExample(exampleF));
        statisticInfo.setUnSubmitNum(manualDeductBatchMapper.countByExample(exampleU));
        statisticInfo.setSuccessNum(manualDeductBatchMapper.countByExample(exampleS));
        manualDeductionBatchQueryResp.setStatisticInfo(statisticInfo);

        manualDeductionBatchQueryResp.setBizSerial(manualDeductionBatchQueryReq.getBizSerial());
        manualDeductionBatchQueryResp.setBizDate(bizDate);
        return manualDeductionBatchQueryResp;
    }

    public ManualDeductionBatchQueryInfoResp manualDeductionBatchInfoQuery(ManualDeductionBatchQueryReq manualDeductionBatchQueryReq){
        String bizSerial = manualDeductionBatchQueryReq.getBizSerial();
        Date bizDate = manualDeductionBatchQueryReq.getBizDate();
        String operatorId = manualDeductionBatchQueryReq.getOperatorId();

        ManualDeductBatchExample manualDeductBatchExample = new ManualDeductBatchExample();
        if(StringUtils.isNotBlank(operatorId)){
            manualDeductBatchExample.createCriteria().andBatchNoEqualTo(bizSerial).andBizDateEqualTo(bizDate).andOperatorIdEqualTo(operatorId);
        }
        manualDeductBatchExample.createCriteria().andBatchNoEqualTo(bizSerial).andBizDateEqualTo(bizDate);

        int pageNum = manualDeductionBatchQueryReq.getPageNum() == null ? 0 :manualDeductionBatchQueryReq.getPageNum();
        int pageSize = manualDeductionBatchQueryReq.getPageSize() == null ? 10 :manualDeductionBatchQueryReq.getPageSize();
        PageMethod.startPage(pageNum, pageSize);
        List<ManualDeductBatch> manualDeductBatches = manualDeductBatchMapper.selectByExample(manualDeductBatchExample);
        PageInfo<ManualDeductBatch> pageInfo = PageInfo.of(manualDeductBatches);

        Checker.checkArgument(CollectionUtils.isNotEmpty(manualDeductBatches),"未查询到相关数据");
        ManualDeductionBatchQueryInfoResp resp = new ManualDeductionBatchQueryInfoResp();
        List<ManualDeductionBatchQueryInfoResp.ManualDeductionBatchQueryInfoBo> manualDeductionBatchQueryInfoBos = convertManualDeductionBatchQueryInfo(manualDeductBatches);
        resp.setTotalCount(pageInfo.getTotal());
        resp.setTotalPages(pageInfo.getPages());
        resp.setManualDeductionBatchQueryInfoBo(manualDeductionBatchQueryInfoBos);
        return resp;
    }

    private List<ManualDeductionBatchQueryInfoResp.ManualDeductionBatchQueryInfoBo> convertManualDeductionBatchQueryInfo(List<ManualDeductBatch> manualDeductBatches){
        Date bizDate = manualDeductBatches.get(0).getBizDate();
        String bizSerial = manualDeductBatches.get(0).getBatchNo();
        List<ManualDeductionBatchQueryInfoResp.ManualDeductionBatchQueryInfoBo> manualDeductionBatchQueryInfoBos = new ArrayList<>();

        List<String> operatorId = manualDeductBatches.stream().map(ManualDeductBatch::getOperatorId).distinct().collect(Collectors.toList());

        operatorId.forEach(id->{
            ManualDeductionBatchQueryInfoResp.ManualDeductionBatchQueryInfoBo manualDeductionBatchQueryInfoBo = new ManualDeductionBatchQueryInfoResp.ManualDeductionBatchQueryInfoBo();
            manualDeductionBatchQueryInfoBo.setBizDate(bizDate);
            manualDeductionBatchQueryInfoBo.setBizSerial(bizSerial);
            manualDeductionBatchQueryInfoBo.setOperatorId(id);
            List<ManualDeductBatch> manualDeductBatchByIdList = manualDeductBatches.stream().filter(manualDeductBatch -> id.equals(manualDeductBatch.getOperatorId())).collect(Collectors.toList());
            String oldList = JSON.toJSONString(manualDeductBatchByIdList);
            List<ManualDeductionBatchQueryInfoResp.OrderInfo> orderInfos = JSON.parseArray(oldList, ManualDeductionBatchQueryInfoResp.OrderInfo.class);
            manualDeductionBatchQueryInfoBo.setOrderInfo(orderInfos);
            manualDeductionBatchQueryInfoBos.add(manualDeductionBatchQueryInfoBo);
        });
        return manualDeductionBatchQueryInfoBos;
    }

}
