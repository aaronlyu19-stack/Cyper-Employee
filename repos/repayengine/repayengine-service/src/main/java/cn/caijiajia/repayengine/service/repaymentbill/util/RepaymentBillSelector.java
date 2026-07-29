package cn.caijiajia.repayengine.service.repaymentbill.util;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.service.deduct.dto.RepaymentBillSeqStorage;
import cn.caijiajia.repayengine.service.repaymentbill.dto.RepaymentBillSeqBo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 还款单选择工具类
 * @author: wuqingwu
 * @create: 2024/04/08 17:54
 */
public class RepaymentBillSelector {

    private RepaymentBillSelector(){

    }

    public static RepaymentBillSeqBo calcRepaymentBillSeqBo(List<RepaymentBillHandleForDcp> repaymentBillHandleForDcpList, List<DeductBill> deductBillList) {
        if(CollectionUtils.isNotEmpty(deductBillList)){
            //如果存在兜底扣款单，需要踢出原扣款单。取出原扣款单号
            List<String> originDeductBillNoList = deductBillList.stream().filter(deductBill -> BooleanUtils.isTrue(deductBill.fetchExtInfo().getPaymentDeductFlag()))
                    .map(DeductBill::getExtInfo).filter(item -> StringUtils.isNotBlank(item.getOriginDeductBillNo()))
                    .map(DeductBillExtInfo::getOriginDeductBillNo).distinct()
                    .collect(Collectors.toList());

            if(CollectionUtils.isNotEmpty(originDeductBillNoList)){
                //从列表中踢出原扣款单
                deductBillList.removeIf(item -> originDeductBillNoList.contains(item.getDeductBillNo()));
            }
        }

        //构建还款单循序对象
        List<RepaymentBillSeqBo> repaymentBillSeqBoList = buildRepaymentBillBoList(repaymentBillHandleForDcpList,deductBillList);
        //按照还款单元数据流水号分组，各组直接不存在顺序关系
        Map<String,List<RepaymentBillSeqBo>> repaymentBillSeqBoMap = groupByRepaymentBillBaseNo(repaymentBillSeqBoList);
        return findRepaymentBillSeqBo(repaymentBillSeqBoMap);
    }


    public static RepaymentBillSeqBo calRepaymentBillSeqBo(List<BaseRepaymentBill> baseRepaymentBillList, List<DeductBill> deductBillList) {
        if(CollectionUtils.isNotEmpty(deductBillList)){
            //如果存在兜底扣款单，需要踢出原扣款单。取出原扣款单号
            List<String> originDeductBillNoList = deductBillList.stream().filter(deductBill -> BooleanUtils.isTrue(deductBill.fetchExtInfo().getPaymentDeductFlag()))
                    .map(DeductBill::getExtInfo).filter(item -> StringUtils.isNotBlank(item.getOriginDeductBillNo()))
                    .map(DeductBillExtInfo::getOriginDeductBillNo).distinct()
                    .collect(Collectors.toList());

            if(CollectionUtils.isNotEmpty(originDeductBillNoList)){
                //从列表中踢出原扣款单
                deductBillList.removeIf(item -> originDeductBillNoList.contains(item.getDeductBillNo()));
            }
        }

        //构建还款单循序对象
        List<RepaymentBillSeqBo> repaymentBillSeqBoList = getRepaymentBillBoList(baseRepaymentBillList,deductBillList);
        //按照还款单元数据流水号分组，各组直接不存在顺序关系
        Map<String,List<RepaymentBillSeqBo>> repaymentBillSeqBoMap = groupByRepaymentBillBaseNo(repaymentBillSeqBoList);
        return findRepaymentBillSeqBo(repaymentBillSeqBoMap);
    }

    private static List<RepaymentBillSeqBo> getRepaymentBillBoList(List<BaseRepaymentBill> baseRepaymentBillList, List<DeductBill> deductBillList) {
        List<RepaymentBillSeqBo> repaymentBillSeqBoList = Lists.newArrayList();
        for (BaseRepaymentBill repaymentBill : baseRepaymentBillList){
            repaymentBillSeqBoList.add(RepaymentBillSeqBo.builder()
                    .repaymentBillBaseNo(repaymentBill.getRepaymentBillBaseNo())
                    .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                    .seq(repaymentBill.getRepaymentBillSeqNo())
                    .deductBillSeqBoList(buildDeductBillSeqBo(repaymentBill.getRepaymentBillNo(),deductBillList))
                    .build());
        }
        return repaymentBillSeqBoList;
    }


