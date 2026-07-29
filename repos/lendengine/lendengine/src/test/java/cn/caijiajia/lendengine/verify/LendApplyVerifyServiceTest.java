package cn.caijiajia.lendengine.verify;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.verify.bo.VerifyResult;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.when;

public class LendApplyVerifyServiceTest {

    @Mock
    private AccountVerify mockAccountVerify;

    @InjectMocks
    private LendApplyVerifyService lendApplyVerifyServiceUnderTest;

    @Test
    public void testReducePassVerify() {
        // Setup
        final LendApplyCommitContext context = new LendApplyCommitContext();
        final LendApplyCommitInput input = new LendApplyCommitInput();
        input.setUid("uid");
        input.setBizSerial("bizSerial");
        input.setBizType(BizTypeCode.BALANCE_TRANSFER);
        input.setBfLendApplyFlowEntranceEnum(BfLendApplyFlowEntranceEnum.ASSET_ACCESS);
        input.setProductCd("productCd");
        input.setBank("bank");
        input.setBizTypeTag("bizTypeTag");
        context.setInput(input);
        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("parentBizSerial");
        final LendApplyBo.Account account = new LendApplyBo.Account();
        account.setAccountType("accountType");
        lendApplyBo.setAccount(account);
        final LendApplyBo.Amount amount = new LendApplyBo.Amount();
        amount.setLendAmount(0);
        amount.setApplyPrincipal(0);
        lendApplyBo.setAmount(amount);
        context.setLendApplyBo(lendApplyBo);

        when(mockAccountVerify.reduceLendAccountVerify("uid", "accountType", "parentBizSerial", 0, 0))
                .thenReturn(new VerifyResult(false, "reason"));

        // Run the test
        final VerifyResult result = lendApplyVerifyServiceUnderTest.reduceLendVerify(context);

        // Verify the results
    }

    @Test
    public void testReducePassVerify_AccountVerifyReturnsFailure() {
        // Setup
        final LendApplyCommitContext context = new LendApplyCommitContext();
        final LendApplyCommitInput input = new LendApplyCommitInput();
        input.setUid("uid");
        input.setBizSerial("bizSerial");
        input.setBizType(BizTypeCode.BALANCE_TRANSFER);
        input.setBfLendApplyFlowEntranceEnum(BfLendApplyFlowEntranceEnum.ASSET_ACCESS);
        input.setProductCd("productCd");
        input.setBank("bank");
        input.setBizTypeTag("bizTypeTag");
        context.setInput(input);
        final LendApplyBo lendApplyBo = new LendApplyBo();
        lendApplyBo.setParentBizSerial("parentBizSerial");
        final LendApplyBo.Account account = new LendApplyBo.Account();
        account.setAccountType("accountType");
        lendApplyBo.setAccount(account);
        final LendApplyBo.Amount amount = new LendApplyBo.Amount();
        amount.setLendAmount(0);
        amount.setApplyPrincipal(0);
        lendApplyBo.setAmount(amount);
        context.setLendApplyBo(lendApplyBo);

        when(mockAccountVerify.reduceLendAccountVerify("uid", "accountType", "parentBizSerial", 0, 0))
                .thenReturn(VerifyResult.fail("reason"));

        // Run the test
        final VerifyResult result = lendApplyVerifyServiceUnderTest.reduceLendVerify(context);

        // Verify the results
    }
}
