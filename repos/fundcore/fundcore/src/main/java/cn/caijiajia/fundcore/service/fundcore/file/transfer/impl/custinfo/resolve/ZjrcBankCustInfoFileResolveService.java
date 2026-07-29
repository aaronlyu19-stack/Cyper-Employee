package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.custinfo.resolve;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoExample;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.CreditPortraitExample;
import cn.caijiajia.fundcore.mapper.CreditInfoMapper;
import cn.caijiajia.fundcore.mapper.CreditPortraitMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Set;

import static java.util.stream.Collectors.toSet;

/**
 * Created by huangshimin on 2019-11-21.
 */
@Slf4j
@Service
@SupportBank(BankEnum.ZJRCBANK)
public class ZjrcBankCustInfoFileResolveService implements ICustInfoFileResolveService {

    @Autowired
    private CreditInfoMapper creditInfoMapper;
    @Autowired
    private CreditPortraitMapper creditPortraitMapper;

    @Override
    public List<String> getCustInfoData(Date execDt) {
        //授信阶段成功的用户
        CreditInfoExample creditInfoExample = new CreditInfoExample();
        creditInfoExample.createCriteria()
                .andCreditAtEqualTo(new DateTime(execDt).withTimeAtStartOfDay().toDate())
                .andCreditStatusEqualTo(CreditStatusEnum.SUCCESS.toString())
                .andChannelEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<CreditInfo> creditInfos = creditInfoMapper.selectByExample(creditInfoExample);

        //人行阶段成功的用户
        CreditPortraitExample creditPortraitExample = new CreditPortraitExample();
        creditPortraitExample.createCriteria()
                .andStatusEqualTo(CreditStatusEnum.SUCCESS.toString())
                .andUpdatedAtBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),new DateTime(execDt).withTimeAtStartOfDay().plusDays(1).toDate())
                .andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<CreditPortrait> creditPortraits = creditPortraitMapper.selectByExample(creditPortraitExample);

        Set<String> uids = creditInfos.stream().map(CreditInfo::getUid).collect(toSet());
        uids.addAll(creditPortraits.stream().map(CreditPortrait::getUid).collect(toSet()));
        return Lists.newArrayList(uids);
    }
}
