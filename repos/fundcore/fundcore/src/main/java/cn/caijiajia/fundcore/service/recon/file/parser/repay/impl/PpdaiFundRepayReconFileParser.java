package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.fundcore.clearing.AbstractClearingRepayReconHandler;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.bo.RepayReconInfo;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 拍拍贷还款对账文件逐行解析
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.PPDAIFUND)
public class PpdaiFundRepayReconFileParser extends AbstractClearingRepayReconHandler implements IRepayReconFileParser {

    /**
     * 文件格式：
     * loanNo|repayNo|repayMode|repayStage|repaidDate|repayAmout|repayPrin|repayInt|realInstFee|realSveFee|realPenalty|realInsuFee|realOverDueFee|realAdvanceSveFee|repayStatus
     * loanNo               借据号
     * repayNo              还款流水号
     * repayMode            还款方式    N:正常还款 A:提前还当期 S:提前结清 E:逾期还款 P:部分还款 O:线下还款
     * repayStage           还款期数    提前结清不传，提前还多期暂不支持
     * repaidDate           还款时间    yyyy-MM-dd
     * repayAmout           实还金额    实际分润金额以repayDetail为准 单位/分
     * repayPrin            实还本金    单位/分
     * repayInt             实还利息    单位/分
     * realInstFee          实还手续费  单位/分
     * realSveFee           实还服务费  单位/分
     * realPenalty          实还罚息    单位/分
     * realInsuFee          实还保费    单位/分
     * realOverDueFee       实还滞纳金  单位/分
     * realAdvanceSveFee    实还提现手续费  单位/分
     * repayStatus          还款状态    S：成功 F：失败 U：未知
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            List<String> format = Lists.newArrayList(Splitter.on("|").split(curLine));
            RepayReconInfo param = RepayReconInfo.builder()
                    .transId(format.get(0))
                    .stage(format.get(3))
                    .transDate(format.get(4))
                    .totalAmount(new BigDecimal(format.get(5)))
                    .transStatus(convertStatus(format.get(14)))
                    .originData(curLine)
                    .reconType(context.getReconType())
                    // 实结本金
                    .actualRepaidPrincipal(defaultVal(format.get(6)))
                    //利息
                    .actualRepaidInterest(defaultVal(format.get(7)))
                    //手续费
                    .actualRepaidFee(defaultVal(format.get(8)))
                    // 服务费
                    .actualRepaidInterest(defaultVal(format.get(9)))
                    // 罚息
                    .actualRepaidPenalty(defaultVal(format.get(10)))
                    //总金额
                    .actualRepaidTotalAmount(defaultVal(format.get(5)))
                    .build();
            jsonObjects.add(JSON.parseObject(JSON.toJSONString(param)));
        } catch (Exception ex) {
            log.warn("拍拍贷还款对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "拍拍贷还款对账文件逐行解析发生异常");
        }
        return jsonObjects;
    }

    private int defaultVal(String val) {
        return StringUtils.isEmpty(val) ? 0 : Integer.parseInt(val);
    }

    private TransResultStatus convertStatus(String loanStatus) {
        if (StringUtils.equals("S", loanStatus)) {
            return TransResultStatus.SUCCESS;
        }
        if (StringUtils.equals("F", loanStatus)) {
            return TransResultStatus.FAILED;
        }
        return TransResultStatus.UNKNOWN;
    }

    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
