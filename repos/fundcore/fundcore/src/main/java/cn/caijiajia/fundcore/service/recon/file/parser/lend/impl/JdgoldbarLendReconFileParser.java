package cn.caijiajia.fundcore.service.recon.file.parser.lend.impl;

import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.lend.ILendReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 京东金条放款对账解析
 *
 * @author liuchenglong
 * @date 2022/02/10/3:41 下午
 */
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.JDGOLDBAR)
public class JdgoldbarLendReconFileParser implements ILendReconFileParser {

    /**
     * 分隔符
     */
    private static final String SPLIT = "|";

    private static final String SUCCESS = "1";

    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        try {
            if (StringUtils.isBlank(curLine)) {
                return Collections.emptyList();
            }
            List<String> format = Lists.newArrayList(Splitter.on(SPLIT).split(curLine));

            // 放款状态 	1、成功 2、失败 3、处理中
            String loanStatus = format.get(8);
            if (!Objects.equals(loanStatus, SUCCESS)) {
                return Collections.emptyList();
            }
            JSONObject jsonObject = new JSONObject();
            // 资方订单号
            jsonObject.put(ReconConstants.TRANS_ID, format.get(0));
            // 业务日期
            jsonObject.put(ReconConstants.TRANS_DATE, DateUtils.stringToString(format.get(3), DateStyle.YYYY_MM_DD));
            // 交易金额--对应应还本金
            jsonObject.put(ReconConstants.TRANS_AMT, new BigDecimal(format.get(5)).movePointRight(2));
            jsonObject.put(ReconConstants.TRANS_STATUS, TransResultStatus.SUCCESS);
            jsonObject.put(ReconConstants.RECON_TYPE, context.getReconType());
            jsonObject.put(ReconConstants.ORIGIN_DATA, curLine);
            return Lists.newArrayList(jsonObject);

        } catch (Exception ex) {
            log.warn("京东金条对账文件逐行解析发生异常，curLine=[{}]", curLine, ex);
            throw new CjjServerException(ErrorResponse.RECON_ERR_CODE, "京东金条放款对账文件逐行解析发生异常");
        }
    }
}
