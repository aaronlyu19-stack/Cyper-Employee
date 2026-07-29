package cn.caijiajia;

import cn.caijiajia.loancore.common.req.AccountOpenReq;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.service.AccountService;
import cn.caijiajia.loancore.dal.dao.IAccountDao;
import cn.caijiajia.loancore.dal.dao.IGuaranteeBankInfoDao;
import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.domain.GuaranteeBankInfoDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.AccountDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;


@Component
public class PrepareDataUtil {
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private AccountService accountService;
    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Autowired
    private DaoFactory daoFactory;

    /**
     * 初始化系统状态
     */
    public void initSystemStatus() {
        final SystemStatusDO systemStatusDO = new SystemStatusDO()
                .setBusinessDate(LocalDate.now())
                .setProcessDate(LocalDate.now().minusDays(1))
                .setLastProcessDate(LocalDate.now().minusDays(2));
        if (dailyRepositoryProxy.querySystemStatus() == null) {
            dailyRepositoryProxy.save(systemStatusDO);
        }
    }

    public void initGuaranteeBankInfo() {
        List<GuaranteeBankInfoDO> bankInfoDOS = DataFileUtil.readFileList("guarantee/guarantee_bank_info.json", GuaranteeBankInfoDO.class);
        for (GuaranteeBankInfoDO bankInfoDO : bankInfoDOS) {
            IGuaranteeBankInfoDao dao = daoFactory.getDao(IGuaranteeBankInfoDao.class);
            GuaranteeBankInfoDO guaranteeBankInfo = dao.findGuaranteeBankInfo(bankInfoDO.getBank(), bankInfoDO.getAssetId(), bankInfoDO.getGuaranteeModel());
            if (guaranteeBankInfo == null) {
                dao.save(bankInfoDO);
            }
        }
    }

    /**
     * 初始化账户配置
     */
    public void initAccountConfig() {
        List<AccountDTO> accountDTOList = DataFileUtil.readFileList("account/account_config.json", AccountDTO.class);
        accountDTOList.forEach(accountDTO -> accountRepositoryProxy.saveAccountConfig(accountDTO));
    }

    /**
     * lloan code 厨师刷
     *
     * @param configs
     */
    public void initLoanCodeConfig(Configs configs) {
        List<LoanCodeConfigDO> accountDTOList = Lists.newArrayList(ConfigMockUtil.mockCodeConfig().values());
        final ILoanCodeDao loanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        List<LoanCodeConfigDO> loanCodeConfigDOS = loanCodeDao.queryLoanCodeConfig(2);
        Set<String> existedCode = loanCodeConfigDOS.stream().map(LoanCodeConfigDO::getLoanCode).collect(Collectors.toSet());
        List<LoanCodeConfigDO> newCodes = accountDTOList.stream().filter(it -> !existedCode.contains(it.getLoanCode())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(newCodes)) {
            loanCodeDao.save(newCodes);
        }
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        Mockito.when(configs.getFundLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockFundEventMappingConfig());
        Map<String, List<String>> termExtComponentAmountTypes = new HashMap<String, List<String>>() {{
            put("ORIG", com.google.common.collect.Lists.newArrayList("UN_ACCTING","ACCTING"));
            put("SCHD", com.google.common.collect.Lists.newArrayList("UN_ACCTING"));
            put("ADJUST", com.google.common.collect.Lists.newArrayList("UN_ACCTING","ACCTING"));
            put("ORIG_REBATE", com.google.common.collect.Lists.newArrayList("PRINCIPAL","INTEREST","GUARANTEE_FEE","ADV_SETTLE_FEE"));
            put("SCHD_REBATE", com.google.common.collect.Lists.newArrayList("PRINCIPAL","INTEREST","GUARANTEE_FEE","ADV_SETTLE_FEE"));
            put("REBATED", com.google.common.collect.Lists.newArrayList("PRINCIPAL","INTEREST","GUARANTEE_FEE","ADV_SETTLE_FEE"));
        }};
        Mockito.when(configs.getTermExtComponentAmountTypes()).thenReturn(termExtComponentAmountTypes);

    }

    /**
     * 开户
     *
     * @param uid
     * @param assetId
     * @param channel
     */
    public void openAccount(String uid, String assetId, String channel, String productCd) {
        final AccountOpenReq accountOpenReq = DataFileUtil.readFile("account/account_open.json", AccountOpenReq.class);
        accountOpenReq.setUid(uid).setAssetId(assetId).setChannel(channel)
                .setProductCd(productCd);
        IAccountDao dao = daoFactory.getDao(IAccountDao.class);
        try {
            accountService.openAccount(accountOpenReq);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * 开户
     *
     * @param uid 用户UID
     * @param customerNo 客户号
     * @param assetId 资金包
     * @param channel 渠道
     * @param productCd 产品编码
     */
    public void openAccount(String uid,
                            String customerNo,
                            String assetId,
                            String channel,
                            String productCd) {
        AccountOpenReq accountOpenReq = new AccountOpenReq()
                .setReqSerial(UUID.randomUUID().toString())
                .setUid(uid)
                .setCustomerNo(customerNo)
                .setAssetId(assetId)
                .setChannel(channel)
                .setProductCd(productCd)
                .setDefaultTerm(1);
        try {
            accountService.openAccount(accountOpenReq);
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }
}
