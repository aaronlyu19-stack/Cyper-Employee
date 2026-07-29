package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.eleme.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.H5RepaySubmitRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.CommonPipelineServiceImpl;
import cn.caijiajia.channelcore.module.remoting.rpc.job.pipeline.trigger.DistributedPipelineServiceImpl;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.processor.pipeline.RepaySyncStatusPipeline;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ElemeRepaySubmitRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    ElemeRepaySubmitRabbitMqHandler elemeRepaySubmitRabbitMqHandler;
    @Mock
    private Configs configs;
    @Mock
    private IRepayBasicService repayBasicService;
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Mock
    private CommonPipelineServiceImpl commonPipelineServiceImpl;
    @Mock
    private RepaySyncStatusPipeline repaySyncStatusPipeline;
    @Mock
    private DistributedPipelineServiceImpl distributedPipelineService;

    @Test
    public void verifyParameter() {
        H5RepaySubmitRequest request=new H5RepaySubmitRequest();
        elemeRepaySubmitRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        H5RepaySubmitRequest request=new H5RepaySubmitRequest();
        HttpReqContextLocal.creation();

        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems= new ArrayList<>();
        RepayApplySubmitReq.StagePlanItem stagePlanItem=new RepayApplySubmitReq.StagePlanItem();
        stagePlanItem.setOrderNo("00001");
        stagePlanItem.setStageNo(1);
        stagePlanItems.add(stagePlanItem);
        request.setStagePlanItemList(stagePlanItems);

        UserInfo userInfo=new UserInfo();
        try {
            when(userInfoWrapMapper, "queryByUidAndChannel", any(),any()).thenReturn(userInfo);
            //2
            RepayOrder repayOrderQuery=new RepayOrder();
            when(repayBasicService, "queryByInnerSerial", any()).thenReturn(repayOrderQuery);
            //3
            LendOrder lendOrder=new LendOrder();
            lendOrder.setStage(1);
            when(lendOrderWrapMapper, "queryByOrderNo", any()).thenReturn(lendOrder);
        } catch (Exception e) {
            e.printStackTrace();
        }


        elemeRepaySubmitRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        H5RepaySubmitRequest request=new H5RepaySubmitRequest();
        elemeRepaySubmitRabbitMqHandler.convertToDo(request);
    }

    @Test
    public void convertToDto() {
        elemeRepaySubmitRabbitMqHandler.convertToDto(new Object());
    }
}