package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.repay.PendingRepayOrderInfo;
import cn.caijiajia.hbloandeal.bo.repay.StagePlanBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.RepayFrontFeignClient;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.enjoypay.bill.EnjoyPayBillRepayService;
import cn.caijiajia.hbloandeal.service.repay.builder.PendingRepayOrderService;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayfront.common.req.RepaymentCheckReq;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.REPAY_BY_ORDER_CHECK_ERROR_CODE;
import static cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.REPAY_CHECK_ERROR_CODE;

/**
 * @author shehong
 * @date 2019/7/15
 */
@Slf4j
@Service
public class CommonCheckService {

    @Autowired
    private RepayFrontFeignClient repayFrontDelegator;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private PendingRepayOrderService pendingRepayOrderService;

    @Autowired
    private RepayAmountDetailService repayAmountDetailService;

    @Autowired
    private Configs configs;

    @Autowired
    private EnjoyPayBillRepayService enjoyPayBillRepayService;

    @Autowired
    private RepayDictService repayDictService;

    public void checkRepay(String uid, List<String> repaymentList, String repaymentType, String scene) {

        PendingRepayOrderInfo pendingRepayOrderInfo = pendingRepayOrderService.build(uid, repaymentList, repaymentType, scene);

        checkRepay(pendingRepayOrderInfo);

    }

    /**
     * 1。构建还款参数
     * 2。调用repayFront 获取还款校验
     *
     * @param pendingRepayOrderInfo
     */

    public void checkRepay(PendingRepayOrderInfo pendingRepayOrderInfo) {

        RepaymentCheckReq repaymentCheckReq = buildRepaymentCheckReq(pendingRepayOrderInfo);
        //同程校验
        if (MapUtils.isNotEmpty(pendingRepayOrderInfo.getBankMap())
                && CollectionUtils.isNotEmpty(configs.getRepayByOrderBankList())
                && pendingRepayOrderInfo.getBankMap().entrySet().stream().anyMatch(orderInfo -> configs.getRepayByOrderBankList().contains(orderInfo.getValue()))
                && pendingRepayOrderInfo.getBankMap().size() > 1) {
            throw new CjjClientException(REPAY_BY_ORDER_CHECK_ERROR_CODE, repayDictService.getRepayCheckDictItem(REPAY_BY_ORDER_CHECK_ERROR_CODE));
        }
        RepaymentCheckResp checkResp = repayFrontDelegator.repayCheck(repaymentCheckReq);
        if (BooleanUtils.isNotFalse(checkResp.isResult())) {
            return;
        }
        int errorCode = REPAY_CHECK_ERROR_CODE;
        String errorMsg = repayDictService.getRepayCheckDictItemByCode(HbloandealConstants.REPAY_DEFAULT_DICT_CODE);
        if (checkResp.getCode() != 0 && StringUtils.isNotEmpty(checkResp.getMsg())) {
            errorCode = checkResp.getCode();
            errorMsg = checkResp.getMsg();
            throw new CjjClientException(errorCode, errorMsg);
        }
        if (CollectionUtils.isNotEmpty(checkResp.getRefusedRepayPlanVos())) {
            if (checkResp.getRefusedRepayPlanVos().get(0).getCode() != 0) {
                errorCode = checkResp.getRefusedRepayPlanVos().get(0).getCode();
            }
            if (StringUtils.isNotEmpty(checkResp.getRefusedRepayPlanVos().get(0).getMsg())) {
                errorMsg = checkResp.getRefusedRepayPlanVos().get(0).getMsg();
            }

        }
        throw new CjjClientException(errorCode, errorMsg);
    }

