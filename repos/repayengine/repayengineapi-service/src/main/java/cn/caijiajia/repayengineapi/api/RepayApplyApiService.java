package cn.caijiajia.repayengineapi.api;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.api.req.DeductBillReq;
import cn.caijiajia.repayengine.common.api.req.RepaySubmitReq;
import cn.caijiajia.repayengine.common.api.req.SynRepaySubmitReq;
import cn.caijiajia.repayengine.common.api.resp.RepayResultResp;
import cn.caijiajia.repayengine.common.api.resp.RepaySubmitResp;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.DeductInfoBo;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepayApplyPayItem;
import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import cn.caijiajia.repayengineapi.integration.bo.RepayOrderBo;
import cn.caijiajia.repayengineapi.service.repay.RepayCheckService;
import cn.caijiajia.repayengineapi.bo.*;
import cn.caijiajia.repayengineapi.service.repay.RepayDealService;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import cn.caijiajia.repayengineapi.utils.RepayMapping;
import cn.caijiajia.repayengineapi.utils.RepayValidator;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 还款申请
 * @description: 还款申请
 * @author: wuqingwu
 * @create: 2024/09/06 10:39
 */
@Slf4j
@Service
public class RepayApplyApiService {

    @Autowired
    private RepayApplyService repayApplyService;
    @Autowired
    private RepayDealService repayDealService;
    @Autowired
    private DeductBillService deductBillService;
    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;

    @Autowired
    private RepayCheckService repayCheckService;

    @Autowired
    private GrayApiConfigs grayApiConfigs;
    @Autowired
    private LoanCoreClientService loanCoreClientService;

    @Autowired
    private RepayValidator repayValidator;
    /**
     * 还款申请提交
     * @param req 请求对象
     * @return 提交结果
     */
    public RepaySubmitResp repayApplySubmit(RepaySubmitReq req) {
        // 还款申请是否重复提交
        RepayApply repayApply = repayApplyService.getByBizSerial(req.getBizSerial(), false);
        if (repayApply != null) {
            return RepaySubmitResp.builder()
                    .repayStatus(RepayStatus.INIT_ABORT.name())
                    .bizSerial(req.getBizSerial())
                    .desc(ErrorCode.REPAY_APPLY_REDUNDANCY.getMsg())
                    .code(String.valueOf(ErrorCode.REPAY_APPLY_REDUNDANCY.getCode()))
                    .build();
        }
        RepayApply repayApplyBo = RepayApply.builder()
                .uid(req.getUid())
                .bizSerial(req.getBizSerial())
                .repayApplyNo(req.getBizSerial())
                .repayAmount(req.getRepayAmount())
                .stagePlanItemList(convertToRepayApplyReq(req.getStagePlanItemList()))
                .repayType(RepayCategory.STAGE)
                .repayWay(calRepayWay(req.getPayItemList()))
                .repayStatus(RepayStatus.INIT)
                .requestSource(req.getRequestSource())
                .payItemList(buildPayTool(req))
                .repayDate(refreshRepayDate(req))
                .extInfoMap(req.getExtInfoMap())
                .build();

        RepayFlowContext repayContext = RepayFlowContext.builder()
                .bizSerial(repayApplyBo.getBizSerial())
                .deductInfoBo(buildDeductInfo(req.getDeductInfo()))
                // 【小贷无担保迁移改造】新增：将请求中的扣款单列表转换为内部扣款单对象
                .deductBillList(convertDeductBill(req.getDeductBills()))
                .repayApply(repayApplyBo)
                .build();

        try {
            //新流程
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    // 【小贷无担保迁移改造】根据订单资金包类型选择不同的bizflow流程
                    .bizKey(getBizFlowKey(repayApplyBo))
                    .bizSerial(req.getBizSerial())
                    .facts(new HashMap<>())
                    .build();

            BizflowResp bizflowResp = planBizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return repayContext;
            }).getBizflowResp();

