package cn.caijiajia.lendengine.base;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto.BizDecisionHoldFuseAutomaticParamResp;
import cn.caijiajia.lendengine.lendcommonservice.bo.StrategyBankInfoBo;
import cn.caijiajia.lendengine.lendcommonservice.service.configcommon.ILendConfigCommonService;
import cn.caijiajia.lendengine.lendcommonservice.service.configcommon.constants.HoldActionTypeEnum;
import cn.caijiajia.lendengine.service.impl.configcommon.LendHoldFuseAutomaticService;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

/**
 * @author handian
 * @Date 2022/8/2 15:07
 * @Description: 无意义临时测试
 */
@Ignore
public class MTest extends BaseTest {

    @Autowired
    private ILendRecordService lendRecordService;

    @Autowired
    private ILendConfigCommonService lendConfigCommonService;

    @Autowired
    private LendHoldFuseAutomaticService lendHoldFuseAutomaticService;


    @Test
    public void test() {
        BizDecisionHoldFuseAutomaticParamResp resp = lendHoldFuseAutomaticService.doStrategy();
        lendHoldFuseAutomaticService.handleStrategyResult(resp);

        String orderNo = "EP202208011000063";
//        LendRecord byOrderNo = lendRecordService.getByOrderNo(orderNo);
//        LendRecord recentlyByOrderNo = lendRecordService.getRecentlyByOrderNo(orderNo);
//        List<LendRecord> listByOrderNo = lendRecordService.getListByOrderNo(orderNo, true);
//        List<LendRecord> listByOrderNo1 = lendRecordService.getListByOrderNo(orderNo, false);
        System.out.println("1");

        List<StrategyBankInfoBo> list = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            StrategyBankInfoBo bankInfoBo = new StrategyBankInfoBo();
            if (i == 0) {
                bankInfoBo.setAssetid("ZYBPOLLING");
                bankInfoBo.setHoldAction(HoldActionTypeEnum.POLLING.name());
            }
            if (i == 1) {
                bankInfoBo.setAssetid("ZYB-TESTPOLLING");
                bankInfoBo.setHoldAction(HoldActionTypeEnum.POLLING.name());
            }
            if (i == 2) {
                bankInfoBo.setAssetid("POLLING");
                bankInfoBo.setHoldAction(HoldActionTypeEnum.POLLING.name());
            }
            if (i == 3) {
                bankInfoBo.setAssetid("BOC");
                bankInfoBo.setHoldAction(HoldActionTypeEnum.HOLD.name());
            }
            if (i == 4) {
                bankInfoBo.setAssetid("BOC-TEST");
                bankInfoBo.setHoldAction(HoldActionTypeEnum.HOLD.name());
            }
            if (i == 5) {
                bankInfoBo.setAssetid("WANDA");
                bankInfoBo.setHoldAction(HoldActionTypeEnum.FUSE.name());
            }
            if (i == 6) {
                bankInfoBo.setAssetid("WANDA-TEST");
                bankInfoBo.setHoldAction(HoldActionTypeEnum.FUSE.name());
            }
            list.add(bankInfoBo);
        }

        for (StrategyBankInfoBo bankInfoBo : list) {
            lendConfigCommonService.handleAction(bankInfoBo);
        }
    }
}
