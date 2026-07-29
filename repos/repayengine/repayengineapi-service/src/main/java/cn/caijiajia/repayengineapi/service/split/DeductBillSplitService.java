package cn.caijiajia.repayengineapi.service.split;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengineapi.bo.*;
import cn.caijiajia.repayengineapi.integration.bo.RepayOrderBo;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 扣款单拆分服务
 * 负责根据不同场景（有担保/无担保）创建扣款单，并设置相关扩展信息
 *
 * @author wuqingwu
 * @date 2024-09-06
 */
@Component
public class DeductBillSplitService {

    /**
     * 小贷实体类型代码 - 用于标识小贷侧资金主体
     * 在无担保场景下，资金由小贷（XiaoDai）提供
     */
    private static final String ENTITY_TYPE_XIAODAI = "XD";
    /**
     * 创建扣款单
     * @param repayApply 还款申请
     * @param deductInfoBo 扣款信息
     * @param repaymentBillList 还款单信息
     * @param repayOrderBoList 订单信息
     * @return 扣款单列表
     */
    public List<DeductBill> createDeductBill(RepayApply repayApply, DeductInfoBo deductInfoBo, List<RepaymentBill> repaymentBillList,List<RepayOrderBo> repayOrderBoList) {
        List<DeductBill> deductBillList = Lists.newArrayList();
        RepayOrderBo repayOrderBo = repayOrderBoList.get(0);
        repaymentBillList.forEach( repaymentBill -> {
            DeductBillExtend deductBillExtend = repaymentBill.fetchExtInfo();
            deductBillExtend.setAssetId(repaymentBill.getAssetId());
            deductBillExtend.setRequestSource(repayApply.getRequestSource());
            deductBillExtend.setRepayWay(repayApply.getRepayWay());
            deductBillExtend.setShareAmount(deductInfoBo.getDeductShareAmount());
            deductBillExtend.setDeductShareSubject(deductInfoBo.getDeductShareSubject());
            deductBillExtend.setDeductChannel(getDeuctChannel(deductInfoBo,repayOrderBoList));
            deductBillExtend.setDeductMerchantNo(deductInfoBo.getDeductMerchantNo());
            deductBillExtend.setDeductWayEnum(deductInfoBo.getDeductWayEnum());
            deductBillExtend.setDeductSuccessTime(ObjectUtils.defaultIfNull(deductInfoBo.getDeductSuccessTime(),new Date()));

            deductBillExtend.setBizCode(deductInfoBo.getBizCode());
            deductBillExtend.setPayContractInfos(deductInfoBo.getPayContractInfos());
            deductBillExtend.setSplitProfitsType(CommonConst.FLAG_Y.equals(repayOrderBo.getJointLoan()) ? SplitProfitsType.FOUR_PARTY : SplitProfitsType.THIRD_PARTY);
            deductBillExtend.setCollaborativeEntity(repayOrderBo.getCollaborativeEntity());
            RepayApplyPayItem payItem = repayApply.getPayItemList().get(0);
            DeductBill deductBill = DeductBill.builder()
                    .uid(repaymentBill.getUid())
                    .deductBillNo(DeductWay.THIRD_PAY_DEDUCT == deductInfoBo.getDeductWayEnum() ? deductInfoBo.getDeductBizSerialNo() : IDUtils.genUUID())
                    .repayApplyNo(repaymentBill.getRepayApplyNo())
                    .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                    .deductStatus(DeductStatus.INIT)
                    .deductBillType(DeductBillType.NORMAL)
                    .assetBank(repaymentBill.getAssetBank())
                    .payChannel(PayType.isCard(payItem.getPayType()) ? PayChannel.DOCKING : PayChannel.PAYMENT)
                    .realDeductAmount(0)
                    .deductAmount(repaymentBill.getRepayAmount())
                    .payType(payItem.getPayType())
                    .payInstrumentNo(payItem.getPayInstrumentNo())
                    .deductSeqNo(1)
                    .deductBillExtend(deductBillExtend)
                    .build();
            deductBill.setIncomeSerialNo(deductBill.getDeductBillNo());

            deductBillList.add(deductBill);

        });
        return deductBillList;
    }

    private String getDeuctChannel(DeductInfoBo deductInfoBo, List<RepayOrderBo> repayOrderBoList) {
        switch (deductInfoBo.getDeductWayEnum()){
            case THIRD_PAY_DEDUCT:
                return deductInfoBo.getDeductChannel();
            case PARTNER_DEDUCT:
                return getGuatCompany(repayOrderBoList);
            case OFFLINE_PAY:
                // 线下还款跟三方支付扣款一样，返回扣款渠道
                return deductInfoBo.getDeductChannel();
            default:
                return null;
        }
    }

