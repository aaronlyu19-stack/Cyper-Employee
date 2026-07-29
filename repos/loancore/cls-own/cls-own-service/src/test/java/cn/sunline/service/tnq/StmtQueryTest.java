package cn.sunline.service.tnq;
import cn.sunline.cls.own.service.api.tnt.proto.StmtDetailQueryReq;
import cn.sunline.cls.own.service.api.tnt.proto.StmtDetailQueryResp;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryResp;
import cn.sunline.service.maintest.withdraw.WithDrawService;
import cn.sunline.service.repay.RepayPrepare;
import com.google.common.collect.Lists;

import cn.sunline.BaseTest;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryReq;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * <pre>
 * 账单查询单元测试
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/05/05
 */
@Profile("local")
public class StmtQueryTest extends BaseTest {

    @Autowired
    @Qualifier("tntStmtQuery")
    private CommonProcessor tntStmtQuery;
    @Autowired
    @Qualifier("stmtDetailQuery")
    private CommonProcessor stmtDetailQuery;
    @Autowired
    private WithDrawService withDrawService;
    @Autowired
    private RepayPrepare repayPrepare;

    @Value("classpath:withdraw/账单制放款使用返现券优惠金额.json")
    private Resource billWithDrawWithRebate;
    @Value("classpath:ppsyn/账单制放款使用返现券优惠金额.json")
    private Resource billPpsynWithRebate;
    @Value("classpath:withdraw/账单制放款使用券优惠金额.json")
    private Resource billWithDrawWithCoupon;
    @Value("classpath:ppsyn/账单制放款使用券优惠金额.json")
    private Resource billPpsynWithCoupon;

    @Test
    public void stmtQueryWithCompAmt(){
        TNTStmtQueryReq req = new TNTStmtQueryReq();
        req.setStmtNoList(Lists.newArrayList("202206"));
        req.setContrNo("CP_GROUP20220425160449074ZS00000");
        TNTStmtQueryResp respInfo = (TNTStmtQueryResp) tntStmtQuery.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
        Assert.assertNotNull(respInfo.getStmtList());
        Assert.assertNotNull(respInfo.getStmtList().get(0).getStmtSchdComp());
        Assert.assertNotNull(respInfo.getStmtList().get(0).getStmtPaidComp());
        Assert.assertNotNull(respInfo.getStmtList().get(0).getStmtLeftComp());

    }

    @Test
    public void stmtQueryWithCoupAmt(){
        String contrNo = withDrawService.billWithDraw1(billWithDrawWithCoupon, billPpsynWithCoupon);
        LocalDate localDate = LocalDate.now().plusMonths(1);
        Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        SimpleDateFormat stmtNoFormat = new SimpleDateFormat("yyyyMM");
        String stmtNo = stmtNoFormat.format(date);
        TNTStmtQueryReq req = new TNTStmtQueryReq();
        req.setStmtNoList(Lists.newArrayList(stmtNo));
        req.setContrNo(contrNo);
        TNTStmtQueryResp respInfo = (TNTStmtQueryResp) tntStmtQuery.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
        Assert.assertNotNull(respInfo.getStmtList());
        Assert.assertNotNull(respInfo.getStmtList().get(0).getStmtCoup());
    }

    @Test
    public void stmtQueryWithRebateAmt(){
        String contrNo = withDrawService.billWithDraw1(billWithDrawWithRebate, billPpsynWithRebate);
        LocalDate localDate = LocalDate.now().plusMonths(1);
        Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        SimpleDateFormat stmtNoFormat = new SimpleDateFormat("yyyyMM");
        String stmtNo = stmtNoFormat.format(date);
        TNTStmtQueryReq req = new TNTStmtQueryReq();
        req.setStmtNoList(Lists.newArrayList(stmtNo));
        req.setContrNo(contrNo);
        TNTStmtQueryResp respInfo = (TNTStmtQueryResp) tntStmtQuery.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
        Assert.assertNotNull(respInfo.getStmtList());
        Assert.assertNotNull(respInfo.getStmtList().get(0).getStmtRebate());
    }

    @Test
    public void stmtDetailQuer(){
        StmtDetailQueryReq req = new StmtDetailQueryReq();
        req.setUid("f6c9fb95-1865-467d-8bb9-bb9b80b4ec2d");
        req.setProductGroupCd("DCP_GROUP");
        req.setStmtNo("202403");
        StmtDetailQueryResp respInfo = (StmtDetailQueryResp) stmtDetailQuery.process(req);
        Assert.assertNotNull(respInfo);
        Assert.assertEquals("S_000", respInfo.getRespCode());
        Assert.assertNotNull(respInfo.getStmtDay());
        Assert.assertNotNull(respInfo.getPmtDay());
        Assert.assertNotNull(respInfo.getStmtList());
    }
}
