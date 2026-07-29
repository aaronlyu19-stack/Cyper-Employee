package cn.caijiajia.zhx.daily;

import cn.caijiajia.ConfigMockUtil;
import cn.caijiajia.DataFileUtil;
import cn.caijiajia.LoanCheckData;
import cn.caijiajia.loancore.common.req.RepayApplyReq;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.account.AccountConfigProcessor;
import cn.caijiajia.loancore.component.processor.repay.RepayConfigProcessor;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.loancorebatch.context.RepayFileContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.service.FileDataMapper;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.service.FileDataService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.zhx.ZhxBaseTest;
import cn.caijiajia.zhx.ZhxDaoTestExtService;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 回灌没有多扣款单
 */
public class FileRepayTermServiceTest extends ZhxBaseTest {
    @Autowired
    private RepayService repayService;
    @Autowired
    private RepayConfigProcessor repayConfigProcessor;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private ZhxDaoTestExtService daoTestExtService;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private ConfigsProxy configsProxy;
    @MockBean
    private ParameterGatewayProxy parameterGatewayProxy;
    @Autowired
    private AccountConfigProcessor accountConfigProcessor;
    public static final String DEDUCT_CHANNEL = "test";
    @Autowired
    private FileDataService fileDataService;

    protected void mock() {
        Mockito.when(parameterGatewayProxy.getAccountConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildAccountConfig(Indicator.N));
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildLendConfig());
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenAnswer(it -> ConfigMockUtil.buildRechargeConfig());
        repayConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
        accountConfigProcessor.setParameterGatewayProxy(parameterGatewayProxy);
    }

    private List<TermDO> findTermList(String uid, List<String> termIds) {
        ITermDao dao = daoFactory.getDao(ITermDao.class);
        List<TermDO> termList1 = dao.findTermList(uid);
        return termList1.stream().filter(it -> termIds.contains(it.getTermId())).collect(Collectors.toList());
    }

    private Pair<LoanDO, RepayApplyReq> initAndMock(String caseName) {
        String loanPath = "repayapply/" + caseName + "/loan.json";
        LoanDO loanDO = DataFileUtil.readFileList(loanPath, LoanDO.class).get(0);
        RepayApplyReq req = DataFileUtil.readFile("repayapply/" + caseName + "/request.json", RepayApplyReq.class);
        this.initAndClean(req.getUid(), loanDO.getAssetId(), loanDO.getChannel(), loanDO.getProductCd());
        daoTestExtService.initLoan(loanPath, "repayapply/" + caseName + "/term.json");
        daoTestExtService.initLoanFund(loanPath, "repayapply/" + caseName + "/term.json");
        return Pair.of(loanDO, req);
    }

    @Test
    public void repay(){
        Pair<LoanDO, RepayApplyReq> pair = initAndMock("case1");
        fileDataService.batchRepay(buildRepayFileContext(pair));
    }

    private RepayFileContext buildRepayFileContext(Pair<LoanDO, RepayApplyReq> pair){
        RepayFileContext context = new RepayFileContext();
        LoanDO left = pair.getLeft();
        RepayApplyReq right = pair.getRight();

        LoanCheckData loanCheckData = daoTestExtService.findLoanCheckData(left.getUid());

        LoanRepayFileDO fileDO = new LoanRepayFileDO();
        fileDO.setUid(left.getUid());
        fileDO.setRepaySerialNo(right.getRepaySerialNo());
        fileDO.setRepayTime(right.getRepayDay());
        fileDO.setDeductType(right.getDeductType());
        Map<String,LoanRepayFileDO> fileDOMap = Maps.newHashMap();
        fileDOMap.put(fileDO.getRepaySerialNo(),fileDO);
        context.setRepayFileDOMap(fileDOMap);

        TermDO termDO = loanCheckData.termMap.get(LoanCheckData.termMapKey(left.getBillNo(), 2));
        int repayAmount = IntegerUtil.sum(termDO.getUnpaidPrin(), termDO.getUnpaidInt(), termDO.getUnpaidGuarFee(), termDO.getUnpaidPen(), termDO.getUnpaidPreFee());
        fileDO.setRepayAmount(repayAmount);

        LoanRepayDetailDO detailDO = new LoanRepayDetailDO();
        detailDO.setTermNo(termDO.getTermNo());
        detailDO.setUid(left.getUid());
        detailDO.setBillNo(left.getBillNo());
        detailDO.setRepaySerialNo(termDO.getTermId());
        detailDO.setRepayPrin(termDO.getUnpaidPrin());
        detailDO.setRepayInt(termDO.getUnpaidInt());
        detailDO.setRepayGuarfee(termDO.getUnpaidGuarFee());
        detailDO.setRepayPen(termDO.getUnpaidPen());
        detailDO.setRepayPreFee(termDO.getUnpaidPreFee());
        Map<String,List<LoanRepayDetailDO>> fileDetaillMap = Maps.newHashMap();
        fileDetaillMap.put(fileDO.getRepaySerialNo(),Lists.newArrayList(detailDO));
        context.setRepayDetailMap(fileDetaillMap);
        context.setTermFileDoMap(FileDataMapper.INSTANCE.convertLoanTermFileDO(Lists.newArrayList(termDO)).stream().collect(Collectors.groupingBy(LoanTermFileDO::getBillNo)));
        return context;
    }

}