    /**
     * 获取担保公司
     * @param repayOrderBoList 订单明细
     * @return 担保公司
     */
    private String getGuatCompany(List<RepayOrderBo> repayOrderBoList) {
        List<String> guatCompanyList = repayOrderBoList.stream().map(RepayOrderBo::getGuaranteeCompany).distinct()
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(guatCompanyList)){
            throw REExceptionUtil.newServerException(ErrorCode.ERROR,"担保公司为空");
        }
        if(guatCompanyList.size() > 1){
            throw REExceptionUtil.newServerException(ErrorCode.ERROR,"担保公司错误:" + JSON.toJSONString(guatCompanyList));
        }
        return guatCompanyList.get(0);
    }

    /**
     * 【小贷无担保迁移改造】为无担保场景创建扣款单
     * 根据请求中的扣款单信息和还款单信息，生成完整的内部扣款单对象
     *
     * 处理逻辑：
     * 1. 校验还款单数量（无担保场景目前只支持单个还款单）
     * 2. 遍历原始扣款单列表，为每���扣款单���成完整的内部对象
     * 3. 扩展信息继承还款单的扩展信息，并补充扣款相关信息
     * 4. 设置扣款状态为DEDUCT_SUCCESS（数禾侧已完成扣款）
     *
     * 字段来源说明：
     * - 从请求扣款单(orgDeductBill)复制: deductBillNo, payChannel, deductAmount, payType, payInstrumentNo, deductSeqNo
     * - 从还款申请(repayApply)获取: uid
     * - 从还款单(repaymentBill)获取: repayApplyNo, repaymentBillNo, assetBank
     * - 固定值: realDeductAmount=0, deductStatus=DEDUCT_SUCCESS, deductBillType=NORMAL
     *
     * @param repayApply 还款申请
     * @param orgDeductBillList 原始扣款单列表（从请求中转换而来）
     * @param repaymentBillList 还款单列表
     * @return 完整的扣款单列表
     */
    public List<DeductBill> createDeductBill(RepayApply repayApply, List<DeductBill> orgDeductBillList, List<RepaymentBill> repaymentBillList) {
        // 校验还款单数量，无担保场景目前只支持单个还款单
        if(CollectionUtils.isEmpty(repaymentBillList) || repaymentBillList.size() > 1){
            throw REExceptionUtil.newServerException(ErrorCode.ERROR,"还款单信息错误,请排查!");
        }
        RepaymentBill repaymentBill = repaymentBillList.get(0);
        List<DeductBill> deductBillList = Lists.newArrayList();
        // 遍历原始扣款单，为每个扣款单生成完整的内部对象
        orgDeductBillList.forEach(orgDeductBill -> {
            // 构建扩展信息：继承还款单的扩展信息，并补充扣款相关字段
            DeductBillExtend deductBillExtend = DeductBillExtend.deepClone(repaymentBill.fetchExtInfo());
            deductBillExtend.setAssetId(repaymentBill.getAssetId());
            deductBillExtend.setRequestSource(repayApply.getRequestSource());
            deductBillExtend.setRepayWay(repayApply.getRepayWay());
            deductBillExtend.setDeductChannel(PayType.isAoOfflinePay(orgDeductBill.getPayType()) ? ENTITY_TYPE_XIAODAI : orgDeductBill.fetchExtInfo().getDeductChannel());
            deductBillExtend.setDeductMerchantNo(orgDeductBill.fetchExtInfo().getDeductMerchantNo());
            deductBillExtend.setDeductWayEnum(orgDeductBill.fetchExtInfo().getDeductWayEnum());
            deductBillExtend.setDeductSuccessTime(ObjectUtils.defaultIfNull(orgDeductBill.fetchExtInfo().getDeductSuccessTime(),new Date()));


            DeductBill deductBill = DeductBill.builder()
        //****============================以下部分由请求扣款单赋值======================================*/
                    .deductBillNo(orgDeductBill.getDeductBillNo())              // 扣款流水号
                    .payChannel(orgDeductBill.getPayChannel())                  // 支付渠道
                    .deductAmount(orgDeductBill.getDeductAmount())              // 扣款金额
                    .realDeductAmount(orgDeductBill.getDeductAmount())          // 实际扣款金额
                    .payType(orgDeductBill.getPayType())                        // 支付方式
                    .payInstrumentNo(orgDeductBill.getPayInstrumentNo())        // 支付工具号
                    .deductSeqNo(orgDeductBill.getDeductSeqNo())                // 扣款顺序号
        //****============================以上部分由请求扣款单赋值======================================*/

                    // 从还款申请和还款单关联信息
                    .uid(repayApply.getUid())
                    .repayApplyNo(repaymentBill.getRepayApplyNo())
                    .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                    .deductStatus(DeductStatus.DEDUCT_SUCCESS)                  // 数禾侧已完成扣款，状态为成功
                    .deductBillType(DeductBillType.NORMAL)                      // 普通扣款单
                    .assetBank(repaymentBill.getAssetBank())
                    .deductBillExtend(deductBillExtend)
                    .build();
            // 设置入账流水号为扣款流水号
            deductBill.setIncomeSerialNo(deductBill.getDeductBillNo());

            deductBillList.add(deductBill);
        });
        return deductBillList;
    }
}
