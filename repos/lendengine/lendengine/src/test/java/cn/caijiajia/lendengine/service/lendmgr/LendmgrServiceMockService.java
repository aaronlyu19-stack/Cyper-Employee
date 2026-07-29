package cn.caijiajia.lendengine.service.lendmgr;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.base.ModelMapperConfig;
import cn.caijiajia.lendengine.common.req.lendmgr.PollOrderQueryReq;
import cn.caijiajia.lendengine.common.req.lendmgr.StockOrderDetailQueryReq;
import cn.caijiajia.lendengine.common.req.lendmgr.StockOrderQueryReq;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;
import org.springframework.jdbc.core.JdbcTemplate;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

public class LendmgrServiceMockService extends BaseMockTest {

    @InjectMocks
    private LendmgrService lendmgrService;

    @Mock
    private PersonasFeignClient personasFeignClient;

    @Mock
    private JdbcTemplate jdbcTemplate;

    private ModelMapper modelMapper;


    @Test
    public void test() {
        Mockito.when(personasFeignClient.getUserApplyInfo((Mockito.any()))).thenReturn(null);
        Map<String, Object> map = Maps.newHashMap();
        /**
         *  .uid(lendRecord.get("uid").toString())
         *                     .orderNo(lendRecord.get("order_no").toString())
         *                     .businessType(BizTypeCode.valueOf(lendRecord.get("biz_type").toString()).getCaption())
         *                     .bank(lendRecord.get("asset_bank").toString())
         *                     .bankName(BankEnum.valueOf(lendRecord.get("asset_bank").toString()).getBankName())
         *                     .assetProduct(lendRecord.get("asset_product_id").toString())
         *                     .status(LendApplyStatus.valueOf(lendRecord.get("lend_status").toString()).getCaption())
         *                     .statusDesc(lendRecord.get("status_desc").toString())
         *                     .createdAt(LendengineCommonUtils.getDateStr(new DateTime(lendRecord.get("created_at")).toDate(), "yyyy-MM-dd HH:mm:ss"))
         *                     .updatedAt(LendengineCommonUtils.getDateStr(new DateTime(lendRecord.get("updated_at")).toDate(), "yyyy-MM-dd HH:mm:ss"))
         */
        map.put("uid", "abc");
        map.put("order_no", "order");
        map.put("biz_type", BizTypeCode.CASH.name());
        map.put("asset_bank", BankEnum.FOCUS_LOAN.name());
        map.put("asset_product_id", BankEnum.FOCUS_LOAN.name());
        map.put("lend_status", LendApplyStatus.lent.name());
        map.put("status_desc", LendApplyStatus.lent.getCaption());
        map.put("created_at", new Date());
        map.put("updated_at", new Date());
        map.put("bank", BankEnum.FOCUS_LOAN.name());
        Mockito.when(jdbcTemplate.queryForList(Mockito.anyString())).thenReturn(Lists.newArrayList(map));
        lendmgrService.queryPollOrder(PollOrderQueryReq.builder().orderNo("abc").beginDate("2022-06-30").endDate("2022-06-30").mobile("110").pageSize(1).startIndex(1).build());


        ModelMapperConfig config = new ModelMapperConfig();
        modelMapper = config.getModelMapper();
        Field field = null;
        try {
            field = lendmgrService.getClass().getDeclaredField("modelMapper");
            field.setAccessible(true);
            field.set(lendmgrService, modelMapper);
        } catch (Exception e) {
            e.printStackTrace();
        }

        lendmgrService.queryStackOrderData(StockOrderQueryReq.builder().banks(Lists.newArrayList(BankEnum.FOCUS_LOAN.name())).createdDate("2022-06-30").build());
        lendmgrService.queryStockOrderDetail(StockOrderDetailQueryReq.builder().orderNo("orderNo").banks(Lists.newArrayList(BankEnum.FOCUS_LOAN.name())).beginDate("2022-06-30").endDate("2022-06-30").mobile("110").pageSize(1).startIndex(1).build());
    }
}
