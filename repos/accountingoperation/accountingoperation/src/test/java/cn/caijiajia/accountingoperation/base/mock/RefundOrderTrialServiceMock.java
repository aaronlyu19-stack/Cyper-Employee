package cn.caijiajia.accountingoperation.base.mock;

import cn.caijiajia.accountingoperation.common.bo.RefundTrialBo;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.service.RefundOrderTrialService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.tradecommon.tradebase.test.BaseMock;
import org.mockito.Mockito;

import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.when;

/**
 * @author wuxiaoxing
 * @date 2020-04-27 17:15
 */
public class RefundOrderTrialServiceMock extends BaseMock<RefundOrderTrialService> {

    @Override
    public void initMock(RefundOrderTrialService refundOrderTrialService) {
/*
        when(refundOrderTrialService.buildRefundTrialBos(Mockito.anyList(),Mockito.anyList())).then(invocationOnMock ->{
            List<RefundTrialBo> refundTrialBos = invocationOnMock.getArgument(1);
            List<String> orderNos = invocationOnMock.getArgument(0);
            orderNos.forEach(e->{
                RefundTrialBo refundTrialBo = RefundTrialBo.builder()
                        .assetId("assetId")
                        .bank("bank")
                        .settleDate(DateUtil.convert2Str(new Date(), Constants.FORMATE2))
                        .createdTime(DateUtil.convert2Str(new Date(), Constants.FORMATE2))
                        .orderNo(e)
                        .notThroughInterest("1000")
                        .shouldRefundAmount("10000")
                        .throughInterest("9000")
                        .uid("1")
                        .build();
                refundTrialBos.add(refundTrialBo);
            });
            return refundTrialBos;
        });
*/
    }

}
