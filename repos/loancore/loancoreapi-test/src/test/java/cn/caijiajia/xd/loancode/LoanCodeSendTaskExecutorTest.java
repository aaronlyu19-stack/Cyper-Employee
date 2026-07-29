package cn.caijiajia.xd.loancode;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO;
import cn.caijiajia.loancore.component.gateway.standingbook.StandingBookGateway;
import cn.caijiajia.loancore.component.task.LoanCodeSendTaskExecutor;
import cn.caijiajia.loancore.component.task.base.ShardingTaskBo;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanCodeEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanCodeRepository;
import cn.caijiajia.xd.XdBaseTest;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.List;

public class LoanCodeSendTaskExecutorTest extends XdBaseTest {
    @MockBean
    protected StandingBookGateway standingBookGateway;
    @Autowired
    private LoanCodeSendTaskExecutor loanCodeSendTaskExecutor;
    @Autowired
    private LoanCodeRepository loanCodeRepository;

    private void mock1() {
        Mockito.when(standingBookGateway.sendLoanCode(Mockito.any())).thenAnswer(it -> true);
        Mockito.when(standingBookGateway.sendLoanEvent(Mockito.any())).thenAnswer(it -> true);
    }

    @Test
    public void test() {
        mock1();
        init("1");
        LoanCodeEntity init = init("2");

        ShardingTaskBo shardingTaskBo = new ShardingTaskBo();
        shardingTaskBo.setLimitSize(1);
        shardingTaskBo.setBatchProcess(true);
        shardingTaskBo.setTableIndexes(Lists.newArrayList(""));
        shardingTaskBo.setDsName("dataSource");
        loanCodeSendTaskExecutor.execute(shardingTaskBo);

        List<LoanCodeEntity> byUid = loanCodeRepository.findByUid(init.getUid());
        Assert.assertNotNull(byUid);
        byUid.forEach(it -> {
            Assert.assertEquals(it.getSendAccounting(), Indicator.Y.name());

        });
    }

    private LoanCodeEntity init(String loanCodeId) {
        LoanCodeEntity loanCodeEntity = new LoanCodeEntity();
        loanCodeEntity.setLoanCodeId(loanCodeId);
        loanCodeEntity.setSendAccounting(Indicator.N.name());
        loanCodeEntity.setBizSerial("123");
        loanCodeEntity.setCreatedAt(new java.util.Date());
        loanCodeEntity.setCreatedBy("123");
        loanCodeEntity.setUpdatedAt(new java.util.Date());
        loanCodeEntity.setUpdatedBy("123");
        loanCodeEntity.setEvent("123");
        loanCodeEntity.setBillNo("123");
        loanCodeEntity.setTermId("123");
        loanCodeEntity.setTermNo(1);
        loanCodeEntity.setLoanCode("123");
        loanCodeEntity.setLoanCodeName("123");
        loanCodeEntity.setBalanceComponent("123");
        loanCodeEntity.setAmount(1);
        loanCodeEntity.setProductCd("123");
        loanCodeEntity.setAssetId("123");
        loanCodeEntity.setChannel("123");
        loanCodeEntity.setTradeDate(new java.util.Date());
        loanCodeEntity.setIncomeDate(new java.util.Date());
        loanCodeEntity.setBillCutDayExceedStatus("123");
        loanCodeEntity.setOutAccountStatus(Indicator.N.name());
        loanCodeEntity.setCompensatedStatus(Indicator.N.name());
        loanCodeEntity.setSummary("123");
        loanCodeEntity.setRemark("123");
        loanCodeEntity.setLabelProcess("123");
        loanCodeEntity.setLabelObtained("123");
        loanCodeEntity.setLabelWriteOff("123");
        loanCodeEntity.setLabelOwned("123");
        loanCodeEntity.setLabelHandled("123");

        LoanCodeExtraInfoBO extraInfoBO = new LoanCodeExtraInfoBO();
        extraInfoBO.setDeductChannel("BF");
        loanCodeEntity.setExtraInfo(JSON.toJSONString(extraInfoBO));
        loanCodeEntity.setSendAccounting(Indicator.N.name());
        loanCodeEntity.setUid("123");
        loanCodeEntity.setJpaVersion(1);
        loanCodeRepository.save(loanCodeEntity);

        List<LoanCodeEntity> byUid = loanCodeRepository.findByUid(loanCodeEntity.getUid());
        System.out.println(byUid.size());

        return loanCodeEntity;
    }

    @Override
    protected void mock() {

    }
}
