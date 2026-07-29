package cn.caijiajia.repayengine.service.test.mock.repayengine;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.route.grayroute.GrayRepayBizFlowRouteService;
import cn.caijiajia.repayengine.service.route.grayroute.GrayRouteServiceImpl;
import org.mockito.Mockito;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/7/21
 */
public class GrayRouteMock {


    public static void stab4Disable(GrayRepayBizFlowRouteService grayRepayBizFlowRouteService) {
        Mockito.when(grayRepayBizFlowRouteService.repayUseBizFlow(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenAnswer(mock -> {
            return Boolean.FALSE;
        });
    }

    public static void stab4Enabled(GrayRepayBizFlowRouteService grayRepayBizFlowRouteService) {
        Mockito.when(grayRepayBizFlowRouteService.repayUseBizFlow(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenAnswer(mock -> {
            return Boolean.TRUE;
        });
    }

    public static void stab4Disable(GrayRouteServiceImpl grayRouteService) {
        Mockito.when(grayRouteService.switchForGrayRepayTrial(Mockito.any(), Mockito.any())).thenAnswer(mock -> {
            return Boolean.FALSE;
        });
    }

    public static void stab4Enabled(GrayRouteServiceImpl grayRouteService) {
        Mockito.when(grayRouteService.switchForGrayRepayTrial(Mockito.any(), Mockito.any())).thenAnswer(mock -> {
            return Boolean.TRUE;
        });
        Mockito.when(grayRouteService.checkGray2RepayTrialV3Supported(Mockito.any(RepayTrialReq.class))).thenAnswer(mock -> {
                    return Boolean.TRUE;
                }
        );
        Mockito.when(grayRouteService.refreshStageOrderWrapperList(Mockito.anyList())).thenAnswer(mock -> {
            List<StageOrderWrapper> stageOrderWrapperList = mock.getArgument(0);

            stageOrderWrapperList.forEach(item -> {
                if (BankEnum.PSBCXJ.name().equals(item.getBank().name())) {
                    item.setAssetsAttribute(Constant.LIGHT_ASSET);
                } else {
                    item.setAssetsAttribute(Constant.HEAVY_ASSET);
                }
            });
            return stageOrderWrapperList;
        });

    }

    public static void stab4TrialV3Enabled(GrayRouteServiceImpl grayRouteService) {
        Mockito.when(grayRouteService.checkGray2RepayTrialV3Supported(Mockito.any(RepayTrialReq.class))).thenAnswer(mock -> {
                    return Boolean.TRUE;
                }
        );
    }

    public static void stab4TrialV3DisEnabled(GrayRouteServiceImpl grayRouteService) {
        Mockito.when(grayRouteService.checkGray2RepayTrialV3Supported(Mockito.any(RepayTrialReq.class))).thenAnswer(mock -> {
                    return Boolean.FALSE;
                }
        );
    }
}
