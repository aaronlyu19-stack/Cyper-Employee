package cn.caijiajia.payment.service.repository.bankabbreviation.impl;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.repository.dto.BankAbbreviation;
import cn.caijiajia.payment.repository.dto.BankAbbreviationExample;
import cn.caijiajia.payment.repository.master.BankAbbreviationMapper;
import cn.caijiajia.payment.service.repository.bankabbreviation.IBankAbbreviationService;
import cn.caijiajia.payment.util.PayExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-01-16
 */
@Service
public class BankAbbreviationServiceImpl implements IBankAbbreviationService {

    @Autowired
    private BankAbbreviationMapper bankAbbreviationMapper;

    @Override
    public String queryBankCode(String bankName, CreditCardPayChannel payChannel) {
        if (StringUtils.isNotBlank(bankName) && payChannel != null) {
            BankAbbreviationExample example = new BankAbbreviationExample();
            example.createCriteria().andBankNameEqualTo(bankName).andChannelEqualTo(payChannel.name());
            List<BankAbbreviation> list = bankAbbreviationMapper.selectByExample(example);
            if (CollectionUtils.isNotEmpty(list)) {
                return list.get(0).getBankAbbreviation();
            }
        }
        throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.BANK_ABBREVIATION_NOT_FOUND, bankName);
    }
}
