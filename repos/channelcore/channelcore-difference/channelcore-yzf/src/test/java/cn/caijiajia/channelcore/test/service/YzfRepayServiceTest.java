package cn.caijiajia.channelcore.test.service;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfDeductApplyResponse;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfDeductQueryResponse;
import cn.caijiajia.channelcore.difference.yzf.enums.RepayEnum;
import cn.caijiajia.channelcore.difference.yzf.service.LendFileUploadService;
import cn.caijiajia.channelcore.difference.yzf.service.YzfRepayService;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

import static cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant.RouteName_Code;
import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class YzfRepayServiceTest extends PowerMockBaseTest {

    @InjectMocks
    private YzfRepayService yzfRepayService;

    @Mock
    private CommonService commonService;

    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Before
    public void init(){

        try {
            //1
            LendOrder lendOrder=new LendOrder();
            lendOrder.setSerial("00001");
            when(lendOrderWrapMapper, "queryByOrderNoAndChannel", any(),  any()).thenReturn(lendOrder);

            //2
            YzfDeductApplyResponse yzfDeductApplyResponse=new YzfDeductApplyResponse();
            yzfDeductApplyResponse.setSuccess("true");
            when(commonService, "egressPost", any(), any(), any(),  any()).thenReturn(yzfDeductApplyResponse);

        } catch (Exception e) {
            e.printStackTrace();
        }


    }


    @Test
    public void withHoldApply() {
        yzfRepayService.withHoldApply("00001","ddjr00000001");
    }

    @Test
    public void withHoldResult() {
        //1
        try {
            YzfDeductQueryResponse yzfDeductQueryResponse=new YzfDeductQueryResponse();
            YzfDeductQueryResponse.Rssult result=new YzfDeductQueryResponse.Rssult();
            YzfDeductQueryResponse.Message message=new YzfDeductQueryResponse.Message();
            message.setProcessStatus(RepayEnum.COMPLETE.name());
            message.setStatus(RepayEnum.SUCCESS.name());
            List<YzfDeductQueryResponse.RepayDetail> repayDetails=new ArrayList<>();
            YzfDeductQueryResponse.RepayDetail repayDetail=new YzfDeductQueryResponse.RepayDetail();
            repayDetail.setCurrentStatus("SUCCESS");
            repayDetails.add(repayDetail);
            message.setRepayDetails(repayDetails);
            result.setMessage(JSONObject.toJSONString(message));
            yzfDeductQueryResponse.setResult(result);

            when(commonService, "egressPost", any(), any(), any(),  any()).thenReturn(yzfDeductQueryResponse);
        } catch (Exception e) {
            e.printStackTrace();
        }

        yzfRepayService.withHoldResult("00001","ddjr00000001");
    }
}