            // 提交还款申请提交状态进行进一步处理
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                // 如果流程异常终端，需要将还款申请置换为"废弃状态"
                log.warn("还款申请提交出错「RepayApplyBizFlow 1.0.0」:" + bizflowResp.getMessage());
                return RepaySubmitResp.builder()
                        .repayStatus(RepayStatus.INIT_ABORT.name())
                        .bizSerial(req.getBizSerial())
                        .desc(repayContext.getMessage())
                        .code(repayContext.getErrorCode())
                        .build();
            }
        } catch (CjjClientException | CjjServerException ce) {
            log.warn("提交还款申请发生错误={},详细信息={}", ce.getMessage(), ToStringBuilder.reflectionToString(req));
            return RepaySubmitResp.builder()
                    .repayStatus(RepayStatus.INIT_ABORT.name())
                    .bizSerial(req.getBizSerial())
                    .desc(ce.getMessage())
                    .code(repayContext.getErrorCode())
                    .build();
        }
        return RepaySubmitResp.builder()
                .repayStatus(RepayStatus.PROCESSING.name())
                .desc(RepayStatus.PROCESSING.getCaption())
                .bizSerial(req.getBizSerial())
                .build();
    }

    /**
     * 【小贷无担保迁移改造】根据订单资金包类型获取bizflow流程key
     * 判断逻辑：
     * 1. 查询所有还款订单的资金包ID(assetId)
     * 2. 检查这些assetId是否在无担保资金包配置列表中
     * 3. 如果全部在配置中：走无担保流程(同步数禾扣款信息)
     * 4. 如果全部不在配置中：走有担保流程(正常还款扣款)
     * 5. 如果部分在配置中：抛出异常，不支持无担保和有担保混合还款
     *
     * @param repayApplyBo 还款申请对象
     * @return bizflow流程key
     */
    private String getBizFlowKey(RepayApply repayApplyBo) {
        List<RepayOrderBo> repayOrderBoList = loanCoreClientService.getStageOrderAndCheck(repayApplyBo);
        List<String> assetIdList = repayOrderBoList.stream().map(RepayOrderBo::getAssetId).distinct().collect(Collectors.toList());
        //无担保资金包配置
        List<String> configAssetIds = grayApiConfigs.getXdUnsecuredAssetList();

        // 判断assetIdList中的元素必须全部在configAssetIds内或全部不在configAssetIds内
        long countInConfig = assetIdList.stream().filter(configAssetIds::contains).count();
        if (countInConfig > 0 && countInConfig < assetIdList.size()) {
            //小贷无担保和有担保不支持一起提交
            throw REExceptionUtil.newServerException(ErrorCode.BATCH_REPAY_LIMITED_BY_ASSET_DURING_GRAY);
        }
        //小贷无担保场景：所有订单的assetId都在无担保配置中
        if(countInConfig > 0){
            return BizFlowConst.REPAY_BIZFLOW_SYN_DEDUCT_V1_APPLY;
        }
        //有担保场景：所有订单的assetId都不在无担保配置中
        return BizFlowConst.REPAY_SUBMIT_BIZFLOW_KEY_V1_APPLY;
    }

    /**
     * 【小贷无担保迁移改造】将请求中的扣款单列表转换为内部扣款单对象
     * 用于无担保场景，将数禾侧已完成的扣款信息转换为系统内部的扣款单对象
     *
     * @param deductBills 请求中的扣款单列表
     * @return 内部扣款单对象列表
     */
    private List<DeductBill> convertDeductBill(List<DeductBillReq> deductBills) {
        if(CollectionUtils.isEmpty(deductBills)) {
            return Collections.emptyList();
        }
        // 校验每个扣款单请求的合法性
        deductBills.forEach(repayValidator::validate);
        List<DeductBill> deductBillList = Lists.newArrayList();
        deductBills.forEach(item -> {
            // 使用MapStruct进行基本字段映射
            DeductBill deductBill = RepayMapping.INSTANCE.convertDeductBill(item);
            // 补充扩展信息字段
            DeductBillExtend billExtend = deductBill.fetchExtInfo();
            billExtend.setDeductChannel(item.getDeductChannel());
            billExtend.setDeductMerchantNo(item.getDeductMerchantNo());
            billExtend.setDeductSuccessTime(item.getDeductSuccessTime());
            billExtend.setDeductWayEnum(item.getDeductWayEnum());
            deductBillList.add(deductBill);
        });
        return deductBillList;
    }


    /**
     * 刷新还款时间
     * 【小贷无担保迁移改造】增加deductInfo空判断
     *
     * @param req 还款请求
     * @return 还款时间
     */
    private Date refreshRepayDate(RepaySubmitReq req) {
        if(req.getRepayDate() == null){
            return new Date();
        }
        // 小贷扣款场景，使用当前时间作为还款时间
        if(req.getDeductInfo() != null && DeductWay.XD_DEDUCT.equals(req.getDeductInfo().getDeductWayEnum())){
            return new Date();
        }
        return req.getRepayDate();
    }

    /**
     * 构建扣款信息
     * 【小贷无担保迁移改造】增加空判断，无担保场景deductInfo可为空
     *
     * @param deductInfo 原因扣款明细
     * @return 扣款信息
     */
    private DeductInfoBo buildDeductInfo(RepaySubmitReq.DeductInfo deductInfo) {
        if(deductInfo == null){
            return null;
        }
        return JSON.parseObject(JSON.toJSONString(deductInfo), DeductInfoBo.class);
    }


    /**
     * 还款申请结果查询
     * @param bizSerial 请求流水号
     * @return 申请结果
     */
    public RepayResultResp applyResult(String bizSerial) {
        // 还款申请是否重复提交
        RepayApply repayApply = repayApplyService.getByBizSerial(bizSerial, false);
        if(repayApply == null){
            return RepayResultResp.builder().code(ErrorCode.ERROR.getCode()).message(String.format(ErrorCode.ERROR.getMsg(), "流水号不存在")).build();
        }
        List<DeductBill> deductBills = deductBillService.getByRepayApplyNo(repayApply.getRepayApplyNo());
        List<RepayResultResp.DeductBillVo> deductBillList = RepayMapping.INSTANCE.convertDeductBills(deductBills);
        return RepayResultResp.builder()
                .uid(repayApply.getUid())
                .bizSerial(repayApply.getBizSerial())
                .repayApplyNo(repayApply.getRepayApplyNo())
                .repayAmount(repayApply.getRepayAmount())
                .successAmount(repayApply.getRepaySuccessAmount())
                .failureAmount(repayApply.getRepayFailureAmount())
                .repayStatus(repayApply.getRepayStatus().name())
                .createAt(repayApply.getCreatedAt())
                .updateAt(repayApply.getUpdatedAt())
                .deductBillList(deductBillList)
                .build();
    }


    /**
     * 还款分期对象装换
     * @param stagePlanItemList 提交分期
     * @return 分期对象
     */
    private  List<RepayApplyStagePlanItem> convertToRepayApplyReq(List<RepaySubmitReq.StagePlanItem> stagePlanItemList) {
        List<RepayApplyStagePlanItem> stageRepayApplyList = Lists.newArrayList();
        stagePlanItemList.forEach(stagePlanItem -> {
            RepayApplyStagePlanItem stageRepayApply = RepayApplyStagePlanItem.builder()
                    .stageOrderNo(stagePlanItem.getStageOrderNo())
                    .stagePlanNo(stagePlanItem.getStagePlanNo())
                    .stageNo(stagePlanItem.getStageNo())
                    .amount(stagePlanItem.getAmount())
                    .build();
            stageRepayApplyList.add(stageRepayApply);
        });
        return stageRepayApplyList;
    }

    /**
     * 构建支付方式对象
     * @param input 还款请求
     * @return 支付方式
     */
    private List<RepayApplyPayItem> buildPayTool(RepaySubmitReq input) {
        List<RepayApplyPayItem> payToolList = new ArrayList<>();
        input.getPayItemList().forEach(payItem -> {
            payToolList.add(JSON.parseObject(JSON.toJSONString(payItem), RepayApplyPayItem.class));
        });
        return payToolList;
    }

    /**
     * 获取还款方式，只入账场景，根据支付方式区分。
     * 银行卡支付则赋值为主动还款。其他为线下还款。
     * @param payItemList 支付工具
     * @return 还款方式
     */
    private RepayWay calRepayWay(List<RepaySubmitReq.PayItem> payItemList) {
        if(payItemList.stream().anyMatch(item-> PayType.DEBIT_CARD == item.getPayType())){
            return RepayWay.MANUAL_REPAY;
        }
        return RepayWay.AO_OFFLINE;
    }


    /**
     * 同步还款提交
     * @param req 请求
     * @return 响应
     */
    public RepaySubmitResp synApplySubmit(SynRepaySubmitReq req) {

        // 还款申请是否重复提交
        RepayApply repayApply = repayApplyService.getByBizSerial(req.getBizSerial(), false);
        //存在且状态不为INIT时直接返回
        if (repayApply != null && !RepayStatus.INIT.equals(repayApply.getRepayStatus())) {
            return RepaySubmitResp.builder().bizSerial(req.getBizSerial()).repayStatus(repayApply.getRepayStatus().name()).desc(repayApply.getStatusDesc()).build();
        }

        //入参金额校验
        repayCheckService.synRepayAmountCheck(req);

        //不存在时初始化数据库
        if(repayApply == null){
            //初始化数据库INIT状态
            repayDealService.synRepayInit(req);
        }

        //恢复额度
        if(BooleanUtils.isTrue(req.getRecoverLimit())){
            repayDealService.recoverLimit(req.getBizSerial());
        }

        //再次查询状态，处理响应
        RepayApply applyResult = repayApplyService.getByBizSerial(req.getBizSerial(), false);
        return RepaySubmitResp.builder().repayStatus(applyResult.getRepayStatus().name()).bizSerial(req.getBizSerial()).desc(applyResult.getStatusDesc()).build();
    }
}
