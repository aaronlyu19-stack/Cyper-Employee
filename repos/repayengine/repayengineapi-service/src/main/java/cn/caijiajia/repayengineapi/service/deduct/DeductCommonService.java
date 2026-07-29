package cn.caijiajia.repayengineapi.service.deduct;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.SplitProfitsType;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductBillExtend;
import cn.caijiajia.repayengineapi.bo.DeductQueryResult;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialRespBo;
import cn.caijiajia.repayengineapi.service.deduct.performer.DebitCardDeductPerformer;
import cn.caijiajia.repayengineapi.service.deduct.performer.OfflinePayDeductPerformer;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 扣款服务
 *
 * @author: wuqingwu
 * @create: 2025/05/27 17:19
 */
@Slf4j
@Service
public class DeductCommonService {

    @Autowired
    private DeductBillService deductBillService;
    @Autowired
    private GrayApiConfigs grayApiConfigs;
    @Autowired
    private OfflinePayDeductPerformer offlinePayDeductPerformer;
    @Autowired
    private DebitCardDeductPerformer debitCardDeductPerformer;


    /**
     * 执行扣款
     * @param deductBill 扣款单
     */
    public void doDeducting(DeductBill deductBill){
        IDeductPerformer deductPerformer = fetchDeductPerformer(deductBill);
        try {
            deductPerformer.doRepay(deductBill);
        } catch (Exception e) {
            log.error("调用扣款出现异常:{}",e.getMessage());
        }

        deductBill.setDeductStatus(DeductStatus.DEDUCTING);
        deductBillService.updateAmountAndStatus(deductBill.getDeductBillNo(),0
                , DeductStatus.DEDUCTING);
    }




    /**
     * 查询扣款结果
     * @param deductBill 扣款单
     */
    public void doQueryDeductResult(DeductBill deductBill){
        DeductQueryResult result = null;
        IDeductPerformer deductPerformer = fetchDeductPerformer(deductBill);
        try {
            result = deductPerformer.doQuery(deductBill);
        } catch (Exception e) {
            log.error("查询扣款结果出现异常:{}",e.getMessage());
        }
        if(result != null){
            dealDeductResult(deductBill, result);
        }
    }

    private void dealDeductResult(DeductBill deductBill, DeductQueryResult result) {
        if(DeductQueryResult.DeductResult.FAILED != result.getDeductResult() && DeductQueryResult.DeductResult.SUCCESS != result.getDeductResult()){
            return;
        }
        if(DeductQueryResult.DeductResult.FAILED == result.getDeductResult()){
            deductBill.setDeductStatus(DeductStatus.DEDUCT_FAILED);
            deductBillService.updateAmountAndStatusAndExtInfo(deductBill.getDeductBillNo(),0
                    , DeductStatus.DEDUCT_FAILED,deductBill.fetchExtInfo());
            return;
        }

        if(DeductQueryResult.DeductResult.SUCCESS == result.getDeductResult()){
            deductBill.setDeductStatus(DeductStatus.DEDUCT_SUCCESS);
            deductBillService.updateAmountAndStatusAndExtInfo(deductBill.getDeductBillNo(),deductBill.getDeductAmount()
                    , DeductStatus.DEDUCT_SUCCESS,deductBill.fetchExtInfo());
        }

    }




    private IDeductPerformer fetchDeductPerformer(DeductBill deductBill) {
        if (PayType.AO_OFFLINE_PAY == deductBill.getPayType()) {
            return offlinePayDeductPerformer;
        }
        if (PayType.DEBIT_CARD == deductBill.getPayType()) {
            if (DeductWay.XD_DEDUCT == deductBill.fetchExtInfo().getDeductWayEnum()) {
                return debitCardDeductPerformer;
            }
            if (DeductWay.THIRD_PAY_DEDUCT == deductBill.fetchExtInfo().getDeductWayEnum()) {
                return offlinePayDeductPerformer;
            }
            if (DeductWay.OFFLINE_PAY == deductBill.fetchExtInfo().getDeductWayEnum()) {
                // 线下还款使用离线支付执行器
                return offlinePayDeductPerformer;
            }
        }
        throw REExceptionUtil.newServerExceptionWithDevMsg(ErrorCode.REPAY_PERFORMER_NOT_FOUND, deductBill.getDeductBillNo());
    }

    /**
     * 分账金额计算，更新到数据库deductbill表的扩展域
     * @param deductBill 扣款单
     * @param repayTrialRespBoList 还款试算结果
     */
    public void splitAmount(DeductBill deductBill, List<RepayTrialRespBo> repayTrialRespBoList) {
        DeductBillExtend extInfo = deductBill.fetchExtInfo();
        int ownAmount = repayTrialRespBoList.stream().mapToInt(RepayTrialRespBo::getRepayAmount).sum();
        if(ownAmount > deductBill.getDeductAmount()){
            throw REExceptionUtil.newServerExceptionWithDevMsg(ErrorCode.MULTI_SHARE_ERROR,ErrorCode.MULTI_SHARE_ERROR.getMsg());
        }
        extInfo.setShareAmount(deductBill.getDeductAmount() - ownAmount);
        extInfo.setSplitProfitsType(SplitProfitsType.THIRD_PARTY);

        //联合贷订单四方分账
        if(repayTrialRespBoList.stream().anyMatch(item -> CommonConst.FLAG_Y.equals(item.getJointLoan()))){
            //刷选出联合贷资方的订单金额
            int joinBankAmount = repayTrialRespBoList.stream().map(RepayTrialRespBo::getSubOrderResultList)
                    .flatMap(Collection::stream)
                    .filter(item -> !grayApiConfigs.getXdRepayengineOwnSubAssetIdList().contains(item.getSubAssetId()))
                    .mapToInt(RepayTrialRespBo.SubOrderResult::getRepayAmount)
                    .sum();
            extInfo.setShareBankAmount(joinBankAmount);
            extInfo.setSplitProfitsType(SplitProfitsType.FOUR_PARTY);
        }
        deductBillService.updateByDeductBillNo(DeductBill.builder().deductBillNo(deductBill.getDeductBillNo())
                .deductBillExtend(deductBill.fetchExtInfo()).build());
    }
}
