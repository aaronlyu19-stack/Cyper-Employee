package cn.caijiajia.accountingoperation.negotiateRepay;

import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.repository.RemittanceOrderInfoRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustTransLogRepository;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayServiceImpl;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.loan.common.constants.TagTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/15 16:32
 */
// @RunWith(PowerMockRunner.class)
public class NegotiateRepayServiceImplTest {

    @Spy
    private Checker checker;

    @Spy
    private OrderStatusConverter orderStatusConverter;

    @Mock
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;

    @Mock
    private RemittanceOrderInfoRepository remittanceOrderInfoRepository;

    @Spy
    private NegotiateRepayServiceImpl negotiateRepayService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        accountAdjustTransLogRepository = Mockito.mock(AccountAdjustTransLogRepository.class);
        remittanceOrderInfoRepository = Mockito.mock(RemittanceOrderInfoRepository.class);
        mockAccountAdjustTransLogRepository();

    }

    @Test
    public void testValidOrder() throws Exception {
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = new LoanInfoNewItemFeignV2();
        loanInfoNewItemFeignV2.setProductGroupCd(Constants.PRODUCT_GROUP_CD);
        loanInfoNewItemFeignV2.setHandleTagType(TagTypeEnum.SOLD.name());
        loanInfoNewItemFeignV2.setProcessTagType(TagTypeEnum.PRE_SOLD.name());
        loanInfoNewItemFeignV2.setBillNo("123456");
        negotiateRepayService.validOrder(loanInfoNewItemFeignV2);
    }

    public void mockAccountAdjustTransLogRepository() {
        Mockito.when(accountAdjustTransLogRepository.selectAccountAdjustTransLogByStatus(Mockito.anyString(), Mockito.anyString()))
               .thenReturn(0);
        Mockito.when(remittanceOrderInfoRepository.selectRecordByOrderAndStatus(Mockito.anyString(), Mockito.any()))
                .thenReturn(Lists.newArrayList());
    }

}