    /**
     * 还款校验参数构建
     * assertId, reoayAnyTag
     * 其中大地保险去请求re提交试算，（分期号，期数，分期总待还金额）
     *
     * @param pendingRepayOrderInfo
     * @return
     */
    private RepaymentCheckReq buildRepaymentCheckReq(PendingRepayOrderInfo pendingRepayOrderInfo) {
        String uid = pendingRepayOrderInfo.getUid();
        Map<String, List<StagePlanBo>> stagePlanMap = pendingRepayOrderInfo.getStagePlanMap();
        Map<String, String> bankMap = pendingRepayOrderInfo.getBankMap();
        if (MapUtils.isEmpty(stagePlanMap) || MapUtils.isEmpty(bankMap)) {
            throw new CjjClientException(ErrorResponseConstants.STAGE_ORDER_ID_LIST_NOT_NULL_CODE, ErrorResponseConstants.STAGE_ORDER_ID_LIST_NOT_NULL_MSG);
        }
        RepaymentCheckReq repaymentCheckReq = new RepaymentCheckReq();
        List<RepayOrderVo> repayOrderVoList = Lists.newArrayList();
        List<String> specialBanks = configs.getSpecialBanksForLandInsure();
        for (String orderNo : stagePlanMap.keySet()) {
            String bank = bankMap.get(orderNo);
            RepayOrderVo repayOrderVo = new RepayOrderVo();
            repayOrderVo.setUid(uid);
            repayOrderVo.setOrderNo(orderNo);
            repayOrderVo.setBank(bank);
            String assetId = transLogService.getAssetIdByOrderNo(orderNo);
            repayOrderVo.setAssetId(StringUtils.isNotEmpty(assetId) ? assetId : bank);
            boolean hasRepayAnyTag = BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(orderNo));
            if (hasRepayAnyTag) {
                repayOrderVo.setProductType(ProductEnum.ANY_REPAY.name());
            }
            List<StagePlanBo> stagePlanBoList = stagePlanMap.get(orderNo);
            List<StagePlanVo> stagePlanVos = stagePlanBoList.stream().map(stagePlanBo -> StagePlanVo.builder().planNo(stagePlanBo.getStagePlanNo()).stageNo(stagePlanBo.getStageNo()).build()).collect(Collectors.toList());
            //大地保险特殊逻辑
            if (specialBanks.contains(bank)) {
                //构建试算参数
                List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = stagePlanBoList.stream().map(stagePlanBo -> RepayTrialReq.StageRepayTrial.builder()
                        .stageOrderNo(orderNo).stagePlanNo(stagePlanBo.getStagePlanNo()).stageNo(stagePlanBo.getStageNo()).build()).collect(Collectors.toList());
                int repayAmount = stagePlanBoList.stream().mapToInt(StagePlanBo::getLeftAmount).sum();
                //调用试算接口
                RepayTrialResp repayTrialResp = repayAmountDetailService.getRepayTrialResp(uid, stageRepayTrialList, repayAmount);
                //获取试算后的应还分期明细
                List<RepayTrialResp.StageRepayTrial> planRepayTrialList = repayTrialResp.getPlanRepayTrialList();
                stagePlanVos = planRepayTrialList.stream().map(stageRepayTrial -> StagePlanVo.builder()
                        .planNo(stageRepayTrial.getStagePlanNo())
                        .stageNo(stageRepayTrial.getStageNo())
                        .leftAmount(stageRepayTrial.getTotalAmount())
                        .repayAmount(stageRepayTrial.getTotalAmount())
                        .build()).collect(Collectors.toList());
            }
            repayOrderVo.setStagePlanVos(stagePlanVos);
            repayOrderVoList.add(repayOrderVo);
        }
        repaymentCheckReq.setRepayOrderVoList(repayOrderVoList);
        repaymentCheckReq.setUid(uid);
        repaymentCheckReq.setBizSerial(UUID.randomUUID().toString());
        return repaymentCheckReq;
    }

    /**
     * 还享花还款校验
     *
     * @param billCycleList
     */
    public void enjoyPayRepayCheck(String uid, List<String> billCycleList) {
        //校验账期版本
        boolean checkField = AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY_BILL_CYCLE_CHECK, configs);
        if (!checkField) {
            throw new CjjClientException(cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.ENJOY_PAY_BILL_CYCLE_CHECK_FAILED_CODE,
                    cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.ENJOY_PAY_BILL_CYCLE_CHECK_FAILED_MSG);
        }

        //校验是否多期
        if (CollectionUtils.isNotEmpty(billCycleList) && billCycleList.size() > 1) {
            throw new cn.caijiajia.framework.exceptions.CjjClientException(ErrorResponseConstants.ENJOY_PAY_TRADE_STAGE_REPAY_ERROR, ErrorResponseConstants.ENJOY_PAY_TRADE_STAGE_REPAY_ERROR_MSG);
        }

        //校验是否有处理中
        enjoyPayBillRepayService.repaymentIntercept(uid);
    }
}
