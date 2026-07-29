package cn.caijiajia.channelcore.difference.jingdong.service.file;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.file.ReduceSubject;
import cn.caijiajia.channelcore.difference.jingdong.enums.ReduceSubjectType;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.TradeFileTypeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.difference.file.IFileConvertService;
import cn.hutool.json.JSONUtil;
import com.google.common.base.Joiner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant.RouteName_Code;

/**
 * <pre>
 * 京东逾期对账文件字段映射
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/7/26
 */
@Slf4j
@Service
public class JingdongOverdueFileConvertServiceImpl implements IFileConvertService {

    @Resource
    private IRepayPlanService repayPlanService;

    @Override
    public String channel() {
        return RouteName_Code;
    }

    @Override
    public String fileType() {
        return TradeFileTypeEnum.OVER_DUE.getFileType();
    }

    @Override
    public String convert(String fileColumn, String fileColumnValue) {
        return fileColumnValue;
    }

    @Override
    public Map<String, Object> convert(Map<String, Object> filedMap) {
        final String thirdOrderNo = (String) filedMap.get("loa_id");
        final Integer stageNo = Integer.parseInt((String) filedMap.get("stg_no"));
        log.info("JingdongOverdueFileConvertServiceImpl loa_id is {} and stg_no is {}", thirdOrderNo, stageNo);
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(RepayPlanReq.builder().serial(thirdOrderNo).channel(channel()).build());
        if (orderInfoResp == null || CollectionUtils.isEmpty(orderInfoResp.getPlans())) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getMsg());
        }
        final OrderPlanResp orderPlanResp = orderInfoResp.getPlans().stream()
                .filter(plan -> plan.getStageNo().equals(stageNo))
                .findFirst().orElse(null);
        if (orderPlanResp == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getCode(), ChannelBusinessErrorEnum.REPAY_PLAN_FAIL.getMsg());
        }

        final Integer adjustAmount = orderPlanResp.getAdjustAmount();
        filedMap.put("ove_red_fee", adjustAmount);
        if (adjustAmount == 0) {
            filedMap.put("ove_red_det", StringUtils.EMPTY);
        } else {
            List<ReduceSubject> reduceSubjects = Lists.newArrayList();
            if (orderPlanResp.getAdjustPrincipal() > 0) {
                this.addReduceSubject(ReduceSubjectType.PRINCIPAL, orderPlanResp.getAdjustPrincipal(), reduceSubjects);
            }
            if (orderPlanResp.getAdjustFee() > 0) {
                this.addReduceSubject(ReduceSubjectType.INTEREST, orderPlanResp.getAdjustFee(), reduceSubjects);
            }
            if (orderPlanResp.getAdjustInterest() > 0) {
                this.addReduceSubject(ReduceSubjectType.PUNISH_AMOUNT, orderPlanResp.getAdjustInterest(), reduceSubjects);
            }
            if (orderPlanResp.getAdjustLateFe() > 0) {
                this.addReduceSubject(ReduceSubjectType.LIQUIDATED_DAMAGES, orderPlanResp.getAdjustLateFe(), reduceSubjects);
            }
            if (orderPlanResp.getAdjustCompoundInterest() > 0) {
                this.addReduceSubject(ReduceSubjectType.REPEAT_INTEREST, orderPlanResp.getAdjustCompoundInterest(), reduceSubjects);
            }
            if (orderPlanResp.getAdjustPrepaymentFee() > 0 || orderPlanResp.getAdjustWarrantyFee() > 0) {
                this.addReduceSubject(ReduceSubjectType.POUNDAGE, orderPlanResp.getAdjustPrepaymentFee() + orderPlanResp.getAdjustWarrantyFee(), reduceSubjects);
            }
            filedMap.put("ove_red_det", JSONUtil.toJsonStr(reduceSubjects));
        }
        return filedMap;
    }

    @Override
    public String convertHeader(Map<String, Object> fileHeader) {
        List<String> header = Lists.newArrayList();
        header.add(String.format("date:%S", fileHeader.get("fileDate")));
        header.add(String.format("total:%S", fileHeader.get("total")));
        header.add("version:1");
        return Joiner.on("|").join(header);
    }

    private void addReduceSubject(ReduceSubjectType reduceSubjectType, Integer adjAmt, List<ReduceSubject> reduceSubjects) {
        ReduceSubject reduceSubject = new ReduceSubject();
        reduceSubject.setSubjectType(reduceSubjectType.name());
        reduceSubject.setAmount(adjAmt);
        reduceSubjects.add(reduceSubject);
    }
}
