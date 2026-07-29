package cn.caijiajia.zhx.daily;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.type.GuaranteeModelEnum;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.lend.ZhxFundCfgBo;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.lend.LendConfigProcessor;
import cn.caijiajia.loancore.dal.dao.IGuaranteeBankInfoDao;
import cn.caijiajia.loancore.dal.dao.domain.GuaranteeBankInfoDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLendFileDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTermFileDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.MapUtil;
import cn.caijiajia.loancore.loancorebatch.context.LendFileContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.service.FileDataService;
import cn.caijiajia.zhx.ZhxBaseTest;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class FileDataServiceTest extends ZhxBaseTest {
    @MockBean
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private LendConfigProcessor lendConfigProcessor;
    @Autowired
    private AccountConfigProcessor accountConfigProcessor;
    private static final LendConfig LEND_CONFIG = ConfigMockUtil.buildLendRecharge();
    @Autowired
    private FileDataService fileDataService;
    @Autowired
    private DaoFactory daoFactory;

    @Override
    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it -> LEND_CONFIG);
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildRepayConfig());
        lendConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);

        ZhxFundCfgBo zhxFundCfgBo = new ZhxFundCfgBo()
                .setRealFundCostIntRate(new BigDecimal("0.02")).setGuaranteeModel(GuaranteeModelEnum.INDEPENDENT_B)
                .setGuaranteeCompany("ZHX");
        Map<String, ZhxFundCfgBo> map = Maps.newHashMap();
        map.put("ZHX_JSBANK_ANTLM", zhxFundCfgBo);
        Mockito.when(configs.getZhxFundCfgBoMap()).thenReturn(map);
    }

    private LendIncomeReq initAndMock() {
        LendIncomeReq req = DataFileUtil.readFile("lend/lend_income_success.json", LendIncomeReq.class);
        // 初始化账户
        this.initAndClean(req.getUid(), req.getWithdraw().getAssetId(), req.getWithdraw().getChannel(), req.getWithdraw().getProductCd());
        return req;
    }

    @Test
    public void lend() {
        LendIncomeReq req = initAndMock();
        req.getWithdraw().setFundBillNo(req.getWithdraw().getBillNo());
        fileDataService.lend(convertLendFileContext(req));
    }

    private LendFileContext convertLendFileContext(LendIncomeReq incomeReq) {
        LendFileContext lendFileContext = new LendFileContext();
        lendFileContext.setCustomerNo(incomeReq.getCustomerNo());
        LoanLendFileDO lendFileDO = FileDataTestMapper.INSTANCE.convert(incomeReq.getWithdraw());
        lendFileContext.setLendFileDO(lendFileDO);
        lendFileContext.getLendFileDO().setUid(incomeReq.getUid());
        lendFileContext.getLendFileDO().setExBizOrderId(incomeReq.getBizSerial());

        List<LoanTermFileDO> loanTermFileDOS = FileDataTestMapper.INSTANCE.convertList(incomeReq.getRechargeTermList());
        lendFileContext.setLoanTermFileDOList(loanTermFileDOS);

        return lendFileContext;
    }

}
