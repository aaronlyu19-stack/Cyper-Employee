package cn.caijiajia.fundcore.service.fundcore.reconciliation.parser;

import cn.caijiajia.bankgateway.common.bo.ReconBo;
import cn.caijiajia.bankgateway.common.req.ParseReconReq;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.annotation.SupportReconType;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.ReconTypeEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 对账文件解析器
 *
 * @Author wangjingyuan
 * @Date 2019-08-29 15:46
 * @Version 1.0
 **/
@Slf4j
@Service
public class ReconFileParser implements IReconFileParser {

    @Autowired
    private List<AbstractReconFileParser> parsers;

    /**
     * 解析对账文件内容
     *
     * @param req
     * @return
     */
    @Override
    public ReconBo parse(ParseReconReq req) {
        String bank = req.getBank();
        BankEnum bankEnum = BankEnum.valueOf(bank);
        String reconType = req.getReconType();
        return parsers.stream()
                .filter(parser -> {
                    Class<?> clazz = parser.getClass();
                    SupportBank annotation = AnnotationUtils.findAnnotation(clazz, SupportBank.class);
                    return annotation != null
                            && (annotation.value() == bankEnum || Lists.newArrayList(annotation.supportBanks()).contains(bankEnum));
                })
                .filter(parser -> {
                    Class<?> clazz = parser.getClass();
                    return clazz.isAnnotationPresent(SupportReconType.class)
                            && clazz.getAnnotation(SupportReconType.class).value() == ReconTypeEnum.valueOf(reconType);
                })
                .findAny()
                .orElseThrow(() -> new CjjServerException(ErrorResponse.RECON_ERR_CODE, "未实现解析器"))
                .parse(req);
    }

}
