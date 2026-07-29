package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.base.BaseTest;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import cn.caijiajia.lendengine.util.IDUtils;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author handian
 * @Date 2022/5/13 14:52
 * @Description:
 */
@Ignore
public class BizDecisionRepayCardNoChannelResolverTest extends BaseTest {

    @Autowired
    private BizDecisionRepayCardNoChannelResolver resolver;

    @Test
    public void test() {
        BizDecisionDoLendReq req = new BizDecisionDoLendReq();
        LendApplyCommitInput input = new LendApplyCommitInput();
        input.setBizSerial(IDUtils.genId());
        LendApplyBo bo = new LendApplyBo();
        bo.fetchLendRecordDataBo().setRepayCardId("da17299f-8aab-4320-a6ac-199f96bc2726");
        req.setInput(input);
        req.setLendApplyBo(bo);
        req.setRepayCardNo("");
        String resolve = resolver.resolve(req);
        System.out.println(resolve);
    }
}
