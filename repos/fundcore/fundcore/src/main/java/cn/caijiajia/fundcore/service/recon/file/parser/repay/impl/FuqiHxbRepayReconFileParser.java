package cn.caijiajia.fundcore.service.recon.file.parser.repay.impl;

import cn.caijiajia.fundrecon.annotations.SupportBankRecon;
import cn.caijiajia.fundrecon.bo.ReconContext;
import cn.caijiajia.fundrecon.service.recon.file.parse.parser.repay.IRepayReconFileParser;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 福琪华夏还款文件解析
 *
 * @Author wangjingyuan
 * @Date 2020/9/16 5:49 下午
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBankRecon(value = BankEnum.FUQIHXB)
public class FuqiHxbRepayReconFileParser implements IRepayReconFileParser {

    /**
     * @param curLine
     * @param context
     * @return
     */
    @Override
    public List<JSONObject> parse(String curLine, ReconContext context) {
        return null;
    }

    /**
     * 判断是否为统计文件头
     *
     * @param curLine
     * @return
     */
    @Override
    public boolean isHeadOrTail(String curLine) {
        return false;
    }
}