    /**
     * 获取当前需要处理的还款单信息
     * @param repaymentBillSeqBoMap
     * @return
     */
    private static RepaymentBillSeqBo findRepaymentBillSeqBo(Map<String, List<RepaymentBillSeqBo>> repaymentBillSeqBoMap) {
        for (List<RepaymentBillSeqBo> value : repaymentBillSeqBoMap.values()){
            RepaymentBillSeqBo repaymentBillSeqBo = findRepaymentBillRepayble(value);
            if(repaymentBillSeqBo != null){
                //存在，则返回，处理当前的还款单
                return repaymentBillSeqBo;
            }
            //不存在时，循环下一组获取，各组直接不存在依赖关系
        }
        return null;
    }

    /**
     * 获取还款单对象
     * @param repaymentBillSeqBoList
     * @return
     */
    private static RepaymentBillSeqBo findRepaymentBillRepayble(List<RepaymentBillSeqBo> repaymentBillSeqBoList) {
        repaymentBillSeqBoList.sort(Comparator.comparingInt(RepaymentBillSeqBo::getSeq).thenComparing(RepaymentBillSeqBo::getRepaymentBillNo));
        for (RepaymentBillSeqBo repaymentBillSeqBo : repaymentBillSeqBoList) {
            //首次进来时该对象为空
            if(CollectionUtils.isEmpty(repaymentBillSeqBo.fetchDeductBillSeqBoList())){
                return repaymentBillSeqBo;
            }
            //如果存在扣款单状态为失败的则后续还款单不在处理。
            if(checkDeductStatus(repaymentBillSeqBo.fetchDeductBillSeqBoList())){
                return null;
            }
        }
        return null;

    }

    private static boolean checkDeductStatus(List<RepaymentBillSeqBo.DeductBillSeqBo> fetchDeductBillSeqBoList) {
        return fetchDeductBillSeqBoList.stream().anyMatch(item -> DeductStatus.DEDUCT_FAILED == item.getDeductStatus() || DeductStatus.RECORD_FAILED == item.getDeductStatus());
    }



    private static Map<String, List<RepaymentBillSeqBo>> groupByRepaymentBillBaseNo(List<RepaymentBillSeqBo> repaymentBillSeqBoList) {
        return repaymentBillSeqBoList.stream().collect(Collectors.groupingBy(RepaymentBillSeqBo::getRepaymentBillBaseNo, Collectors.toList()));
    }

    private static List<RepaymentBillSeqBo> buildRepaymentBillBoList(List<RepaymentBillHandleForDcp> repaymentBillHandleForDcpList, List<DeductBill> deductBillList) {
        List<RepaymentBillSeqBo> repaymentBillSeqBoList = Lists.newArrayList();
        for (RepaymentBillHandleForDcp repaymentBillHandleForDcp : repaymentBillHandleForDcpList){
            repaymentBillSeqBoList.add(RepaymentBillSeqBo.builder()
                    .repaymentBillBaseNo(repaymentBillHandleForDcp.getRepaymentBillBaseNo())
                    .repaymentBillNo(repaymentBillHandleForDcp.getRepaymentBillNo())
                    .seq(repaymentBillHandleForDcp.getRepaymentBillSeqNo())
                    .deductBillSeqBoList(buildDeductBillSeqBo(repaymentBillHandleForDcp.getRepaymentBillNo(),deductBillList))
                    .build());
        }
        return repaymentBillSeqBoList;
    }

    private static List<RepaymentBillSeqBo.DeductBillSeqBo> buildDeductBillSeqBo(String repaymentBillNo, List<DeductBill> deductBillList) {
        if(CollectionUtils.isEmpty(deductBillList)){
            return Lists.newArrayList();
        }
        List<DeductBill> deductBills = deductBillList.stream().filter(item -> repaymentBillNo.equals(item.getRepaymentBillNo())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(deductBills)){
            return Lists.newArrayList();
        }
        //微信支付宝支付时，特殊处理，该场景同步已完成拆单，为统一流程，按照未拆扣款单进行处理。
        if(deductBills.stream().anyMatch(deductBill -> PayType.isWechatPay(deductBill.getPayType()) || PayType.isAliPaySDK(deductBill.getPayType()))){
            deductBills = deductBills.stream().filter(deductBill -> deductBill.getDeductStatus().isReconFinished()).collect(Collectors.toList());
        }

        if(CollectionUtils.isEmpty(deductBills)){
            return Lists.newArrayList();
        }
        //构建对应的扣款单状态信息
        List<RepaymentBillSeqBo.DeductBillSeqBo> deductBillSeqBoList = Lists.newArrayList();
        for (DeductBill deductBill : deductBills) {
            deductBillSeqBoList.add(RepaymentBillSeqBo.DeductBillSeqBo.builder()
                    .deductBillNo(deductBill.getDeductBillNo())
                    .deductStatus(deductBill.getDeductStatus())
                    .build());
        }
        return deductBillSeqBoList;

    }
}
