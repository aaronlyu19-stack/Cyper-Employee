package cn.caijiajia.loancore.component.service;

import cn.caijiajia.loancore.common.req.AccountOpenReq;
import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.dal.dao.IAccountDao;
import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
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
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/9/17.
 */
@Component
public class PrepareServiceTest extends BaseTestWithoutSpring {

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

    /**
     * 初始化账户配置
     */
    public void initAccountConfig() {
        List<AccountDTO> accountDTOList = readFileList("account/account_config.json", AccountDTO.class);
        accountDTOList.forEach(accountDTO -> accountRepositoryProxy.saveAccountConfig(accountDTO));
    }

    /**
     * lloan code 厨师刷
     * @param configs
     */
    public void initLoanCodeConfig(Configs configs) {
        List<LoanCodeConfigDO> accountDTOList = Lists.newArrayList(ConfigMockUtil.mockCodeConfig().values().stream().flatMap(Collection::stream).collect(Collectors.toList()));
        final ILoanCodeDao loanCodeDao = daoFactory.getDao(ILoanCodeDao.class);
        List<LoanCodeConfigDO> loanCodeConfigDOS = loanCodeDao.queryLoanCodeConfig(1);
        Set<String> existedCode = loanCodeConfigDOS.stream().map(LoanCodeConfigDO::getLoanCode).collect(Collectors.toSet());
        List<LoanCodeConfigDO> newCodes = accountDTOList.stream().filter(it -> !existedCode.contains(it.getLoanCode())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(newCodes)) {
            loanCodeDao.save(newCodes);
        }
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        Mockito.when(configs.getFundLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockFundEventMappingConfig());

    }

    /**
     * 开户
     *
     * @param uid
     * @param assetId
     * @param channel
     */
    public void openAccount(String uid, String assetId, String channel,String productCd) {
        final AccountOpenReq accountOpenReq = readFile("account/account_open.json", AccountOpenReq.class);
        accountOpenReq.setUid(uid).setAssetId(assetId).setChannel(channel)
                .setProductCd(productCd);
        IAccountDao dao = daoFactory.getDao(IAccountDao.class);
        try {
            accountService.openAccount(accountOpenReq);
        } catch (Exception exception) {
        }
    }
}
