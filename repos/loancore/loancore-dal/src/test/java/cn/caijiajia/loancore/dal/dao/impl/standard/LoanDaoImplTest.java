package cn.caijiajia.loancore.dal.dao.impl.standard;


import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanRepository;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public  class LoanDaoImplTest{

    @InjectMocks
    private LoanDaoImpl loanDao;
    @Mock
    private LoanRepository loanRepository;

    @Test
    public void testFindAllByPage() {
        // Setup
        // Configure LoanRepository.findByUid(...).
        final ClsLoanEntity clsLoanEntity = new ClsLoanEntity();
        clsLoanEntity.setOrg("org");
        clsLoanEntity.setBillNo("billNo");
        clsLoanEntity.setLoanAcctNo("loanAcctNo");
        clsLoanEntity.setUid("uid");
        clsLoanEntity.setCustId("custId");
        clsLoanEntity.setExBizOrderId("exBizOrderId");
        clsLoanEntity.setLoanRegId("loanRegId");
        clsLoanEntity.setProductCd("productCd");
        clsLoanEntity.setProductSubCd("productSubCd");
        clsLoanEntity.setLoanTerm(0);
        final Page<ClsLoanEntity> clsLoanEntityPage = new PageImpl<>(Arrays.asList(clsLoanEntity));
        when(loanRepository.findByUid(eq("uid"), any(Pageable.class))).thenReturn(clsLoanEntityPage);

        // Run the test
        final PaginationResp<LoanDO> result = loanDao.findAllByPage("uid", 1, 2);

        // Verify the results
        Assert.assertNotNull(result);
    }
}