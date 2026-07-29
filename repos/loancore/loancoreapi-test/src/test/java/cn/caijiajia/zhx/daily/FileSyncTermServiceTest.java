package cn.caijiajia.zhx.daily;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.LoanCheckData;
import cn.caijiajia.LoanCodeCheck;
import cn.caijiajia.loancore.common.req.RepayApplyReq;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.repay.RepayConfigProcessor;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.component.service.sync.AdjustUtilService;
import cn.caijiajia.loancore.component.service.sync.SyncTermService;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanFileDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.loancorebatch.context.LoanFileContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.service.FileDataMapper;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.service.FileDataService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.zhx.ZhxBaseTest;
import cn.caijiajia.zhx.ZhxDaoTestExtService;
import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


public class FileSyncTermServiceTest extends ZhxBaseTest {
    @Autowired
    private RepayService repayService;
    @MockBean
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private RepayConfigProcessor repayConfigProcessor;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private ZhxDaoTestExtService daoTestExtService;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private SyncTermService syncTermService;
    @Autowired
    private AccountConfigProcessor accountConfigProcessor;
    @Autowired
    private AdjustUtilService adjustUtilService;
    @Autowired
    private FileDataService fileDataService;

    @Override
    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildLendConfig());
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildRepayConfig());
        repayConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
    }

    private Pair<LoanDO, RepayApplyReq> initAndMock() {
        String loanPath = "repayapply/case1/loan.json";
        LoanDO loanDO = DataFileUtil.readFileList(loanPath, LoanDO.class).get(0);
        RepayApplyReq req = DataFileUtil.readFile("repayapply/case1/request.json", RepayApplyReq.class);
        this.initAndClean(req.getUid(), loanDO.getAssetId(), loanDO.getChannel(), loanDO.getProductCd());
        daoTestExtService.initLoan(loanPath, "repayapply/case1/term.json");
        daoTestExtService.initLoanFund(loanPath, "repayapply/case1/term.json");
        return Pair.of(loanDO, req);
    }

    @Test
    public void adjustInterest() throws InterruptedException {
        Pair<LoanDO, RepayApplyReq> pair = initAndMock();
        RepayApplyReq applyReq = pair.getRight();
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList = dao.findTermList(applyReq.getUid(), applyReq.getRepayLoanList().get(0).getBillNo());
        fileDataService.syncTerm(buildLoanFileContext(pair.getLeft(), termList));
    }

    private LoanFileContext buildLoanFileContext(LoanDO left, List<TermDO> termList) {
        LoanFileContext loanFileContext = new LoanFileContext();
        LoanFileDO fileDO = new LoanFileDO();
        fileDO.setUid(left.getUid());
        fileDO.setBillNo(left.getBillNo());
        loanFileContext.setLoanFileDO(fileDO);

        List<TermDO> collect = termList.stream().filter(it -> !it.getTermStatus().isEnd()).collect(Collectors.toList());
        loanFileContext.setLoanTermFileDOList(FileDataMapper.INSTANCE.convertLoanTermFileDO(collect));
        return loanFileContext;
    }

}
